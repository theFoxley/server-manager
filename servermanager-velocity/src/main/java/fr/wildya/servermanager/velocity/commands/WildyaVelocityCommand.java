package fr.wildya.servermanager.velocity.commands;

import com.velocitypowered.api.command.SimpleCommand;

import jakarta.annotation.Nonnull;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class WildyaVelocityCommand implements SimpleCommand {

    @Nonnull
    private final WildyaSimpleCommand command;

    public WildyaVelocityCommand(@Nonnull final WildyaSimpleCommand command) {
        this.command = Objects.requireNonNull(command);
    }

    @Override
    public void execute(final Invocation invocation) {
        this.command.execute(invocation.source(), invocation.arguments());
    }

    @Override
    public List<String> suggest(final Invocation invocation) {
        return this.command.suggest(invocation.source(), invocation.arguments());
    }

    @Override
    public CompletableFuture<List<String>> suggestAsync(final Invocation invocation) {
        return this.command.suggestAsync(invocation.source(), invocation.arguments());
    }
}
