package fr.wildya.servermanager.common;

import fr.wildya.servermanager.common.game.server.GameServer;
import jakarta.annotation.Nonnull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Collection;
import java.util.Optional;

public interface IServerManagerController {

    @Nonnull
    @GetMapping
    Collection<GameServer> getAllGameServers();

    @Nonnull
    @GetMapping("/{serverIdentity}")
    Optional<GameServer> getGameServer(@PathVariable("serverIdentity") @Nonnull final ServerIdentity serverIdentity);

}
