package fr.wildya.servermanager.server.gameserver;

import com.github.dockerjava.api.DockerClient;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.game.server.GameServer;
import fr.wildya.servermanager.common.game.server.GameServerProperties;
import fr.wildya.servermanager.server.configurations.DockerConfiguration;
import fr.wildya.servermanager.server.configurations.ServerCountConfiguration;
import fr.wildya.utils.common.player.UUIDWithName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class GameServerServiceTest {

    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);

    private final GameServerService service = new GameServerService(
            mock(DockerClient.class),
            mock(DockerConfiguration.class),
            mock(ServerCountConfiguration.class),
            rabbitTemplate);

    private final ServerIdentity identity = new ServerIdentity("kitffa", 1);

    private final UUID host = UUID.randomUUID();

    @Test
    void remembersWhoHostsAServerUntilItIsUnregistered() {
        service.registerGameServer(new GameServer(identity, new UUIDWithName(host, "foxley")));
        assertEquals(Optional.of(identity), service.getGameHost(host));

        service.unregisterGameServer(identity);

        assertTrue(service.getGameHost(host).isEmpty());
        assertTrue(service.getGameServer(identity).isEmpty());
    }

    @Test
    void appliesAChangeAndPublishesTheUpdatedServer() {
        service.registerGameServer(new GameServer(identity, null));

        service.serverChanged(identity, GameServerProperties.CURRENT_PLAYER_PROPERTY, 12);

        assertEquals(12, service.getGameServer(identity).orElseThrow().getCurrentPlayer());
        verify(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));
    }
}
