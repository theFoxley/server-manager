package fr.wildya.servermanager.common.game.server;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public interface GameServerProperty<T> {

    @Nonnull
    String getReferenceName();

    @Nullable
    T getProperty(@Nonnull final GameServer gameServer);

    void setProperty(@Nonnull final GameServer gameServer, @Nullable final T value);

    /**
     * Used for deserialization
     *
     * @return the class of the property
     */
    @Nonnull
    Class<T> getPropertyClass();

}
