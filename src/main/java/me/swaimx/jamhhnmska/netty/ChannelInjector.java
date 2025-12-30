package me.swaimx.jamhhnmska.netty;

import io.netty.channel.Channel;
import io.netty.channel.ChannelPipeline;
import me.swaimx.jamhhnmska.JamHHNmska;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class ChannelInjector {

    public static final String HANDLER_NAME = "packet_interceptor_example";

    /**
     * Получаем Netty Channel игрока через NMS.
     */
    private static Channel getChannel(Player bukkitPlayer) {
        CraftPlayer craftPlayer = (CraftPlayer) bukkitPlayer;
        ServerPlayer nmsPlayer = craftPlayer.getHandle();
        ServerGamePacketListenerImpl connection =
                (ServerGamePacketListenerImpl) nmsPlayer.connection;

        return connection.connection.channel; // у соединения есть объект с каналом
    }

    /**
     * Инжектим наш хендлер в pipeline игрока.
     */
    public static void inject(Player player, JamHHNmska plugin) {
        try {
            Channel channel = getChannel(player);
            ChannelPipeline pipeline = channel.pipeline();

            if (pipeline.get(HANDLER_NAME) != null) {
                // Уже инжектнут
                return;
            }

            PlayerChannelHandler handler = new PlayerChannelHandler(player, plugin.getLogger());

            // Добавляем перед стандартным packet_handler
            pipeline.addBefore("packet_handler", HANDLER_NAME, handler);

            plugin.getLogger().info("Injected channel for " + player.getName());
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to inject " + player.getName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Убираем наш хендлер из pipeline игрока.
     */
    public static void uninject(Player player, JamHHNmska plugin) {
        try {
            Channel channel = getChannel(player);
            ChannelPipeline pipeline = channel.pipeline();

            if (pipeline.get(HANDLER_NAME) != null) {
                pipeline.remove(HANDLER_NAME);
                plugin.getLogger().info("Uninjected channel for " + player.getName());
            }
        } catch (Exception ignored) {
            // Канал мог уже закрыться — не страшно
        }
    }
}
