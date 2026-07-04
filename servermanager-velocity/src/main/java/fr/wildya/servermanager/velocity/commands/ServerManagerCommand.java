package fr.wildya.servermanager.velocity.commands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.wildya.servermanager.api.ServerManagerHttpClient;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.servermanager.velocity.localization.ServerManagerVelocityBundle;
import fr.wildya.utils.common.player.UUIDWithName;
import jakarta.annotation.Nonnull;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class ServerManagerCommand implements WildyaGroupCommand {

    private static final String PERMISSION = "server_manager.command";

    @Nonnull
    private final ServerManagerHttpClient serverManagerHttpClient;

    @Nonnull
    private final Collection<WildyaSimpleCommand> subCommands;

    public ServerManagerCommand(@Nonnull final ServerManagerHttpClient serverManagerHttpClient) {
        this.serverManagerHttpClient = Objects.requireNonNull(serverManagerHttpClient);
        this.subCommands = List.of(
                new InspectSubCommand(),
                new ListSubCommand(),
                new RunSubCommand()
        );
    }

    @Nonnull
    @Override
    public String getReferenceName() {
        return "servermanager";
    }

    @Nonnull
    @Override
    public Collection<WildyaSimpleCommand> getSubCommands() {
        return subCommands;
    }

    @Override
    public void execute(@Nonnull final CommandSource source, @Nonnull final String[] arguments) {
        if (!source.hasPermission(PERMISSION)) {
            final Locale locale = source instanceof Player p ? p.getPlayerSettings().getLocale() : Locale.getDefault();
            source.sendMessage(Component.text(
                            ServerManagerVelocityBundle.getString(locale, "server_manager.no_permission"))
                    .color(NamedTextColor.RED));
            return;
        }
        WildyaGroupCommand.super.execute(source, arguments);
    }

    private static Locale localeOf(@Nonnull final CommandSource source) {
        return source instanceof Player p ? p.getPlayerSettings().getLocale() : Locale.getDefault();
    }

    private class InspectSubCommand implements WildyaSimpleCommand {

        @Nonnull
        @Override
        public String getReferenceName() {
            return "inspect";
        }

        @Override
        public void execute(@Nonnull final CommandSource source, @Nonnull final String[] arguments) {
            final Locale locale = localeOf(source);

            if (arguments.length < 1) {
                source.sendPlainMessage(ServerManagerVelocityBundle.getString(locale, "server_manager.inspect.usage"));
                return;
            }

            final ServerIdentity serverIdentity;
            try {
                serverIdentity = ServerIdentity.fromString(arguments[0]);
            } catch (final IllegalArgumentException e) {
                source.sendMessage(Component.text(
                                ServerManagerVelocityBundle.getString(locale, "server_manager.inspect.invalid_id", e.getMessage()))
                        .color(NamedTextColor.RED));
                return;
            }

            serverManagerHttpClient.getServer(serverIdentity)
                    .thenAccept(gameServer -> {
                        source.sendMessage(Component.text(
                                        ServerManagerVelocityBundle.getString(locale, "server_manager.inspect.header", serverIdentity))
                                .color(NamedTextColor.GOLD));
                        source.sendMessage(Component.text(
                                ServerManagerVelocityBundle.getString(locale, "server_manager.inspect.status", gameServer.getGameServerStatus())));
                        source.sendMessage(Component.text(
                                ServerManagerVelocityBundle.getString(locale, "server_manager.inspect.version", gameServer.getMinecraftVersion())));
                        source.sendMessage(Component.text(
                                ServerManagerVelocityBundle.getString(locale, "server_manager.inspect.players", gameServer.getCurrentPlayer(), gameServer.getMaxPlayer())));
                        source.sendMessage(Component.text(
                                ServerManagerVelocityBundle.getString(locale, "server_manager.inspect.heartbeat", gameServer.getLastHeartbeat())));
                        if (gameServer.getMapName() != null) {
                            source.sendMessage(Component.text(
                                    ServerManagerVelocityBundle.getString(locale, "server_manager.inspect.map", gameServer.getMapName())));
                        }
                    })
                    .exceptionally(err -> {
                        source.sendMessage(Component.text(
                                        ServerManagerVelocityBundle.getString(locale, "server_manager.inspect.not_found", serverIdentity))
                                .color(NamedTextColor.RED));
                        return null;
                    });
        }

        @Nonnull
        @Override
        public CompletableFuture<List<String>> suggestAsync(@Nonnull final CommandSource source, @Nonnull final String[] arguments) {
            if (arguments.length > 1) {
                return CompletableFuture.completedFuture(List.of());
            }
            final String prefix = arguments.length == 1 ? arguments[0].toLowerCase() : "";
            return serverManagerHttpClient.listServers()
                    .thenApply(gameServers -> gameServers.stream()
                            .map(gs -> gs.getServerIdentity().toString())
                            .filter(id -> id.toLowerCase().startsWith(prefix))
                            .toList());
        }
    }

    private class ListSubCommand implements WildyaSimpleCommand {

        @Nonnull
        @Override
        public String getReferenceName() {
            return "list";
        }

        @Override
        public void execute(@Nonnull final CommandSource source, @Nonnull final String[] arguments) {
            final Locale locale = localeOf(source);

            serverManagerHttpClient.listServers()
                    .thenAccept(servers -> {
                        source.sendMessage(Component.text(
                                        ServerManagerVelocityBundle.getString(locale, "server_manager.list.header", servers.size()))
                                .color(NamedTextColor.GOLD));
                        servers.forEach(gs -> source.sendMessage(
                                Component.text("- " + gs.getServerIdentity() + " [" + gs.getGameServerStatus() + "]")));
                    })
                    .exceptionally(err -> {
                        source.sendMessage(Component.text(
                                        ServerManagerVelocityBundle.getString(locale, "server_manager.list.error"))
                                .color(NamedTextColor.RED));
                        return null;
                    });
        }
    }

    private class RunSubCommand implements WildyaSimpleCommand {

        @Nonnull
        @Override
        public String getReferenceName() {
            return "run";
        }

        @Override
        public void execute(@Nonnull final CommandSource source, @Nonnull final String[] arguments) {
            final Locale locale = localeOf(source);

            if (!(source instanceof Player player)) {
                source.sendPlainMessage(ServerManagerVelocityBundle.getString(locale, "server_manager.run.player_only"));
                return;
            }
            if (arguments.length < 1) {
                source.sendPlainMessage(ServerManagerVelocityBundle.getString(locale, "server_manager.run.usage"));
                return;
            }

            final String gameImageName = arguments[0];
            final UUIDWithName hostUUIDWithName = new UUIDWithName(player.getUniqueId(), player.getUsername());
            final HostGameCommand hostGameCommand = new HostGameCommand(hostUUIDWithName, gameImageName);

            serverManagerHttpClient.hostGame(hostGameCommand)
                    .thenAccept(serverIdentity -> source.sendMessage(Component.text(
                                    ServerManagerVelocityBundle.getString(locale, "server_manager.run.started", serverIdentity))
                            .color(NamedTextColor.GREEN)))
                    .exceptionally(err -> {
                        source.sendMessage(Component.text(
                                        ServerManagerVelocityBundle.getString(locale, "server_manager.run.error", err.getMessage()))
                                .color(NamedTextColor.RED));
                        return null;
                    });
        }
    }
}
