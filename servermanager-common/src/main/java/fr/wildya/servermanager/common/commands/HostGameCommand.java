package fr.wildya.servermanager.common.commands;

import jakarta.annotation.Nonnull;

import java.util.UUID;

public record HostGameCommand(@Nonnull UUID hostMinecraftId, @Nonnull String imageName) {
    @Nonnull
    public static final String NAME_QUEUE = "host-game-command";
}
