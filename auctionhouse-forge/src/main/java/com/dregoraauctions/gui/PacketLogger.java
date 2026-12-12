package com.dregoraauctions.gui;

import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.client.CPacketClickWindow;
import net.minecraft.network.play.client.CPacketCloseWindow;
import net.minecraft.network.play.server.SPacketConfirmTransaction;
import net.minecraft.network.play.server.SPacketSetSlot;
import net.minecraft.network.play.server.SPacketWindowItems;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

public class PacketLogger {

    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;

        Channel channel = player.connection.netManager.channel();
        if (channel.pipeline().get("dregora_packet_logger") != null) {
            channel.pipeline().remove("dregora_packet_logger");
        }

        channel.pipeline().addBefore("packet_handler", "dregora_packet_logger", new ChannelDuplexHandler() {
            @Override
            public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
                if (msg instanceof CPacketClickWindow) {
                    CPacketClickWindow packet = (CPacketClickWindow) msg;
                    System.out.println("[DEBUG-PACKET] [IN] CPacketClickWindow: windowId=" + packet.getWindowId()
                            + ", slot=" + packet.getSlotId()
                            + ", button=" + packet.getUsedButton()
                            + ", action=" + packet.getActionNumber()
                            + ", item=" + packet.getClickedItem()
                            + " | Server openContainer=" + player.openContainer.getClass().getSimpleName()
                            + " (id=" + player.openContainer.windowId + ")");
                } else if (msg instanceof CPacketCloseWindow) {
                    CPacketCloseWindow packet = (CPacketCloseWindow) msg;
                    int wId = -1;
                    try {
                        java.lang.reflect.Field f = packet.getClass().getDeclaredField("windowId");
                        f.setAccessible(true);
                        wId = f.getInt(packet);
                    } catch (Exception e) {
                        try {
                            java.lang.reflect.Field f = packet.getClass().getDeclaredField("field_149556_a");
                            f.setAccessible(true);
                            wId = f.getInt(packet);
                        } catch (Exception e2) {}
                    }
                    System.out.println("[DEBUG-PACKET] [IN] CPacketCloseWindow: windowId=" + wId
                            + " | Server openContainer=" + player.openContainer.getClass().getSimpleName()
                            + " (id=" + player.openContainer.windowId + ")");
                }
                super.channelRead(ctx, msg);
            }

            @Override
            public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
                if (msg instanceof SPacketConfirmTransaction) {
                    SPacketConfirmTransaction packet = (SPacketConfirmTransaction) msg;
                    int action = -1;
                    boolean accepted = false;
                    try {
                        java.lang.reflect.Field fAction = packet.getClass().getDeclaredField("actionNumber");
                        fAction.setAccessible(true);
                        action = fAction.getInt(packet);
                        java.lang.reflect.Field fAccepted = packet.getClass().getDeclaredField("accepted");
                        fAccepted.setAccessible(true);
                        accepted = fAccepted.getBoolean(packet);
                    } catch (Exception e) {
                        try {
                            java.lang.reflect.Field fAction = packet.getClass().getDeclaredField("field_148893_b");
                            fAction.setAccessible(true);
                            action = fAction.getInt(packet);
                            java.lang.reflect.Field fAccepted = packet.getClass().getDeclaredField("field_148894_c");
                            fAccepted.setAccessible(true);
                            accepted = fAccepted.getBoolean(packet);
                        } catch (Exception e2) {}
                    }
                    System.out.println("[DEBUG-PACKET] [OUT] SPacketConfirmTransaction: windowId=" + packet.getWindowId()
                            + ", action=" + action
                            + ", accepted=" + accepted);
                } else if (msg instanceof SPacketSetSlot) {
                    SPacketSetSlot packet = (SPacketSetSlot) msg;
                    System.out.println("[DEBUG-PACKET] [OUT] SPacketSetSlot: windowId=" + packet.getWindowId()
                            + ", slot=" + packet.getSlot()
                            + ", item=" + packet.getStack());
                } else if (msg instanceof SPacketWindowItems) {
                    SPacketWindowItems packet = (SPacketWindowItems) msg;
                    System.out.println("[DEBUG-PACKET] [OUT] SPacketWindowItems: windowId=" + packet.getWindowId()
                            + ", itemCount=" + packet.getItemStacks().size());
                }
                super.write(ctx, msg, promise);
            }
        });
    }
}
