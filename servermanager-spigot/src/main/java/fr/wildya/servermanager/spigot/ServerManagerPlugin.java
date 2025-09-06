package fr.wildya.servermanager.spigot;

import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.commands.ShutdownServerCommand;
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
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

public class ServerManagerPlugin extends JavaPlugin {

    @Nonnull
    private final ServerIdentity serverIdentity;

    @Nonnull
    private final RabbitTemplate rabbitTemplate;

    @Nonnull
    private final SimpleMessageListenerContainer shutdownServerCommandListenerContainer;

    public ServerManagerPlugin() {
        this.serverIdentity = ServerIdentity.fromString(System.getenv(ServerIdentity.SERVER_ID_ENVIRONMENT_VARIABLE));

        // TODO CHANGE THIS IN CONFIG.YML OR CONFIG.TOML
        final CachingConnectionFactory connectionFactory = new CachingConnectionFactory("rabbitmq");
        final AmqpAdmin amqpAdmin = new RabbitAdmin(connectionFactory);
        this.rabbitTemplate = new RabbitTemplate(connectionFactory);

        final ObjectMapper mapper = new ObjectMapper();

        final SimpleModule module = new SimpleModule();
        module.addSerializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentitySerializer());
        module.addSerializer(GameServerChangedEvent.class, (JsonSerializer) new JacksonConfiguration.GameServerChangedEventSerializer<>());
        module.addDeserializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentityDeserializer());
        module.addDeserializer(GameServerChangedEvent.class, new JacksonConfiguration.GameServerChangedEventDeserializer<>());
        mapper.registerModule(module);

        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter(mapper));

        amqpAdmin.declareExchange(new FanoutExchange(GameServerStartupEvent.NAME_EXCHANGE, false, true));
        amqpAdmin.declareExchange(new FanoutExchange(GameServerShutdownEvent.NAME_EXCHANGE, false, true));
        amqpAdmin.declareExchange(new FanoutExchange(GameServerChangedEvent.NAME_EXCHANGE, false, true));

        final AnonymousQueue anonymousQueue = new AnonymousQueue();
        final Binding binding = BindingBuilder.bind(anonymousQueue).to(ShutdownServerCommand.SHUTDOWN_SERVER_EXCHANGE);
        amqpAdmin.declareQueue(anonymousQueue);
        amqpAdmin.declareExchange(ShutdownServerCommand.SHUTDOWN_SERVER_EXCHANGE);
        amqpAdmin.declareBinding(binding);

        this.shutdownServerCommandListenerContainer = new SimpleMessageListenerContainer();
        this.shutdownServerCommandListenerContainer.setConnectionFactory(connectionFactory);

        this.shutdownServerCommandListenerContainer.setQueues(anonymousQueue);
        this.shutdownServerCommandListenerContainer.setMessageListener(new ShutdownServerCommandListener(this, mapper));
        this.shutdownServerCommandListenerContainer.start();

        sendServerUpdate(GameServerProperties.STATUS_PROPERTY, EnumGameServerStatus.BOOTING);
    }

    @Override
    public void onEnable() {
        getLogger().info("server started with id " + serverIdentity);
        rabbitTemplate.convertAndSend(GameServerStartupEvent.NAME_EXCHANGE, "", new GameServerStartupEvent(serverIdentity));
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
        rabbitTemplate.convertAndSend(GameServerShutdownEvent.NAME_EXCHANGE, "", new GameServerShutdownEvent(serverIdentity));

        shutdownServerCommandListenerContainer.stop();
        shutdownServerCommandListenerContainer.destroy();
    }

    public <T> void sendServerUpdate(@Nonnull final GameServerProperty<T> property, @Nullable final T value) {
        final GameServerChangedEvent<T> gameServerChangedEvent = new GameServerChangedEvent<>(
                serverIdentity,
                property,
                value
        );

        rabbitTemplate.convertAndSend(GameServerChangedEvent.NAME_EXCHANGE, "", gameServerChangedEvent);
    }

    @Nonnull
    public ServerIdentity getServerIdentity() {
        return serverIdentity;
    }
}
