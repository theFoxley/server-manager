package fr.wildya.servermanager.velocity;

import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.configurations.JacksonConfiguration;
import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import fr.wildya.servermanager.common.events.GameServerShutdownEvent;
import fr.wildya.servermanager.common.events.GameServerStartupEvent;
import fr.wildya.servermanager.velocity.listeners.GameServerShutdownEventListener;
import fr.wildya.servermanager.velocity.listeners.GameServerStartupEventListener;
import org.slf4j.Logger;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.AbstractMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Plugin(id = "wildya-server-manager", name = "ServerManager", description = "Server management", authors = "Wildya")
public class ServerManagerVelocityPlugin {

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

        final ObjectMapper mapper = new ObjectMapper();

        final SimpleModule module = new SimpleModule();
        module.addSerializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentitySerializer());
        module.addSerializer(GameServerChangedEvent.class, (JsonSerializer) new JacksonConfiguration.GameServerChangedEventSerializer<>());
        module.addDeserializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentityDeserializer());
        module.addDeserializer(GameServerChangedEvent.class, new JacksonConfiguration.GameServerChangedEventDeserializer<>());
        mapper.registerModule(module);
        template.setMessageConverter(new Jackson2JsonMessageConverter(mapper));

        registerListener(new GameServerStartupEventListener(proxyServer, logger, mapper), new FanoutExchange(GameServerStartupEvent.NAME_EXCHANGE, false, true));
        registerListener(new GameServerShutdownEventListener(proxyServer, logger, mapper), new FanoutExchange(GameServerShutdownEvent.NAME_EXCHANGE, false, true));
        registerListener(new GameServerShutdownEventListener(proxyServer, logger, mapper), new FanoutExchange(GameServerShutdownEvent.NAME_EXCHANGE, false, true));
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
