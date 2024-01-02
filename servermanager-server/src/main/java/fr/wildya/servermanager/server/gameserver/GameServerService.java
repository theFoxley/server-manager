package fr.wildya.servermanager.server.gameserver;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.InspectImageResponse;
import com.github.dockerjava.api.exception.NotFoundException;
import com.github.dockerjava.api.model.HostConfig;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.servermanager.common.game.server.EnumGameServerStatus;
import fr.wildya.servermanager.common.game.server.GameServer;
import fr.wildya.servermanager.server.configurations.DockerConfiguration;
import fr.wildya.utils.common.player.UUIDWithName;
import jakarta.annotation.Nonnull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class GameServerService {

    @Nonnull
    public static final String SERVER_ID_ENVIRONMENT_VARIABLE = "SERVER_ID";

    @Nonnull
    private final Logger gameServerServiceLogger = LoggerFactory.getLogger(GameServerService.class);

    @Nonnull
    private final DockerClient dockerClient;

    @Nonnull
    private final DockerConfiguration dockerConfiguration;

    @Nonnull
    private final AtomicInteger identifierInteger = new AtomicInteger(1);

    @Nonnull
    private final Map<ServerIdentity, GameServer> serverIdentityGameServerMap = new ConcurrentHashMap<>();

    @Nonnull
    private final Map<UUID, ServerIdentity> hostIdGameServerMap = new ConcurrentHashMap<>();

    @Autowired
    public GameServerService(@Nonnull final DockerClient dockerClient, @Nonnull final DockerConfiguration dockerConfiguration) {
        this.dockerClient = dockerClient;
        this.dockerConfiguration = dockerConfiguration;
    }

    public void registerGameServer(@Nonnull final GameServer gameServer) {
        serverIdentityGameServerMap.put(gameServer.getServerIdentity(), gameServer);
        final UUIDWithName hostUuidWithName = gameServer.getHostUuidWithName();
        if (hostUuidWithName != null) {
            hostIdGameServerMap.put(hostUuidWithName.minecraftId(), gameServer.getServerIdentity());
        }
    }

    @Nonnull
    public Optional<GameServer> unregisterGameServer(@Nonnull final ServerIdentity serverIdentity) {
        final GameServer remove = serverIdentityGameServerMap.remove(serverIdentity);
        if (remove != null && remove.getHostUuidWithName() != null) {
            hostIdGameServerMap.remove(remove.getHostUuidWithName().minecraftId());
        }
        return Optional.ofNullable(remove);
    }

    @Nonnull
    public Optional<ServerIdentity> getGameHost(@Nonnull final UUID minecraftId) {
        return Optional.ofNullable(hostIdGameServerMap.get(minecraftId));
    }

    @Nonnull
    public Collection<GameServer> getAllGameServer() {
        return serverIdentityGameServerMap.values();
    }

    @Nonnull
    public Optional<GameServer> getGameServer(@Nonnull final ServerIdentity serverIdentity) {
        return Optional.ofNullable(serverIdentityGameServerMap.get(serverIdentity));
    }

    public void serverStatusChanged(@Nonnull final ServerIdentity serverIdentity, @Nonnull final EnumGameServerStatus gameServerStatus) {
        getGameServer(serverIdentity).ifPresent(gameServer -> gameServer.setGameServerStatus(gameServerStatus));
        if (gameServerStatus == EnumGameServerStatus.SHUTTING_DOWN) {
            serverIdentityGameServerMap.remove(serverIdentity);
        }
    }

    @Nonnull
    public CompletableFuture<InspectImageResponse> inspectImage(@Nonnull final String imageName) throws NotFoundException {
        return CompletableFuture.supplyAsync(dockerClient.inspectImageCmd(imageName)::exec);
    }

    @Nonnull
    public CompletableFuture<ServerIdentity> createContainerFromInspectResponse(@Nonnull final InspectImageResponse inspectImageResponse, @Nonnull final HostGameCommand serverRequestDTO) throws NotFoundException {
        final String imageResponseId = inspectImageResponse.getId();
        final List<String> repoTagList = inspectImageResponse.getRepoTags();
        if (imageResponseId == null || repoTagList == null || repoTagList.isEmpty()) {
            throw new NotFoundException("");
        }
        final String nameWithOptionalTagString = repoTagList.getFirst();
        final int indexOf = nameWithOptionalTagString.indexOf(':');

        final ServerIdentity serverIdentity = new ServerIdentity(indexOf == -1 ? nameWithOptionalTagString : nameWithOptionalTagString.substring(0, indexOf), identifierInteger.incrementAndGet());
        final String serverId = serverIdentity.getServerId();

        return CompletableFuture.supplyAsync(() -> {
            final CreateContainerResponse createContainerResponse = dockerClient.createContainerCmd(imageResponseId).withName(serverId).withEnv(SERVER_ID_ENVIRONMENT_VARIABLE + "=" + serverId,
                            // set the timezone the same as this JVM
                            "TZ=" + Calendar.getInstance().getTimeZone().getID())
                    .withAttachStdin(false)
                    .withAttachStdout(false)
                    .withAttachStderr(false)
                    .withHostConfig(HostConfig.newHostConfig().withNetworkMode(dockerConfiguration.getDockerNetworkName()).withAutoRemove(true))
                    .exec();

            dockerClient.startContainerCmd(createContainerResponse.getId()).exec();

            final GameServer gameServer = new GameServer(serverIdentity, serverRequestDTO.hostUUIDWithName());
            registerGameServer(gameServer);

            gameServerServiceLogger.info("successfully started server container {}", serverId);

            return serverIdentity;
        });
    }

    @Nonnull
    public CompletableFuture<ServerIdentity> startNewServer(@Nonnull final HostGameCommand hostGameRequest) {
        final String imageGameConstName = hostGameRequest.gameImageName();

        return inspectImage(imageGameConstName).thenComposeAsync(inspectResponse -> createContainerFromInspectResponse(inspectResponse, hostGameRequest)).exceptionally(throwable -> {
            gameServerServiceLogger.error("could not start container with image \" {} \" : {}", imageGameConstName, throwable.getMessage());
            return null;
        });
    }
}
