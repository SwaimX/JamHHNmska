package me.swaimx.jamhhnmska;

import me.swaimx.jamhhnmska.commands.CrashPlayerCommand;
import me.swaimx.jamhhnmska.listener.OnTickListener;
import me.swaimx.jamhhnmska.listener.PlayerConnectionListener;
import me.swaimx.jamhhnmska.netty.ChannelInjector;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class JamHHNmska extends JavaPlugin {

    @Override
    public void onEnable() {
        // Регистрируем слушатель подключений
        //Bukkit.getPluginManager().registerEvents(new PlayerConnectionListener(this), this);
        Bukkit.getPluginManager().registerEvents(new OnTickListener(), this);

        getCommand("crshcl").setExecutor(new CrashPlayerCommand());

        // На случай /reload — инжектим уже онлайн-игроков
//        for (Player player : Bukkit.getOnlinePlayers()) {
//            ChannelInjector.inject(player, this);
//        }

        getLogger().info("PacketInterceptor enabled");
    }

    @Override
    public void onDisable() {
        // Чисто убираем хендлеры
        for (Player player : Bukkit.getOnlinePlayers()) {
            ChannelInjector.uninject(player, this);
        }

        getLogger().info("PacketInterceptor disabled");
    }
}
