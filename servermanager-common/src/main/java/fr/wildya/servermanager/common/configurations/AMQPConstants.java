package fr.wildya.servermanager.common.configurations;

import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import fr.wildya.servermanager.common.events.GameServerShutdownEvent;
import fr.wildya.servermanager.common.events.GameServerStartupEvent;
import fr.wildya.servermanager.common.events.GameServerUpdatedEvent;
import fr.wildya.servermanager.common.events.HostGameResponse;
import jakarta.annotation.Nonnull;

public final class AMQPConstants {
    private AMQPConstants() {
    }

    @Nonnull
    public static final QueueSpec SERVER_START_COMMAND_QUEUE = new QueueSpec(HostGameCommand.NAME_QUEUE, false, false, true);

    @Nonnull
    public static final ExchangeSpec HOST_GAME_RESPONDED_EXCHANGE = new ExchangeSpec(HostGameResponse.NAME_EXCHANGE, false, true);

    @Nonnull
    public static final ExchangeSpec SERVER_CHANGED_EXCHANGE = new ExchangeSpec(GameServerChangedEvent.NAME_EXCHANGE, false, true);

    @Nonnull
    public static final ExchangeSpec SERVER_UPDATED_EXCHANGE = new ExchangeSpec(GameServerUpdatedEvent.NAME_EXCHANGE, false, true);

    @Nonnull
    public static final ExchangeSpec SERVER_STARTUP_EXCHANGE = new ExchangeSpec(GameServerStartupEvent.NAME_EXCHANGE, false, true);

    @Nonnull
    public static final ExchangeSpec SERVER_SHUTDOWN_EXCHANGE = new ExchangeSpec(GameServerShutdownEvent.NAME_EXCHANGE, false, true);

}
