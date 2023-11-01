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

    public ServerIdentity {
        Objects.requireNonNull(imageName);
        Objects.checkIndex(numberIdentifier, Integer.MAX_VALUE);
    }

    @Nonnull
    public static ServerIdentity fromString(@Nonnull final String serverIdentity) throws IllegalArgumentException {
        final String namePartOfStringId = serverIdentity.replaceFirst("[0-9]+", "");
        final String numberPartOfStringId = serverIdentity.replaceFirst("[a-zA-Z]+", "");
        if (namePartOfStringId.length() + numberPartOfStringId.length() != serverIdentity.length()) {
            throw new IllegalArgumentException(serverIdentity + " is not in format XXXYYY with XXX being a game constname and YYY a number");
        } else {
            return new ServerIdentity(namePartOfStringId, Integer.parseInt(numberPartOfStringId));
        }
    }

    @Nonnull
    public String getServerId() {
        return this.imageName + this.numberIdentifier;
    }
}