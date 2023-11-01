package fr.wildya.servermanager.server.consumer;

import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.servermanager.common.configurations.AMQPConstants;
import fr.wildya.servermanager.common.events.HostGameRespondedEvent;
import fr.wildya.servermanager.common.events.ServerStatusChangedEvent;
import fr.wildya.servermanager.server.GameServerService;
import fr.wildya.servermanager.server.configurations.AMQPConfiguration;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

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

    @RabbitListener(queues = HostGameCommand.NAME_QUEUE)
    public void hostGameCommand(@Nonnull final HostGameCommand hostGameCommand) {
        final UUID hostMinecraftId = hostGameCommand.hostMinecraftId();
        final HostGameRespondedEvent.ResponseType responseType = gameServerService.hasGameHosted(hostMinecraftId) ? HostGameRespondedEvent.ResponseType.REFUSED : HostGameRespondedEvent.ResponseType.ACCEPTED;

        if (responseType == HostGameRespondedEvent.ResponseType.ACCEPTED) {
            gameServerService.startNewServer(hostGameCommand);
        }

        rabbitTemplate.convertAndSend(AMQPConstants.HOST_GAME_RESPONDED_EXCHANGE.getName(), "", new HostGameRespondedEvent(hostMinecraftId, responseType));
    }

    @RabbitListener(queues = "#{" + AMQPConfiguration.SERVER_CHANGED_QUEUE_BEAN_NAME + ".name}")
    public void serverStatusChangedEvent(@Nonnull final ServerStatusChangedEvent serverStatusChangedEvent) {
        gameServerService.serverStatusChanged(serverStatusChangedEvent.serverIdentity(), serverStatusChangedEvent.serverStatus());
    }
}
