package fr.wildya.servermanager.api;

import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.servermanager.common.configurations.AMQPConstants;
import fr.wildya.servermanager.common.configurations.JacksonConfiguration;
import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import fr.wildya.servermanager.common.events.GameServerShutdownEvent;
import fr.wildya.servermanager.common.events.GameServerStartupEvent;
import fr.wildya.servermanager.common.game.server.GameServer;
import fr.wildya.utils.common.player.UUIDWithName;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.core.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.AbstractMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.context.Lifecycle;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class ServerManagerApi implements Lifecycle, DisposableBean {

    @Nonnull
    private final ConnectionFactory connectionFactory;

    @Nonnull
    private final AmqpAdmin amqpAdmin;

    @Nonnull
    private final RabbitTemplate rabbitTemplate;

    @Nonnull
    private final JsonMapper objectMapper;

    @Nonnull
    private final List<SimpleMessageListenerContainer> listenerContainerList = new ArrayList<>();

    public ServerManagerApi(@Nonnull final ConnectionFactory connectionFactory, @Nonnull final AmqpAdmin amqpAdmin, @Nonnull final RabbitTemplate rabbitTemplate, @Nonnull final JsonMapper objectMapper) {
        this.connectionFactory = Objects.requireNonNull(connectionFactory);
        this.amqpAdmin = Objects.requireNonNull(amqpAdmin);
        this.rabbitTemplate = Objects.requireNonNull(rabbitTemplate);
        this.objectMapper = Objects.requireNonNull(objectMapper);
    }

    public void hostGame(@Nonnull UUIDWithName hostUUIDWithName, @Nonnull String gameImageName) {
        rabbitTemplate.convertAndSend(AMQPConstants.SERVER_START_COMMAND_QUEUE.getName(), new HostGameCommand(hostUUIDWithName, gameImageName));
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

    public void registerListener(@Nonnull final MessageListener messageListener, @Nonnull final FanoutExchange fanoutExchange) {
        final AnonymousQueue anonymousQueue = new AnonymousQueue();
        final Binding binding = BindingBuilder.bind(anonymousQueue).to(fanoutExchange);
        amqpAdmin.declareQueue(anonymousQueue);
        amqpAdmin.declareExchange(fanoutExchange);
        amqpAdmin.declareBinding(binding);

        final SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);

        container.setQueues(anonymousQueue);
        container.setMessageListener(messageListener);
        container.start();

        listenerContainerList.add(container);
    }

    @Override
    public void start() {
        rabbitTemplate.start();
    }

    @Override
    public void stop() {
        listenerContainerList.forEach(AbstractMessageListenerContainer::stop);
        rabbitTemplate.stop();
    }

    @Override
    public void destroy() {
        listenerContainerList.forEach(AbstractMessageListenerContainer::destroy);
        rabbitTemplate.destroy();
    }

    @Override
    public boolean isRunning() {
        return rabbitTemplate.isRunning();
    }

    @Nonnull
    public static Flux<GameServer> fetchExistingServers(@Nonnull final String baseUrl) {
        return WebClient.create(baseUrl)
                .get()
                .uri("/servers")
                .retrieve()
                .bodyToFlux(GameServer.class);
    }

    @Nonnull
    public static ServerManagerApi newInstance(@Nonnull final ConnectionFactory connectionFactory) {
        final RabbitAdmin amqpAdmin = new RabbitAdmin(connectionFactory);
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);

        amqpAdmin.declareQueue(AMQPConstants.SERVER_START_COMMAND_QUEUE);
        amqpAdmin.declareExchange(AMQPConstants.HOST_GAME_RESPONDED_EXCHANGE);


        final SimpleModule module = new SimpleModule();
        module.addSerializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentitySerializer());
        module.addSerializer(GameServerChangedEvent.class, (ValueSerializer) new JacksonConfiguration.GameServerChangedEventSerializer<>());
        module.addDeserializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentityDeserializer());
        module.addDeserializer(GameServerChangedEvent.class, new JacksonConfiguration.GameServerChangedEventDeserializer<>());

        final JsonMapper mapper = JsonMapper.builder()
                .addModule(module)
                .build();

        rabbitTemplate.setMessageConverter(new JacksonJsonMessageConverter(mapper));

        return new ServerManagerApi(connectionFactory, amqpAdmin, rabbitTemplate, mapper);
    }
}
