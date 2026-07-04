package fr.wildya.servermanager.server.configurations;

import fr.wildya.servermanager.common.commands.ShutdownServerCommand;
import fr.wildya.servermanager.common.configurations.ExchangeSpec;
import fr.wildya.servermanager.common.configurations.QueueSpec;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;

/**
 * Real Spring AMQP entities for this module's {@code Declarables}/{@code RabbitListener} wiring,
 * built from the plain, dependency-free specs in servermanager-common.
 */
public final class AMQPConstants {
    private AMQPConstants() {
    }

    @Nonnull
    public static final Queue SERVER_START_COMMAND_QUEUE = toQueue(fr.wildya.servermanager.common.configurations.AMQPConstants.SERVER_START_COMMAND_QUEUE);

    @Nonnull
    public static final FanoutExchange HOST_GAME_RESPONDED_EXCHANGE = toExchange(fr.wildya.servermanager.common.configurations.AMQPConstants.HOST_GAME_RESPONDED_EXCHANGE);

    @Nonnull
    public static final FanoutExchange SERVER_CHANGED_EXCHANGE = toExchange(fr.wildya.servermanager.common.configurations.AMQPConstants.SERVER_CHANGED_EXCHANGE);

    @Nonnull
    public static final FanoutExchange SERVER_UPDATED_EXCHANGE = toExchange(fr.wildya.servermanager.common.configurations.AMQPConstants.SERVER_UPDATED_EXCHANGE);

    @Nonnull
    public static final FanoutExchange SERVER_STARTUP_EXCHANGE = toExchange(fr.wildya.servermanager.common.configurations.AMQPConstants.SERVER_STARTUP_EXCHANGE);

    @Nonnull
    public static final FanoutExchange SERVER_SHUTDOWN_EXCHANGE = toExchange(fr.wildya.servermanager.common.configurations.AMQPConstants.SERVER_SHUTDOWN_EXCHANGE);

    @Nonnull
    public static final FanoutExchange SHUTDOWN_SERVER_EXCHANGE = toExchange(ShutdownServerCommand.SHUTDOWN_SERVER_EXCHANGE);

    @Nonnull
    public static Queue toQueue(@Nonnull final QueueSpec spec) {
        return new Queue(spec.name(), spec.durable(), spec.exclusive(), spec.autoDelete());
    }

    @Nonnull
    public static FanoutExchange toExchange(@Nonnull final ExchangeSpec spec) {
        return new FanoutExchange(spec.name(), spec.durable(), spec.autoDelete());
    }
}
