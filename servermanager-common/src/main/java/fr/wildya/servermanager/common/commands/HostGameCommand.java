package fr.wildya.servermanager.common.commands;

import fr.wildya.utils.common.player.UUIDWithName;
import jakarta.annotation.Nonnull;

/**
 * Record that store a command to host a game, from a player
 */
public record HostGameCommand(@Nonnull UUIDWithName hostUUIDWithName, @Nonnull String gameImageName) {
    @Nonnull
    public static final String NAME_QUEUE = "host-game-command";
}
