package fr.wildya.servermanager.common.game.server;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.utils.common.player.UUIDWithName;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;
import java.time.Instant;

@Getter
@Setter
public class GameServer {

    @Nonnull
    public static final Duration HEARTBEAT_RATE = Duration.ofSeconds(5);

    @Nonnull
    @JsonProperty("serverIdentity")
    private final ServerIdentity serverIdentity;

    /**
     * Instant at which the game server registered
     */
    @Nonnull
    @JsonProperty("registerInstant")
    private final Instant registerInstant;

    /**
     * Instant at which the game server registered
     */
    @Nonnull
    @JsonProperty("minecraftVersion")
    private String minecraftVersion;

    /**
     * Instant of the last heartbeat received
     * If longer than 3 * {@link GameServer#HEARTBEAT_RATE}, the server should be disconnected
     */
    @Nonnull
    @JsonProperty("lastHeartbeat")
    private Instant lastHeartbeat;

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
    private TeamWithPlayer[] teamWithPlayer = new TeamWithPlayer[0];

    public GameServer(@Nonnull final ServerIdentity serverIdentity, @Nullable final UUIDWithName hostUuidWithName) {
        this.serverIdentity = serverIdentity;
        this.registerInstant = Instant.now();
        this.lastHeartbeat = Instant.now();
        this.hostUuidWithName = hostUuidWithName;
    }
}
