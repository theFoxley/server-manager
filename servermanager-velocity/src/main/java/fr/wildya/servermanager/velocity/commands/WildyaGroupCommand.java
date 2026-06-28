package fr.wildya.servermanager.velocity.commands;

import com.velocitypowered.api.command.CommandSource;

import jakarta.annotation.Nonnull;

import java.util.*;
import java.util.stream.Collectors;

public interface WildyaGroupCommand extends WildyaSimpleCommand {

    @Nonnull
    Collection<WildyaSimpleCommand> getSubCommands();

    @Override
    default void execute(@Nonnull final CommandSource source, @Nonnull final String[] arguments) {
        if (arguments.length == 0) {
            source.sendPlainMessage("/" + getReferenceName() + " <" + getSubCommands().stream()
                    .map(WildyaSimpleCommand::getReferenceName).collect(Collectors.joining("|")) + ">");
            return;
        }
        final String sub = arguments[0].toLowerCase();
        final Optional<WildyaSimpleCommand> found = getSubCommands().stream()
                .filter(c -> c.getReferenceName().equalsIgnoreCase(sub))
                .findAny();
        if (found.isPresent()) {
            found.get().execute(source, Arrays.copyOfRange(arguments, 1, arguments.length));
            return;
        }
        source.sendPlainMessage("/" + getReferenceName() + " <" + getSubCommands().stream()
                .map(WildyaSimpleCommand::getReferenceName).collect(Collectors.joining("|")) + ">");
    }

    @Nonnull
    @Override
    default List<String> suggest(@Nonnull final CommandSource source, @Nonnull final String[] arguments) {
        if (arguments.length == 0) {
            return getSubCommands().stream().map(WildyaSimpleCommand::getReferenceName).toList();
        }
        final String sub = arguments[0].toLowerCase();
        if (arguments.length == 1) {
            return getSubCommands().stream()
                    .map(WildyaSimpleCommand::getReferenceName)
                    .filter(name -> name.toLowerCase().startsWith(sub))
                    .toList();
        }
        return getSubCommands().stream()
                .filter(c -> c.getReferenceName().equalsIgnoreCase(sub))
                .findAny()
                .map(c -> c.suggest(source, Arrays.copyOfRange(arguments, 1, arguments.length)))
                .orElse(Collections.emptyList());
    }
}
