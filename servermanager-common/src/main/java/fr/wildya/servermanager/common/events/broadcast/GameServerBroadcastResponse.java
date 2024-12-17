package fr.wildya.servermanager.common.events.broadcast;

import fr.wildya.servermanager.common.game.server.GameServer;
import jakarta.annotation.Nonnull;

import java.util.Objects;

public record GameServerBroadcastResponse(@Nonnull GameServer gameServer) {

    public GameServerBroadcastResponse {
        Objects.requireNonNull(gameServer);
    }

}
