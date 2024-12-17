package fr.wildya.servermanager.api.listeners;

import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.events.HostGameResponse;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.UUID;

public class HostGameRespondedListener implements MessageListener {

    @Nonnull
    private final RabbitTemplate rabbitTemplate;

    public HostGameRespondedListener(@Nonnull final RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void onMessage(@Nonnull final Message message) {
        final Object o = rabbitTemplate.getMessageConverter().fromMessage(message);
        if (o instanceof HostGameResponse(
                HostGameResponse.EnumResponseType responseType, UUID minecraftId, ServerIdentity serverIdentity
        )) {
//            proxyServer.getPlayer(playerId)
//                    .ifPresent(player -> player.sendMessage(Component.text(message1)));
        }
    }
}
