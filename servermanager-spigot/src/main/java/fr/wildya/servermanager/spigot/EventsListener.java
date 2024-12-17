package fr.wildya.servermanager.spigot;

import fr.wildya.servermanager.common.game.server.GameServerProperties;
import fr.wildya.servermanager.common.game.server.TeamWithPlayer;
import fr.wildya.utils.common.EnumBundledColor;
import fr.wildya.utils.common.player.UUIDWithName;
import jakarta.annotation.Nonnull;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Collection;
import java.util.Objects;

public class EventsListener implements Listener {

    @Nonnull
    private final ServerManagerPlugin javaPlugin;

    public EventsListener(@Nonnull final ServerManagerPlugin javaPlugin) {
        this.javaPlugin = Objects.requireNonNull(javaPlugin);
    }

    @EventHandler
    public void onPlayerJoin(@Nonnull final PlayerJoinEvent playerJoinEvent) {
        final Collection<? extends Player> onlinePlayers = javaPlugin.getServer().getOnlinePlayers();
        updatePlayerList(onlinePlayers);
    }

    @EventHandler
    public void onPlayerQuit(@Nonnull final PlayerQuitEvent playerQuitEvent) {
        final Collection<? extends Player> onlinePlayers = javaPlugin.getServer().getOnlinePlayers();
        updatePlayerList(onlinePlayers.stream().filter(player -> player != playerQuitEvent.getPlayer()).toList());
    }

    private void updatePlayerList(@Nonnull final Collection<? extends Player> players) {
        javaPlugin.sendServerUpdate(GameServerProperties.CURRENT_PLAYER_PROPERTY, players.size());
        final TeamWithPlayer teamWithPlayer = new TeamWithPlayer(EnumBundledColor.GRAY,
                players.stream().map(player -> new UUIDWithName(player.getUniqueId(), player.getName())).toList(),
                "");
        javaPlugin.sendServerUpdate(GameServerProperties.TEAM_LIST_PROPERTY, new TeamWithPlayer[]{teamWithPlayer});
    }
}
