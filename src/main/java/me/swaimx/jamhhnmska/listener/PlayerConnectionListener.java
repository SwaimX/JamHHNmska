package me.swaimx.jamhhnmska.listener;

import me.swaimx.jamhhnmska.JamHHNmska;
import me.swaimx.jamhhnmska.netty.ChannelInjector;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerConnectionListener implements Listener {

    private final JamHHNmska plugin;

    public PlayerConnectionListener(JamHHNmska plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTask(plugin, () -> ChannelInjector.inject(player, plugin));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        ChannelInjector.uninject(event.getPlayer(), plugin);
    }
}
