package fr.wildya.servermanager.server.configurations;

import com.fasterxml.jackson.annotation.JsonInclude;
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
                .serializers(new JacksonConfiguration.ServerIdentitySerializer())
                .deserializers(new JacksonConfiguration.ServerIdentityDeserializer()).build();
    }

    @Nonnull
    public static final String SERVER_CHANGED_QUEUE_BEAN_NAME = "serverChangedEventQueue";

    @Bean(SERVER_CHANGED_QUEUE_BEAN_NAME)
    public Queue serverChangedEventQueue() {
        return new AnonymousQueue();
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public Declarables getDeclarables() {
        return new Declarables(
                AMQPConstants.SERVER_START_COMMAND_QUEUE,
                AMQPConstants.HOST_GAME_RESPONDED_EXCHANGE,
                AMQPConstants.SERVER_STATUS_CHANGED_EXCHANGE,
                BindingBuilder.bind(serverChangedEventQueue()).to(AMQPConstants.SERVER_STATUS_CHANGED_EXCHANGE)
        );
    }

}
