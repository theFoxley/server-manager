package fr.wildya.servermanager.velocity.commands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import fr.wildya.servermanager.velocity.localization.ServerManagerVelocityBundle;
import jakarta.annotation.Nonnull;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Locale;
import java.util.Objects;

public class HubCommand implements WildyaSimpleCommand {

    @Nonnull
    private final ProxyServer proxyServer;

    public HubCommand(@Nonnull final ProxyServer proxyServer) {
        this.proxyServer = Objects.requireNonNull(proxyServer);
    }

    @Nonnull
    @Override
    public String getReferenceName() {
        return "hub";
    }

    @Override
    public void execute(@Nonnull final CommandSource source, @Nonnull final String[] arguments) {
        if (!(source instanceof Player player)) {
            return;
        }

        final Locale locale = player.getPlayerSettings().getLocale();

        proxyServer.getAllServers()
                .stream()
                .filter(s -> s.getServerInfo().getName().toLowerCase().startsWith("lobby"))
                .findAny()
                .ifPresentOrElse(
                        lobby -> {
                            player.createConnectionRequest(lobby).fireAndForget();
                            player.sendMessage(Component.text(
                                            ServerManagerVelocityBundle.getString(locale, "hub.connecting"))
                                    .color(NamedTextColor.GOLD));
                        },
                        () -> player.sendMessage(Component.text(
                                        ServerManagerVelocityBundle.getString(locale, "hub.no_lobby"))
                                .color(NamedTextColor.RED))
                );
    }
}
