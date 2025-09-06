package fr.wildya.servermanager.common.game.server;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class GameServerProperties {

    @Nonnull
    public static final GameServerProperty<Instant> STARTUP_INSTANT = new DefaultGameServerProperty<>("start_instant", Instant.class, GameServer::getRegisterInstant, (gameServer, instant) -> {/*no setter*/});

    @Nonnull
    public static final GameServerProperty<String> MINECRAFT_VERSION_PROPERTY = new DefaultGameServerProperty<>("minecraft_version", String.class, GameServer::getMinecraftVersion, GameServer::setMinecraftVersion);

    @Nonnull
    public static final GameServerProperty<Void> LAST_HEARTBEAT = new DefaultGameServerProperty<>("last_heartbeat", Void.class, gameServer -> null, (gameServer, instant) -> gameServer.setLastHeartbeat(Instant.now()));

    @Nonnull
    public static final GameServerProperty<EnumGameServerStatus> STATUS_PROPERTY = new DefaultGameServerProperty<>("status", EnumGameServerStatus.class, GameServer::getGameServerStatus, GameServer::setGameServerStatus);

    @Nonnull
    public static final GameServerProperty<String> MAP_NAME_PROPERTY = new DefaultGameServerProperty<>("map_name", String.class, GameServer::getMapName, GameServer::setMapName);

    @Nonnull
    public static final GameServerProperty<Integer> CURRENT_PLAYER_PROPERTY = new DefaultGameServerProperty<>("player_count", Integer.class, GameServer::getCurrentPlayer, GameServer::setCurrentPlayer);

    @Nonnull
    public static final GameServerProperty<Integer> MAX_PLAYER_PROPERTY = new DefaultGameServerProperty<>("max_player", Integer.class, GameServer::getMaxPlayer, GameServer::setMaxPlayer);

    @Nonnull
    public static final GameServerProperty<TeamWithPlayer[]> TEAM_LIST_PROPERTY = new DefaultGameServerProperty<>("team_list", TeamWithPlayer[].class, GameServer::getTeamWithPlayer, GameServer::setTeamWithPlayer);

    @Nonnull
    public static List<GameServerProperty<?>> getServerPropertyList() {
        return List.of(STARTUP_INSTANT, MINECRAFT_VERSION_PROPERTY, LAST_HEARTBEAT, STATUS_PROPERTY, MAP_NAME_PROPERTY, CURRENT_PLAYER_PROPERTY, MAX_PLAYER_PROPERTY, TEAM_LIST_PROPERTY);
    }

    record DefaultGameServerProperty<T>(@Nonnull String referenceName,
                                        @Nonnull Class<T> propertyClass,
                                        @Nonnull Function<GameServer, T> getterFunction,
                                        @Nonnull BiConsumer<GameServer, T> setterConsumer
    ) implements GameServerProperty<T> {

        public DefaultGameServerProperty {
            Objects.requireNonNull(referenceName);
            Objects.requireNonNull(propertyClass);
            Objects.requireNonNull(getterFunction);
            Objects.requireNonNull(setterConsumer);
        }

        @Nonnull
        @Override
        public Class<T> getPropertyClass() {
            return propertyClass;
        }

        @Nonnull
        @Override
        public String getReferenceName() {
            return referenceName;
        }

        @Nullable
        @Override
        public T getProperty(@Nonnull GameServer gameServer) {
            return getterFunction.apply(gameServer);
        }

        @Override
        public void setProperty(@Nonnull GameServer gameServer, @Nullable T value) {
            setterConsumer.accept(gameServer, value);
        }
    }

}
