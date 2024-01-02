package fr.wildya.servermanager.common.events;

import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.game.server.EnumGameServerStatus;
import jakarta.annotation.Nonnull;

public record ServerStatusChangedEvent(@Nonnull ServerIdentity serverIdentity,
                                       @Nonnull EnumGameServerStatus serverStatus) {

    @Nonnull
    public static final String NAME_EXCHANGE = "server-status-changed.fanout";

}
