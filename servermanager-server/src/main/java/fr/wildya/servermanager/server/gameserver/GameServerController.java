package fr.wildya.servermanager.server.gameserver;

import fr.wildya.servermanager.common.IServerManagerController;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.servermanager.common.game.server.GameServer;
import jakarta.annotation.Nonnull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/servers")
public class GameServerController implements IServerManagerController {

    @Nonnull
    private final GameServerService gameServerService;

    @Autowired
    public GameServerController(@Nonnull final GameServerService gameServerService) {
        this.gameServerService = Objects.requireNonNull(gameServerService);
    }

    @Nonnull
    @GetMapping
    public Collection<GameServer> getAllGameServers() {
        return gameServerService.getAllGameServer();
    }

    @Nonnull
    @GetMapping("/{serverIdentity}")
    public Optional<GameServer> getGameServer(@Nonnull @PathVariable("serverIdentity") final ServerIdentity serverIdentity) {
        return gameServerService.getGameServer(serverIdentity);
    }

    @DeleteMapping("/{serverIdentity}")
    public ResponseEntity<GameServer> unregisterGameServer(@Nonnull @PathVariable("serverIdentity") final ServerIdentity serverIdentity) {
        final Optional<GameServer> optionalGameServer = gameServerService.unregisterGameServer(serverIdentity);
        return ResponseEntity.of(optionalGameServer);
    }

    @PostMapping
    public CompletableFuture<ServerIdentity> startNewGameServer(@Nonnull @RequestBody final HostGameCommand hostGameRequest) {
        return gameServerService.startNewServer(hostGameRequest);
    }
}
