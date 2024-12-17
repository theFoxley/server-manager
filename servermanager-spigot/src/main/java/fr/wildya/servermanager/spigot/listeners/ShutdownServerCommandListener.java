package fr.wildya.servermanager.spigot.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.commands.ShutdownServerCommand;
import fr.wildya.servermanager.spigot.ServerManagerPlugin;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.util.Objects;

public class ShutdownServerCommandListener implements MessageListener {

    @Nonnull
    private final ServerManagerPlugin serverManagerPlugin;

    @Nonnull
    private final ObjectMapper objectMapper;

    public ShutdownServerCommandListener(@Nonnull final ServerManagerPlugin serverManagerPlugin, @Nonnull final ObjectMapper objectMapper) {
        this.serverManagerPlugin = Objects.requireNonNull(serverManagerPlugin);
        this.objectMapper = Objects.requireNonNull(objectMapper);
    }

    @Override
    public void onMessage(Message message) {
        serverManagerPlugin.getLogger().info("Received message");
        try {
            final ShutdownServerCommand shutdownServerCommand = objectMapper.readValue(message.getBody(), ShutdownServerCommand.class);
            final ServerIdentity serverIdentity = shutdownServerCommand.serverIdentity();

            if (serverManagerPlugin.getServerIdentity().equals(serverIdentity)) {
                serverManagerPlugin.getLogger().info("Received shutdown command " + serverIdentity);
                serverManagerPlugin.getServer().broadcastMessage(shutdownServerCommand.reason());
                serverManagerPlugin.getServer().shutdown();
            } else {
                serverManagerPlugin.getLogger().info("Ignored shutdown command of " + serverIdentity);
            }
        } catch (IOException e) {
            serverManagerPlugin.getLogger().severe("Failed to parse the message: " + e);
            throw new RuntimeException(e);
        }
    }
}
