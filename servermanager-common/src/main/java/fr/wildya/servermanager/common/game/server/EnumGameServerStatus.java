package fr.wildya.servermanager.common.game.server;

import fr.wildya.servermanager.common.utils.IWithServerManagerCommonBundle;
import jakarta.annotation.Nonnull;

public enum EnumGameServerStatus implements IWithServerManagerCommonBundle {

    /**
     * Unknown status, can be the initial status
     */
    UNKNOWN("server.status.unknown"),
    /**
     * The server is currently unavailable but should be available soon
     */
    BOOTING("server.status.booting"),
    /**
     * The server waits for new players that will be able to play
     */
    WAITING("server.status.waiting"),
    /**
     * The server is available but not for playing, only spectating
     */
    PLAYING("server.status.playing"),
    /**
     * The server is shutting down, unavailable and should be no more available
     */
    SHUTTING_DOWN("server.status.shutting-down");

    @Nonnull
    private final String bundleKey;

    EnumGameServerStatus(@Nonnull final String bundleKey) {
        this.bundleKey = bundleKey;
    }

    @Nonnull
    @Override
    public String getBundleKey() {
        return bundleKey;
    }
}
