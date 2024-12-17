package fr.wildya.servermanager.spigot;

import fr.wildya.servermanager.common.game.server.GameServer;
import fr.wildya.servermanager.common.game.server.GameServerProperties;
import jakarta.annotation.Nonnull;

import java.util.Objects;

/**
 * Runnable executed each second on the main thread, if the server crashes the runnable won't be executed
 */
public class HeartbeatRunnable implements Runnable {

    @Nonnull
    private final ServerManagerPlugin serverManagerPlugin;

    public HeartbeatRunnable(@Nonnull final ServerManagerPlugin serverManagerPlugin) {
        this.serverManagerPlugin = Objects.requireNonNull(serverManagerPlugin);
    }

    @Override
    public void run() {
        serverManagerPlugin.sendServerUpdate(GameServerProperties.LAST_HEARTBEAT, null);
    }

    public int getDelay() {
        // every second
        return Math.toIntExact(GameServer.HEARTBEAT_RATE.getSeconds() * 20);
    }
}
