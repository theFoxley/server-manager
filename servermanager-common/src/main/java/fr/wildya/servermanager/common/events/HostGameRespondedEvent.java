package fr.wildya.servermanager.common.events;

import jakarta.annotation.Nonnull;

import java.util.UUID;

public record HostGameRespondedEvent(@Nonnull UUID minecraftId, @Nonnull ResponseType responseType) {
    @Nonnull
    public static final String NAME_EXCHANGE = "host-game-responded.fanout";

    public enum ResponseType {
        ACCEPTED,
        REFUSED;
    }
}
