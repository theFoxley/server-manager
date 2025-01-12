package fr.wildya.servermanager.server.players;


import fr.wildya.servermanager.common.game.server.GameServer;
import fr.wildya.servermanager.server.gameserver.GameServerService;
import jakarta.annotation.Nonnull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/players")
public class PlayerController {

    @Nonnull
    private final GameServerService gameServerService;

    @Autowired
    public PlayerController(@Nonnull final GameServerService gameServerService) {
        this.gameServerService = Objects.requireNonNull(gameServerService);
    }

    @Nonnull
    @GetMapping("/{minecraftId}/server")
    public Optional<GameServer> getGameServerOfPlayer(@Nonnull @PathVariable("minecraftId") final UUID minecraftId) {
        return gameServerService.getGameServerOfPlayer(minecraftId);
    }

}
