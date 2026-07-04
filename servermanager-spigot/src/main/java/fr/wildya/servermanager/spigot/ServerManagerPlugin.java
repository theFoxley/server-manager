package fr.wildya.servermanager.spigot;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.commands.ShutdownServerCommand;
import fr.wildya.servermanager.common.configurations.AmqpSupport;
import fr.wildya.servermanager.common.configurations.ExchangeSpec;
import fr.wildya.servermanager.common.configurations.JacksonConfiguration;
import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import fr.wildya.servermanager.common.events.GameServerShutdownEvent;
import fr.wildya.servermanager.common.events.GameServerStartupEvent;
import fr.wildya.servermanager.common.game.server.EnumGameServerStatus;
import fr.wildya.servermanager.common.game.server.GameServerProperties;
import fr.wildya.servermanager.common.game.server.GameServerProperty;
import fr.wildya.servermanager.spigot.listeners.ShutdownServerCommandListener;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.io.IOException;
import java.io.UncheckedIOException;

public class ServerManagerPlugin extends JavaPlugin {

    @Nonnull
    private final ServerIdentity serverIdentity;

    @Nonnull
    private final Connection connection;

    @Nonnull
    private final Channel channel;

    @Nonnull
    private final JsonMapper objectMapper;

    public ServerManagerPlugin() {
        this.serverIdentity = ServerIdentity.fromString(System.getenv(ServerIdentity.SERVER_ID_ENVIRONMENT_VARIABLE));

        // TODO CHANGE THIS IN CONFIG.YML OR CONFIG.TOML
        this.connection = AmqpSupport.connect("rabbitmq");

        final SimpleModule module = new SimpleModule();
        module.addSerializer(new JacksonConfiguration.ServerIdentitySerializer());
        module.addSerializer(GameServerChangedEvent.class, (ValueSerializer) new JacksonConfiguration.GameServerChangedEventSerializer<>());
        module.addDeserializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentityDeserializer());
        module.addDeserializer(GameServerChangedEvent.class, new JacksonConfiguration.GameServerChangedEventDeserializer<>());

        this.objectMapper = JsonMapper.builder()
                .addModule(module)
                .build();

        try {
            this.channel = connection.createChannel();

            AmqpSupport.declareExchange(channel, new ExchangeSpec(GameServerStartupEvent.NAME_EXCHANGE, false, true));
            AmqpSupport.declareExchange(channel, new ExchangeSpec(GameServerShutdownEvent.NAME_EXCHANGE, false, true));
            AmqpSupport.declareExchange(channel, new ExchangeSpec(GameServerChangedEvent.NAME_EXCHANGE, false, true));

            final String queueName = AmqpSupport.declareBoundAnonymousQueue(channel, ShutdownServerCommand.SHUTDOWN_SERVER_EXCHANGE);
            final ShutdownServerCommandListener listener = new ShutdownServerCommandListener(this, objectMapper);
            channel.basicConsume(queueName, true, (consumerTag, delivery) -> listener.onMessage(delivery.getBody()), consumerTag -> {
            });
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }

        sendServerUpdate(GameServerProperties.STATUS_PROPERTY, EnumGameServerStatus.BOOTING);
    }

    @Override
    public void onEnable() {
        getLogger().info("server started with id " + serverIdentity);
        publish(GameServerStartupEvent.NAME_EXCHANGE, new GameServerStartupEvent(serverIdentity));
        sendServerUpdate(GameServerProperties.STATUS_PROPERTY, EnumGameServerStatus.WAITING);
        sendServerUpdate(GameServerProperties.MINECRAFT_VERSION_PROPERTY, this.getServer().getVersion());

        final World defaultWorld = getServer().getWorlds().getFirst();
        sendServerUpdate(GameServerProperties.MAP_NAME_PROPERTY, defaultWorld.getName());
        sendServerUpdate(GameServerProperties.MAX_PLAYER_PROPERTY, this.getServer().getMaxPlayers());

        this.getServer().getPluginManager().registerEvents(new EventsListener(this), this);

        final HeartbeatRunnable heartbeatRunnable = new HeartbeatRunnable(this);
        this.getServer().getScheduler().scheduleSyncRepeatingTask(this, heartbeatRunnable, heartbeatRunnable.getDelay(), heartbeatRunnable.getDelay());
    }

    @Override
    public void onDisable() {
        sendServerUpdate(GameServerProperties.STATUS_PROPERTY, EnumGameServerStatus.SHUTTING_DOWN);
        publish(GameServerShutdownEvent.NAME_EXCHANGE, new GameServerShutdownEvent(serverIdentity));

        try {
            channel.close();
            connection.close();
        } catch (final IOException | java.util.concurrent.TimeoutException e) {
            getLogger().warning("Failed to close AMQP connection: " + e);
        }
    }

    public <T> void sendServerUpdate(@Nonnull final GameServerProperty<T> property, @Nullable final T value) {
        final GameServerChangedEvent<T> gameServerChangedEvent = new GameServerChangedEvent<>(
                serverIdentity,
                property,
                value
        );

        publish(GameServerChangedEvent.NAME_EXCHANGE, gameServerChangedEvent);
    }

    @Nonnull
    public ServerIdentity getServerIdentity() {
        return serverIdentity;
    }

    private void publish(@Nonnull final String exchangeName, @Nonnull final Object payload) {
        try {
            channel.basicPublish(exchangeName, "", null, objectMapper.writeValueAsBytes(payload));
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
