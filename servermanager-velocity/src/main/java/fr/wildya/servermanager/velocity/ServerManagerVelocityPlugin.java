package fr.wildya.servermanager.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.wildya.servermanager.api.ServerManagerApi;
import fr.wildya.servermanager.common.ServerIdentity;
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
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.AbstractMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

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
    private final ConnectionFactory connectionFactory;

    @Nonnull
    private final AmqpAdmin amqpAdmin;

    @Nonnull
    private final List<SimpleMessageListenerContainer> listenerContainerList = new ArrayList<>();

    @Inject
    public ServerManagerVelocityPlugin(@Nonnull final ProxyServer proxyServer, @Nonnull final Logger logger) {
        this.proxyServer = Objects.requireNonNull(proxyServer);
        // TODO CHANGE THIS IN CONFIG.YML OR CONFIG.TOML
        this.connectionFactory = new CachingConnectionFactory("rabbitmq");

        this.amqpAdmin = new RabbitAdmin(connectionFactory);

        final RabbitTemplate template = new RabbitTemplate(connectionFactory);


        final SimpleModule module = new SimpleModule();
        module.addSerializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentitySerializer());
        module.addSerializer(GameServerChangedEvent.class, (ValueSerializer) new JacksonConfiguration.GameServerChangedEventSerializer<>());
        module.addDeserializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentityDeserializer());
        module.addDeserializer(GameServerChangedEvent.class, new JacksonConfiguration.GameServerChangedEventDeserializer<>());

        final JsonMapper mapper = JsonMapper.builder()
                .addModule(module)
                .build();
        template.setMessageConverter(new JacksonJsonMessageConverter(mapper));

        registerListener(new GameServerStartupEventListener(proxyServer, logger, mapper), new FanoutExchange(GameServerStartupEvent.NAME_EXCHANGE, false, true));
        registerListener(new GameServerShutdownEventListener(proxyServer, logger, mapper), new FanoutExchange(GameServerShutdownEvent.NAME_EXCHANGE, false, true));

        ServerManagerApi.fetchExistingServers(SERVER_MANAGER_BASE_URL)
                .doOnNext(gameServer -> {
                    final ServerIdentity serverIdentity = gameServer.getServerIdentity();
                    proxyServer.registerServer(new ServerInfo(serverIdentity.toString(), new InetSocketAddress(serverIdentity.toString(), MINECRAFT_SERVER_PORT)));
                    logger.info("Registered existing server: {}", serverIdentity);
                })
                .doOnComplete(() -> logger.info("Finished registering existing servers from servermanager-server"))
                .doOnError(throwable -> logger.error("Failed to fetch existing servers from servermanager-server", throwable))
                .subscribe();

        final WebClient webClient = WebClient.create(SERVER_MANAGER_BASE_URL);
        WildyaSimpleCommand.registerCommand(proxyServer, new HubCommand(proxyServer));
        WildyaSimpleCommand.registerCommand(proxyServer, new ServerManagerCommand(webClient));
    }

    @Subscribe
    public void onProxyShutdown(@Nonnull final ProxyShutdownEvent proxyShutdownEvent) {
        listenerContainerList.forEach(AbstractMessageListenerContainer::stop);
        listenerContainerList.forEach(AbstractMessageListenerContainer::destroy);
    }

    @Subscribe
    public void onPlayerChooseInitialServer(@Nonnull final PlayerChooseInitialServerEvent playerChooseInitialServerEvent) {
        proxyServer.getAllServers()
                .stream()
                .filter(registeredServer -> registeredServer.getServerInfo().getName().toLowerCase().startsWith("lobby"))
                .findAny()
                .ifPresent(playerChooseInitialServerEvent::setInitialServer);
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


}
