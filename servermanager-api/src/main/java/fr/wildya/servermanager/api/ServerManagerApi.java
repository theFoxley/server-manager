package fr.wildya.servermanager.api;

import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.utils.common.player.UUIDWithName;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

public class ServerManagerApi {

    @Nonnull
    private final ConnectionFactory connectionFactory;

    @Nonnull
    private final AmqpAdmin amqpAdmin;

    @Nonnull
    private final RabbitTemplate rabbitTemplate;

    public ServerManagerApi(@Nonnull final ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
        this.amqpAdmin = new RabbitAdmin(connectionFactory);
        this.rabbitTemplate = new RabbitTemplate(connectionFactory);
    }

    public void hostGame(@Nonnull UUIDWithName hostUUIDWithName, @Nonnull String gameImageName) {
        rabbitTemplate.convertAndSend(HostGameCommand.NAME_QUEUE, "", new HostGameCommand(hostUUIDWithName, gameImageName));
    }

}
