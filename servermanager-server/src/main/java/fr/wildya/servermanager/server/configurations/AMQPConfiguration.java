package fr.wildya.servermanager.server.configurations;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.wildya.servermanager.common.commands.ShutdownServerCommand;
import fr.wildya.servermanager.common.configurations.AMQPConstants;
import fr.wildya.servermanager.common.configurations.JacksonConfiguration;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.core.AnonymousQueue;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AMQPConfiguration {

    @Bean
    @Nonnull
    public Jackson2ObjectMapperBuilderCustomizer jsonCustomizer() {
        return builder -> builder
                .serializationInclusion(JsonInclude.Include.NON_NULL)
                .serializers(new JacksonConfiguration.ServerIdentitySerializer(), new JacksonConfiguration.GameServerChangedEventSerializer<>())
                .deserializers(new JacksonConfiguration.ServerIdentityDeserializer(), new JacksonConfiguration.GameServerChangedEventDeserializer<>())
                .build();
    }

    @Nonnull
    public static final String SERVER_CHANGED_QUEUE_BEAN_NAME = "serverChangedEventQueue";

    @Nonnull
    public static final String SERVER_STARTUP_QUEUE_BEAN_NAME = "serverStartupEventQueue";

    @Nonnull
    public static final String SERVER_SHUTDOWN_QUEUE_BEAN_NAME = "serverShutdownEventQueue";

    @Bean(SERVER_CHANGED_QUEUE_BEAN_NAME)
    public Queue serverChangedEventQueue() {
        return new AnonymousQueue();
    }

    @Bean(SERVER_STARTUP_QUEUE_BEAN_NAME)
    public Queue serverStartupEventQueue() {
        return new AnonymousQueue();
    }

    @Bean(SERVER_SHUTDOWN_QUEUE_BEAN_NAME)
    public Queue serverShutdownEventQueue() {
        return new AnonymousQueue();
    }

    @Bean
    public MessageConverter jsonMessageConverter(@Nonnull final ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public Declarables getDeclarables() {
        return new Declarables(
                AMQPConstants.SERVER_START_COMMAND_QUEUE,
                AMQPConstants.HOST_GAME_RESPONDED_EXCHANGE,
                ShutdownServerCommand.SHUTDOWN_SERVER_EXCHANGE,
                AMQPConstants.SERVER_CHANGED_EXCHANGE,
                AMQPConstants.SERVER_UPDATED_EXCHANGE,
                AMQPConstants.SERVER_STARTUP_EXCHANGE,
                AMQPConstants.SERVER_SHUTDOWN_EXCHANGE,
                BindingBuilder.bind(serverChangedEventQueue()).to(AMQPConstants.SERVER_CHANGED_EXCHANGE),
                BindingBuilder.bind(serverStartupEventQueue()).to(AMQPConstants.SERVER_STARTUP_EXCHANGE),
                BindingBuilder.bind(serverShutdownEventQueue()).to(AMQPConstants.SERVER_SHUTDOWN_EXCHANGE)
        );
    }

}
