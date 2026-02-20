package me.swaimx.jamhhnmska.netty;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.logging.Logger;

public class PlayerChannelHandler extends ChannelDuplexHandler {

    private final Player player;
    private final Logger logger;

    public PlayerChannelHandler(Player player, Logger logger) {
        this.player = player;
        this.logger = logger;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        // ВХОДЯЩИЕ пакеты (клиент -> сервер)
        if (msg instanceof ClientboundBundlePacket bundle) {

            System.out.println("Bundle packet -> contains:");

            for (Packet<?> inner : bundle.subPackets()) {
                System.out.println("  - " + inner.getClass().getName());

                // пример — перехват Title внутри бандла
                // if (inner instanceof ClientboundSetTitleTextPacket t) { ... }
            }
        }
//        System.out.println("[PacketInterceptor][IN ] " + player.getName()
//                + " -> " + msg.getClass().getName());


        // Тут можно проверять тип входящих пакетов и что-то с ними делать
        // Пример (псевдо):
        // if (msg instanceof ServerboundMovePlayerPacket packet) { ... }

        super.channelRead(ctx, msg);
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        // ИСХОДЯЩИЕ пакеты (сервер -> клиент)
//        System.out.println("[PacketInterceptor][OUT] " + player.getName()
//                + " <- " + msg.getClass().getName());

//        if (msg instanceof ClientboundBundlePacket bundle) {
//
//            System.out.println("Bundle packet -> contains:");
//
//            for (Packet<?> inner : bundle.subPackets()) {
//                System.out.println("  - " + inner.getClass().getName());
//
//                // пример — перехват Title внутри бандла
//                // if (inner instanceof ClientboundSetTitleTextPacket t) { ... }
//            }
//        }

        if (msg instanceof ClientboundLevelChunkWithLightPacket){
            ClientboundLevelChunkWithLightPacket clChPacket = (ClientboundLevelChunkWithLightPacket) msg;
            List<Packet<?>> unknPacket = clChPacket.getChunkData().getExtraPackets();
            ClientboundLevelChunkPacketData clevel = clChPacket.getChunkData();
            //logger.info("Clevel: " + clChPacket.);
            //ClientboundChunksBiomesPacket
            logger.info("Chunk packet");
            for (Packet<?> packet: unknPacket){
                logger.info("ChunkData: " + packet.getClass());
            }
        }

        // ----- ПРОСТОЙ ПРИМЕР МОДИФИКАЦИИ ПАКЕТА -----
        // Меняем текст всех исходящих Title-пакетов
        if (msg instanceof ClientboundSetTitleTextPacket) {
            logger.info("Modifying title packet for " + player.getName());

            // Создаем новый текст
            Component newTitle = Component.literal("§cЗаголовок перехвачен и изменён!");

            // Создаем новый пакет (можно и менять поля старого, если не final)
            msg = new ClientboundSetTitleTextPacket(newTitle);
        }

        // Пример "съесть" пакет (ничего не отправить):
        /*
        if (msg instanceof ClientboundKeepAlivePacket) {
            // Просто не вызываем super.write, пакет не уйдет
            return;
        }
        */

        super.write(ctx, msg, promise);
    }
}
