package fr.wildya.servermanager.common.game.type;

import jakarta.annotation.Nonnull;

import java.util.Objects;

public class GameType {

    @Nonnull
    private final String referenceName;

    @Nonnull
    private final String name;

    public GameType(@Nonnull String referenceName, @Nonnull String name) {
        this.referenceName = Objects.requireNonNull(referenceName);
        this.name = Objects.requireNonNull(name);
    }
}
