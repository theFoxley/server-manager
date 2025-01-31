package fr.wildya.servermanager.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Nonnull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;

import java.io.IOException;
import java.util.Objects;
import java.util.function.Consumer;

public class JacksonMessageListener<T> implements MessageListener {

    @Nonnull
    private final Logger logger = LoggerFactory.getLogger(JacksonMessageListener.class);

    @Nonnull
    private final Class<? extends T> messageClass;

    @Nonnull
    private final ObjectMapper objectMapper;

    @Nonnull
    private final Consumer<? super T> onMessage;

    public JacksonMessageListener(
            @Nonnull final Class<? extends T> messageClass,
            @Nonnull final ObjectMapper objectMapper,
            @Nonnull final Consumer<? super T> onMessage
    ) {
        this.messageClass = Objects.requireNonNull(messageClass);
        this.objectMapper = Objects.requireNonNull(objectMapper);
        this.onMessage = Objects.requireNonNull(onMessage);
    }

    @Override
    public void onMessage(Message message) {
        logger.info("Received a message from the server");
        try {
            final T gameServerStartupEvent = objectMapper.readValue(message.getBody(), messageClass);
            this.onMessage.accept(gameServerStartupEvent);
        } catch (@Nonnull final IOException e) {
            logger.error("Failed to parse the message ", e);
            throw new RuntimeException(e);
        }
    }
}
