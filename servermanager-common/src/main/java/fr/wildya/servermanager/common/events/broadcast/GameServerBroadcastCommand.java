package fr.wildya.servermanager.common.events.broadcast;

import jakarta.annotation.Nonnull;

public record GameServerBroadcastCommand() {

    @Nonnull
    private static final String NAME_EXCHANGE = "server-broadcast-command.fanout";

}
