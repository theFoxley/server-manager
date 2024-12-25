package fr.wildya.servermanager.server.consumer;

import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import jakarta.annotation.Nonnull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class WebSocketConsumer {

    @Nonnull
    private final SimpMessagingTemplate template;

    @Autowired
    public WebSocketConsumer(@Nonnull final SimpMessagingTemplate template) {
        this.template = Objects.requireNonNull(template);
    }

    public void fireGreeting(@Nonnull final GameServerChangedEvent<?> gameServerChangedEvent) {
        System.out.println("Fire");
        this.template.convertAndSend("/topic/serverUpdate", gameServerChangedEvent);
    }
}
