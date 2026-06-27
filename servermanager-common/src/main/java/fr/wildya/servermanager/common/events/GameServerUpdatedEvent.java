package fr.wildya.servermanager.common.events;

import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.game.server.GameServer;
import jakarta.annotation.Nonnull;

import java.util.Objects;

/**
 * Event fired after any property change is applied to a GameServer.
 * Carries the full entity so consumers can replace their cached entry atomically
 * without needing a property-by-property mapping.
 */
public record GameServerUpdatedEvent(@Nonnull ServerIdentity serverIdentity,
                                     @Nonnull GameServer server) {

    @Nonnull
    public static final String NAME_EXCHANGE = "server-updated.fanout";

    public GameServerUpdatedEvent {
        Objects.requireNonNull(serverIdentity);
        Objects.requireNonNull(server);
    }
}
