package fr.wildya.servermanager.common;

import jakarta.annotation.Nonnull;

import java.util.Objects;

/**
 * Unique identifier for a game server
 *
 * @param imageName        docker image name
 * @param numberIdentifier unique number identifier
 */
public record ServerIdentity(@Nonnull String imageName, int numberIdentifier) {

    @Nonnull
    public static final String SERVER_ID_ENVIRONMENT_VARIABLE = "SERVER_ID";

    public ServerIdentity {
        Objects.requireNonNull(imageName);
        Objects.checkIndex(numberIdentifier, Integer.MAX_VALUE);
    }

    @Nonnull
    public static ServerIdentity fromString(@Nonnull final String serverIdentity) throws IllegalArgumentException {
        final String[] split = serverIdentity.split("-");
        if (split.length != 2) {
            throw new IllegalArgumentException("Invalid server identity: " + serverIdentity);
        }
        return new ServerIdentity(split[0], Integer.parseInt(split[1]));
    }

    @Override
    public String toString() {
        return getServerId();
    }

    @Nonnull
    public String getServerId() {
        return this.imageName + "-" + this.numberIdentifier;
    }
}