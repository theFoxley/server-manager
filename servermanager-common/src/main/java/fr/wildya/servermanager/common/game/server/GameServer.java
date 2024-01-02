package fr.wildya.servermanager.common.game.server;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.utils.common.player.UUIDWithName;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GameServer {

    @Nonnull
    @JsonProperty("serverIdentity")
    private final ServerIdentity serverIdentity;

    /**
     * Status of the game
     */
    @Nonnull
    @JsonProperty("gameServerStatus")
    private EnumGameServerStatus gameServerStatus = EnumGameServerStatus.UNKNOWN;

    /**
     * Name of the map that is currently played by this game
     */
    @Nullable
    @JsonProperty("mapName")
    private String mapName;

    @Nullable
    @JsonProperty("hostUUIDWithName")
    private final UUIDWithName hostUuidWithName;

    @JsonProperty("currentPlayer")
    private int currentPlayer = 0;

    @JsonProperty("maxPlayer")
    private int maxPlayer = 0;

    @JsonProperty("teamList")
    private TeamWithPlayer[] teamWithPlayer;

    public GameServer(@Nonnull final ServerIdentity serverIdentity, @Nullable final UUIDWithName hostUuidWithName) {
        this.serverIdentity = serverIdentity;
        this.hostUuidWithName = hostUuidWithName;
    }
}
