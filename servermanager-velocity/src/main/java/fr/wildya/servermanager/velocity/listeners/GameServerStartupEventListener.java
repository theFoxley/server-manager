package fr.wildya.servermanager.velocity.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.events.GameServerStartupEvent;
import org.slf4j.Logger;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.net.InetSocketAddress;

public class GameServerStartupEventListener implements MessageListener {

    private static final int MINECRAFT_SERVER_PORT = 25565;

    @Nonnull
    private final ProxyServer proxyServer;

    @Nonnull
    private final Logger logger;

    @Nonnull
    private final ObjectMapper objectMapper;

    public GameServerStartupEventListener(@Nonnull final ProxyServer proxyServer, @Nonnull final Logger logger, @Nonnull final ObjectMapper objectMapper) {
        this.proxyServer = proxyServer;
        this.logger = logger;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message) {
        logger.info("Received a message from the server");
        try {
            final GameServerStartupEvent gameServerStartupEvent = objectMapper.readValue(message.getBody(), GameServerStartupEvent.class);
            final ServerIdentity serverIdentity = gameServerStartupEvent.serverIdentity();
            proxyServer.registerServer(new ServerInfo(serverIdentity.toString(), new InetSocketAddress(serverIdentity.toString(), MINECRAFT_SERVER_PORT)));
            logger.info("Registered server, {}", serverIdentity);
        } catch (IOException e) {
            logger.error("Failed to parse the message", e);
            throw new RuntimeException(e);
        }
    }
}