package fr.wildya.servermanager.common.events;

import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.game.server.GameServerProperty;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.Objects;

/**
 * Event fired when a server changes its status
 *
 * @param serverIdentity identity of the game server that was updated
 * @param property       the property of the game server that was updated
 * @param value          the new value
 */
public record GameServerChangedEvent<T>(@Nonnull ServerIdentity serverIdentity,
                                        @Nonnull GameServerProperty<T> property,
                                        @Nullable T value) {

    @Nonnull
    public static final String NAME_EXCHANGE = "server-status-changed.fanout";

    public GameServerChangedEvent {
        Objects.requireNonNull(serverIdentity);
        Objects.requireNonNull(property);
    }

}
