package fr.wildya.servermanager.common.commands;

import fr.wildya.servermanager.common.ServerIdentity;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.core.FanoutExchange;

import java.util.Objects;

/**
 * Command to shutdown a Spigot server
 */
public record ShutdownServerCommand(
        // TODO for now, it is filter by the payload, but we can do routing with rabbitmq
        @Nonnull ServerIdentity serverIdentity,
        @Nonnull String reason
) {

    @Nonnull
    private static final String SHUTDOWN_SERVER_EXCHANGE_NAME = "shutdown_server.fanout";

    @Nonnull
    public static final FanoutExchange SHUTDOWN_SERVER_EXCHANGE = new FanoutExchange(ShutdownServerCommand.SHUTDOWN_SERVER_EXCHANGE_NAME, false, true);

    public ShutdownServerCommand {
        Objects.requireNonNull(serverIdentity);
        Objects.requireNonNull(reason);
    }

}
