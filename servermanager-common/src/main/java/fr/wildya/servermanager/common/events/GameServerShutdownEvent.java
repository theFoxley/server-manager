package fr.wildya.servermanager.common.events;

import fr.wildya.servermanager.common.ServerIdentity;
import jakarta.annotation.Nonnull;

import java.util.Objects;

public record GameServerShutdownEvent(@Nonnull ServerIdentity serverIdentity) {

    @Nonnull
    public static final String NAME_EXCHANGE = "server-shutdown.fanout";

    public GameServerShutdownEvent {
        Objects.requireNonNull(serverIdentity);
    }
}
