package fr.wildya.servermanager.common.events;

import fr.wildya.servermanager.common.ServerIdentity;
import jakarta.annotation.Nonnull;

import java.util.Objects;

public record GameServerStartupEvent(@Nonnull ServerIdentity serverIdentity) {

    @Nonnull
    public static final String NAME_EXCHANGE = "server-startup.fanout";

    public GameServerStartupEvent {
        Objects.requireNonNull(serverIdentity);
    }
}
