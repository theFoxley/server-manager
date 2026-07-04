package fr.wildya.servermanager.velocity;

import com.google.inject.Inject;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.wildya.servermanager.api.ServerManagerHttpClient;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.configurations.AmqpSupport;
import fr.wildya.servermanager.common.configurations.ExchangeSpec;
import fr.wildya.servermanager.common.configurations.JacksonConfiguration;
import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import fr.wildya.servermanager.common.events.GameServerShutdownEvent;
import fr.wildya.servermanager.common.events.GameServerStartupEvent;
import fr.wildya.servermanager.velocity.commands.HubCommand;
import fr.wildya.servermanager.velocity.commands.ServerManagerCommand;
import fr.wildya.servermanager.velocity.commands.WildyaSimpleCommand;
import fr.wildya.servermanager.velocity.listeners.GameServerShutdownEventListener;
import fr.wildya.servermanager.velocity.listeners.GameServerStartupEventListener;
import jakarta.annotation.Nonnull;
import org.slf4j.Logger;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Plugin(id = "wildya-server-manager", name = "ServerManager", description = "Server management", authors = "Wildya")
public class ServerManagerVelocityPlugin {

    private static final int MINECRAFT_SERVER_PORT = 25565;

    // TODO CHANGE THIS IN CONFIG.YML OR CONFIG.TOML
    private static final String SERVER_MANAGER_BASE_URL = "http://servermanager-server:8080";

    @Nonnull
    private final ProxyServer proxyServer;

    @Nonnull
    private final Connection connection;

    @Nonnull
    private final Channel channel;

    @Nonnull
    private final List<String> consumerTags = new ArrayList<>();

    @Inject
    public ServerManagerVelocityPlugin(@Nonnull final ProxyServer proxyServer, @Nonnull final Logger logger) {
        this.proxyServer = Objects.requireNonNull(proxyServer);
        // TODO CHANGE THIS IN CONFIG.YML OR CONFIG.TOML
        this.connection = AmqpSupport.connect("rabbitmq");

        try {
            this.channel = connection.createChannel();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }

        final SimpleModule module = new SimpleModule();
        module.addSerializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentitySerializer());
        module.addSerializer(GameServerChangedEvent.class, (ValueSerializer) new JacksonConfiguration.GameServerChangedEventSerializer<>());
        module.addDeserializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentityDeserializer());
        module.addDeserializer(GameServerChangedEvent.class, new JacksonConfiguration.GameServerChangedEventDeserializer<>());

        final JsonMapper mapper = JsonMapper.builder()
                .addModule(module)
                .build();

        registerListener(new GameServerStartupEventListener(proxyServer, logger, mapper)::onMessage, new ExchangeSpec(GameServerStartupEvent.NAME_EXCHANGE, false, true));
        registerListener(new GameServerShutdownEventListener(proxyServer, logger, mapper)::onMessage, new ExchangeSpec(GameServerShutdownEvent.NAME_EXCHANGE, false, true));

        final ServerManagerHttpClient serverManagerHttpClient = new ServerManagerHttpClient(SERVER_MANAGER_BASE_URL);

        serverManagerHttpClient.listServers()
                .thenAccept(gameServers -> gameServers.forEach(gameServer -> {
                    final ServerIdentity serverIdentity = gameServer.getServerIdentity();
                    proxyServer.registerServer(new ServerInfo(serverIdentity.toString(), new InetSocketAddress(serverIdentity.toString(), MINECRAFT_SERVER_PORT)));
                    logger.info("Registered existing server: {}", serverIdentity);
                }))
                .whenComplete((unused, throwable) -> {
                    if (throwable != null) {
                        logger.error("Failed to fetch existing servers from servermanager-server", throwable);
                    } else {
                        logger.info("Finished registering existing servers from servermanager-server");
                    }
                });

        WildyaSimpleCommand.registerCommand(proxyServer, new HubCommand(proxyServer));
        WildyaSimpleCommand.registerCommand(proxyServer, new ServerManagerCommand(serverManagerHttpClient));
    }

    @Subscribe
    public void onProxyShutdown(@Nonnull final ProxyShutdownEvent proxyShutdownEvent) {
        try {
            channel.close();
            connection.close();
        } catch (final IOException | java.util.concurrent.TimeoutException e) {
            throw new UncheckedIOException(new IOException(e));
        }
    }

    @Subscribe
    public void onPlayerChooseInitialServer(@Nonnull final PlayerChooseInitialServerEvent playerChooseInitialServerEvent) {
        proxyServer.getAllServers()
                .stream()
                .filter(registeredServer -> registeredServer.getServerInfo().getName().toLowerCase().startsWith("lobby"))
                .findAny()
                .ifPresent(playerChooseInitialServerEvent::setInitialServer);
    }

    public void registerListener(@Nonnull final java.util.function.Consumer<byte[]> messageListener, @Nonnull final ExchangeSpec exchangeSpec) {
        try {
            final String queueName = AmqpSupport.declareBoundAnonymousQueue(channel, exchangeSpec);
            final String consumerTag = channel.basicConsume(queueName, true, (tag, delivery) -> messageListener.accept(delivery.getBody()), tag -> {
            });
            consumerTags.add(consumerTag);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
