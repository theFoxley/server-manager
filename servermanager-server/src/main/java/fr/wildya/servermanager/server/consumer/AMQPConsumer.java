package fr.wildya.servermanager.server.consumer;

import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.servermanager.common.configurations.AMQPConstants;
import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import fr.wildya.servermanager.common.events.GameServerShutdownEvent;
import fr.wildya.servermanager.common.events.GameServerStartupEvent;
import fr.wildya.servermanager.common.events.HostGameResponse;
import fr.wildya.servermanager.common.game.server.GameServer;
import fr.wildya.servermanager.server.configurations.AMQPConfiguration;
import fr.wildya.servermanager.server.gameserver.GameServerService;
import fr.wildya.utils.common.player.UUIDWithName;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AMQPConsumer {

    @Nonnull
    private final GameServerService gameServerService;

    @Nonnull
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public AMQPConsumer(@Nonnull final GameServerService gameServerService, @Nonnull final RabbitTemplate rabbitTemplate) {
        this.gameServerService = gameServerService;
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Listen for host game command.
     * Answer with an event
     */
    @RabbitListener(queues = HostGameCommand.NAME_QUEUE)
    public void hostGameCommand(@Nonnull final HostGameCommand hostGameCommand) {
        final UUIDWithName hostMinecraftId = hostGameCommand.hostUUIDWithName();

        final ServerIdentity serverIdentity = gameServerService.getGameHost(hostMinecraftId.minecraftId()).orElse(null);

        if (serverIdentity == null) {
            gameServerService.startNewServer(hostGameCommand)
                    .thenAcceptAsync(newServerIdentity -> rabbitTemplate.convertAndSend(AMQPConstants.HOST_GAME_RESPONDED_EXCHANGE.getName(), "", new HostGameResponse(HostGameResponse.EnumResponseType.ALLOWED, hostMinecraftId.minecraftId(), newServerIdentity)));
        } else {
            rabbitTemplate.convertAndSend(AMQPConstants.HOST_GAME_RESPONDED_EXCHANGE.getName(), "", new HostGameResponse(HostGameResponse.EnumResponseType.DENIED, hostMinecraftId.minecraftId(), serverIdentity));
        }
    }

    @RabbitListener(queues = "#{" + AMQPConfiguration.SERVER_CHANGED_QUEUE_BEAN_NAME + ".name}")
    public <T> void serverStatusChangedEvent(@Nonnull final GameServerChangedEvent<T> gameServerChangedEvent) {
        gameServerService.serverChanged(gameServerChangedEvent.serverIdentity(), gameServerChangedEvent.property(), gameServerChangedEvent.value());
    }

    @RabbitListener(queues = "#{" + AMQPConfiguration.SERVER_STARTUP_QUEUE_BEAN_NAME + ".name}")
    public void serverStartupEvent(@Nonnull final GameServerStartupEvent serverStartupEvent) {
        gameServerService.unregisterGameServer(serverStartupEvent.serverIdentity());
    }

    @RabbitListener(queues = "#{" + AMQPConfiguration.SERVER_SHUTDOWN_QUEUE_BEAN_NAME + ".name}")
    public void serverShutdownEvent(@Nonnull final GameServerShutdownEvent serverShutdownEvent) {
        gameServerService.registerGameServer(new GameServer(serverShutdownEvent.serverIdentity(), null));
    }
}
