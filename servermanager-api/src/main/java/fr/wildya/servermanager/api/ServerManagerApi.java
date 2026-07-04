package fr.wildya.servermanager.api;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.servermanager.common.configurations.AMQPConstants;
import fr.wildya.servermanager.common.configurations.AmqpSupport;
import fr.wildya.servermanager.common.configurations.ExchangeSpec;
import fr.wildya.servermanager.common.configurations.JacksonConfiguration;
import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import fr.wildya.servermanager.common.events.GameServerShutdownEvent;
import fr.wildya.servermanager.common.events.GameServerStartupEvent;
import fr.wildya.utils.common.player.UUIDWithName;
import jakarta.annotation.Nonnull;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.function.Consumer;

public class ServerManagerApi {

    @Nonnull
    private final Connection connection;

    @Nonnull
    private final Channel channel;

    @Nonnull
    private final JsonMapper objectMapper;

    public ServerManagerApi(@Nonnull final Connection connection, @Nonnull final Channel channel, @Nonnull final JsonMapper objectMapper) {
        this.connection = Objects.requireNonNull(connection);
        this.channel = Objects.requireNonNull(channel);
        this.objectMapper = Objects.requireNonNull(objectMapper);
    }

    public void hostGame(@Nonnull UUIDWithName hostUUIDWithName, @Nonnull String gameImageName) {
        try {
            channel.basicPublish("", AMQPConstants.SERVER_START_COMMAND_QUEUE.name(), null, objectMapper.writeValueAsBytes(new HostGameCommand(hostUUIDWithName, gameImageName)));
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void subscribeServerStartup(@Nonnull final Consumer<GameServerStartupEvent> onGameServerStartup) {
        registerListener(new JacksonMessageListener<>(GameServerStartupEvent.class, objectMapper, onGameServerStartup), AMQPConstants.SERVER_STARTUP_EXCHANGE);
    }

    public void subscribeServerShutdown(@Nonnull final Consumer<GameServerShutdownEvent> onGameServerStartup) {
        registerListener(new JacksonMessageListener<>(GameServerShutdownEvent.class, objectMapper, onGameServerStartup), AMQPConstants.SERVER_SHUTDOWN_EXCHANGE);
    }

    public <T> void subscribeServerChanged(@Nonnull final Consumer<? super GameServerChangedEvent<T>> onGameServerStartup) {
        registerListener(new JacksonMessageListener<>((Class<GameServerChangedEvent<T>>) (Class<?>) GameServerChangedEvent.class, objectMapper, onGameServerStartup), AMQPConstants.SERVER_CHANGED_EXCHANGE);
    }

    public void registerListener(@Nonnull final JacksonMessageListener<?> messageListener, @Nonnull final ExchangeSpec exchangeSpec) {
        try {
            final String queueName = AmqpSupport.declareBoundAnonymousQueue(channel, exchangeSpec);
            channel.basicConsume(queueName, true, (consumerTag, delivery) -> messageListener.onMessage(delivery.getBody()), consumerTag -> {
            });
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void stop() {
        try {
            channel.close();
            connection.close();
        } catch (final IOException | java.util.concurrent.TimeoutException e) {
            throw new UncheckedIOException(new IOException(e));
        }
    }

    public boolean isRunning() {
        return channel.isOpen();
    }

    @Nonnull
    public static ServerManagerApi newInstance(@Nonnull final String host) {
        final Connection connection = AmqpSupport.connect(host);

        try {
            final Channel channel = connection.createChannel();

            AmqpSupport.declareQueue(channel, AMQPConstants.SERVER_START_COMMAND_QUEUE);
            AmqpSupport.declareExchange(channel, AMQPConstants.HOST_GAME_RESPONDED_EXCHANGE);

            final SimpleModule module = new SimpleModule();
            module.addSerializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentitySerializer());
            module.addSerializer(GameServerChangedEvent.class, (ValueSerializer) new JacksonConfiguration.GameServerChangedEventSerializer<>());
            module.addDeserializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentityDeserializer());
            module.addDeserializer(GameServerChangedEvent.class, new JacksonConfiguration.GameServerChangedEventDeserializer<>());

            final JsonMapper mapper = JsonMapper.builder()
                    .addModule(module)
                    .build();

            return new ServerManagerApi(connection, channel, mapper);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
