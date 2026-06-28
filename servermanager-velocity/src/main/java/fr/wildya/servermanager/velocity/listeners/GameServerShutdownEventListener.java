package fr.wildya.servermanager.velocity.listeners;

import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.events.GameServerShutdownEvent;
import jakarta.annotation.Nonnull;
import org.slf4j.Logger;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

public class GameServerShutdownEventListener implements MessageListener {

    @Nonnull
    private final ProxyServer proxyServer;

    @Nonnull
    private final Logger logger;

    @Nonnull
    private final JsonMapper objectMapper;

    public GameServerShutdownEventListener(@Nonnull final ProxyServer proxyServer, @Nonnull final Logger logger, @Nonnull final JsonMapper objectMapper) {
        this.logger = logger;
        this.proxyServer = proxyServer;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message) {
        logger.info("Received a message from the server");
        try {
            final GameServerShutdownEvent gameServerShutdownEvent = objectMapper.readValue(message.getBody(), GameServerShutdownEvent.class);
            final ServerIdentity serverIdentity = gameServerShutdownEvent.serverIdentity();
            proxyServer.getServer(serverIdentity.toString()).map(RegisteredServer::getServerInfo).ifPresent(proxyServer::unregisterServer);
            logger.info("Unregistered server, {}", serverIdentity);
        } catch (JacksonException e) {
            logger.error("Failed to parse the message", e);
            throw new RuntimeException(e);
        }
    }
}