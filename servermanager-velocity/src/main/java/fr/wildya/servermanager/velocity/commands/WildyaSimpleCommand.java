package fr.wildya.servermanager.velocity.commands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.ProxyServer;

import jakarta.annotation.Nonnull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface WildyaSimpleCommand {

    @Nonnull
    String getReferenceName();

    void execute(@Nonnull CommandSource source, @Nonnull String[] arguments);

    @Nonnull
    default List<String> suggest(@Nonnull CommandSource source, @Nonnull String[] arguments) {
        return List.of();
    }

    @Nonnull
    default CompletableFuture<List<String>> suggestAsync(@Nonnull CommandSource source, @Nonnull String[] arguments) {
        return CompletableFuture.completedFuture(suggest(source, arguments));
    }

    static void registerCommand(@Nonnull final ProxyServer proxyServer, @Nonnull final WildyaSimpleCommand command) {
        proxyServer.getCommandManager().register(
                proxyServer.getCommandManager().metaBuilder(command.getReferenceName()).build(),
                new WildyaVelocityCommand(command));
    }
}
