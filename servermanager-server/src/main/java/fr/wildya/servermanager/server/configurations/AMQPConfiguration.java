package fr.wildya.servermanager.server.configurations;

import com.fasterxml.jackson.annotation.JsonInclude;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.commands.ShutdownServerCommand;
import fr.wildya.servermanager.common.configurations.AMQPConstants;
import fr.wildya.servermanager.common.configurations.JacksonConfiguration;
import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.core.AnonymousQueue;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

@Configuration
public class AMQPConfiguration {

    @Bean
    @Nonnull
    public JsonMapperBuilderCustomizer jacksonCustomizer() {
        final SimpleModule simpleModule = new SimpleModule();
        simpleModule.addSerializer(new JacksonConfiguration.ServerIdentitySerializer());
        simpleModule.addSerializer(new JacksonConfiguration.GameServerChangedEventSerializer<>());

        simpleModule.addDeserializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentityDeserializer());
        simpleModule.addDeserializer(GameServerChangedEvent.class, new JacksonConfiguration.GameServerChangedEventDeserializer<>());

        return builder -> builder
                .changeDefaultPropertyInclusion((_) -> JsonInclude.Value.ALL_NON_NULL)
                .addModule(simpleModule)
                ;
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
    public MessageConverter jsonMessageConverter(@Nonnull final JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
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
