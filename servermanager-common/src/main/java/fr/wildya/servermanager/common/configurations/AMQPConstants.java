package fr.wildya.servermanager.common.configurations;

import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.servermanager.common.events.HostGameRespondedEvent;
import fr.wildya.servermanager.common.events.ServerStatusChangedEvent;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;

public final class AMQPConstants {
    private AMQPConstants() {
    }

    @Nonnull
    public static final Queue SERVER_START_COMMAND_QUEUE = new Queue(HostGameCommand.NAME_QUEUE, false);

    @Nonnull
    public static final FanoutExchange HOST_GAME_RESPONDED_EXCHANGE = new FanoutExchange(HostGameRespondedEvent.NAME_EXCHANGE);

    @Nonnull
    public static final FanoutExchange SERVER_STATUS_CHANGED_EXCHANGE = new FanoutExchange(ServerStatusChangedEvent.NAME_EXCHANGE);

}
