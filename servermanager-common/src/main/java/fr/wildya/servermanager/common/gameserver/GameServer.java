package fr.wildya.servermanager.common.gameserver;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.wildya.servermanager.common.ServerIdentity;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class GameServer {

    @Nonnull
    @JsonProperty("serverIdentity")
    private final ServerIdentity serverIdentity;

    @Nonnull
    @JsonProperty("gameServerStatus")
    private EnumGameServerStatus gameServerStatus = EnumGameServerStatus.UNKNOWN;

    @Nullable
    @JsonProperty("hostPlayer")
    private final UUID minecraftId;

    @JsonProperty("currentPlayer")
    private int currentPlayer = 0;

    @JsonProperty("maxPlayer")
    private int maxPlayer = 0;

    public GameServer(@Nonnull final ServerIdentity serverIdentity, @Nullable final UUID minecraftId) {
        this.serverIdentity = serverIdentity;
        this.minecraftId = minecraftId;
    }
}
