package fr.wildya.servermanager.api;

import jakarta.annotation.Nonnull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.Objects;
import java.util.function.Consumer;

public class JacksonMessageListener<T> {

    @Nonnull
    private final Logger logger = LoggerFactory.getLogger(JacksonMessageListener.class);

    @Nonnull
    private final Class<? extends T> messageClass;

    @Nonnull
    private final JsonMapper objectMapper;

    @Nonnull
    private final Consumer<? super T> onMessage;

    public JacksonMessageListener(
            @Nonnull final Class<? extends T> messageClass,
            @Nonnull final JsonMapper objectMapper,
            @Nonnull final Consumer<? super T> onMessage
    ) {
        this.messageClass = Objects.requireNonNull(messageClass);
        this.objectMapper = Objects.requireNonNull(objectMapper);
        this.onMessage = Objects.requireNonNull(onMessage);
    }

    public void onMessage(@Nonnull final byte[] body) {
        logger.info("Received a message from the server");
        try {
            final T gameServerStartupEvent = objectMapper.readValue(body, messageClass);
            this.onMessage.accept(gameServerStartupEvent);
        } catch (@Nonnull final JacksonException e) {
            logger.error("Failed to parse the message ", e);
            throw new RuntimeException(e);
        }
    }
}
