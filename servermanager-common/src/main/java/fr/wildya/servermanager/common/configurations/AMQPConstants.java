package fr.wildya.servermanager.common.configurations;

import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import fr.wildya.servermanager.common.events.GameServerShutdownEvent;
import fr.wildya.servermanager.common.events.GameServerStartupEvent;
import fr.wildya.servermanager.common.events.GameServerUpdatedEvent;
import fr.wildya.servermanager.common.events.HostGameResponse;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;

public final class AMQPConstants {
    private AMQPConstants() {
    }

    @Nonnull
    public static final Queue SERVER_START_COMMAND_QUEUE = new Queue(HostGameCommand.NAME_QUEUE, false, false, true);

    @Nonnull
    public static final FanoutExchange HOST_GAME_RESPONDED_EXCHANGE = new FanoutExchange(HostGameResponse.NAME_EXCHANGE, false, true);

    @Nonnull
    public static final FanoutExchange SERVER_CHANGED_EXCHANGE = new FanoutExchange(GameServerChangedEvent.NAME_EXCHANGE, false, true);

    @Nonnull
    public static final FanoutExchange SERVER_UPDATED_EXCHANGE = new FanoutExchange(GameServerUpdatedEvent.NAME_EXCHANGE, false, true);

    @Nonnull
    public static final FanoutExchange SERVER_STARTUP_EXCHANGE = new FanoutExchange(GameServerStartupEvent.NAME_EXCHANGE, false, true);

    @Nonnull
    public static final FanoutExchange SERVER_SHUTDOWN_EXCHANGE = new FanoutExchange(GameServerShutdownEvent.NAME_EXCHANGE, false, true);

}
