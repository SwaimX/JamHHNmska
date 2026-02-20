package me.swaimx.jamhhnmska.commands;

import me.swaimx.jamhhnmska.Utils.PlayerStore;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CrashPlayerCommand implements CommandExecutor {


    @Override
    public boolean onCommand(@NotNull CommandSender sender,
                             @NotNull Command command,
                             @NotNull String label,
                             @NotNull String[] args) {

        if (!sender.hasPermission("lol.crsh")){
            return false;
        }

        if (args.length < 1) {
            sender.sendMessage("Использование: /" + label + " <player>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]); // строго по нику (как в табе)
        // либо Bukkit.getPlayer(args[0]) — ищет более “гибко”, но может матчить частично

        if (target == null) {
            sender.sendMessage("Игрок не найден или оффлайн: " + args[0]);
            return true;
        }

        if (PlayerStore.contains(target.getUniqueId())){
            PlayerStore.remove(target.getUniqueId());
            sender.sendMessage("Выключен крашер");
        } else {
            PlayerStore.add(target.getUniqueId());
            sender.sendMessage("Включен крашер");
        }

        CraftPlayer craftTarget = (CraftPlayer) target; // вот нужный CraftPlayer
        ServerPlayer handle = craftTarget.getHandle();
        var connection = handle.connection;

        double x = target.getX();
        double y = target.getY() + 1.0;
        double z = target.getZ();


        var packet = new ClientboundLevelParticlesPacket(
                ParticleTypes.FLAME, // ParticleOptions
                true,                // overrideLimiter (обходит клиентский лимитер частиц)
                false,               // alwaysShow (аналог "longDistance" — показывать дальше)
                x, y, z,
                0.3f, 0.5f, 0.3f,    // разброс
                0.01f,              // maxSpeed
                20                  // count
        );

        handle.connection.send(packet);

        sender.sendMessage("Нашёл игрока: " + target.getName());
        return true;
    }
}
