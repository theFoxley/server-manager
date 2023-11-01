package fr.wildya.servermanager.api.configurations;

import fr.wildya.servermanager.common.configurations.AMQPConstants;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.core.AnonymousQueue;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AMQPConfiguration {

    @Nonnull
    public static final String LAUNCHED_QUEUE_BEAN_NAME = "launchedEventQueue";

    @Bean(LAUNCHED_QUEUE_BEAN_NAME)
    public Queue launchedEventQueue() {
        return new AnonymousQueue();
    }

    @Bean
    public Declarables getDeclarables() {
        final Queue queue = launchedEventQueue();
        return new Declarables(AMQPConstants.SERVER_START_COMMAND_QUEUE, AMQPConstants.SERVER_STATUS_CHANGED_EXCHANGE, BindingBuilder.bind(queue).to(AMQPConstants.SERVER_STATUS_CHANGED_EXCHANGE));
    }

}
