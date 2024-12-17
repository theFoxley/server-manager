package fr.wildya.servermanager.common.events;

import fr.wildya.servermanager.common.ServerIdentity;
import jakarta.annotation.Nonnull;

import java.util.Objects;
import java.util.UUID;

/**
 * Response sent back to the {@link fr.wildya.servermanager.common.commands.HostGameCommand}
 *
 * @param minecraftId    the uuid of the player that asks for the host
 * @param serverIdentity the server newly created if accepted or the server already started if refused
 */
public record HostGameResponse(@Nonnull EnumResponseType responseType,
                               @Nonnull UUID minecraftId,
                               @Nonnull ServerIdentity serverIdentity) {

    @Nonnull
    public static final String NAME_EXCHANGE = "host-game-responded.fanout";

    public HostGameResponse {
        Objects.requireNonNull(responseType);
        Objects.requireNonNull(minecraftId);
        Objects.requireNonNull(serverIdentity);
    }

    public enum EnumResponseType {
        ALLOWED,
        DENIED;
    }
}
