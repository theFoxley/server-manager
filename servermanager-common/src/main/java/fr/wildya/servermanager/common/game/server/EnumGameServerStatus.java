package fr.wildya.servermanager.common.game.server;

import fr.wildya.servermanager.common.utils.IWithServerManagerCommonBundle;
import jakarta.annotation.Nonnull;

public enum EnumGameServerStatus implements IWithServerManagerCommonBundle {

    UNKNOWN("server.status.unknown"),
    BOOTING("server.status.booting"),
    WAITING("server.status.waiting"),
    PLAYING("server.status.playing"),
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
