package com.echoesofthevoid.echoes.mixin;

import com.echoesofthevoid.echoes.corruption.AlphaExitHandler;
import com.echoesofthevoid.echoes.corruption.AlphaProgressTracker;
import com.echoesofthevoid.echoes.debug.DebugLogging;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ChatInterceptMixin {

    @Shadow public ServerPlayer player;

    @Inject(method = "handleChat", at = @At("HEAD"))
    private void echoes_interceptChat(net.minecraft.network.protocol.game.ServerboundChatPacket packet,
                                       CallbackInfo ci) {
        if (player == null) return;
        String dim = player.level().dimension().identifier().toString();
        if (!dim.equals("echoes_of_the_void:alpha_era")) return;

        String message = packet.message().trim().toLowerCase();
        DebugLogging.debug("Chat input from {} in Alpha Era: '{}' (pleaMatch={}).",
            player.getGameProfile().name(), message, message.equals("please get me out of here"));
        if (!message.equals("please get me out of here")) return;

        MinecraftServer server = player.level().getServer();
        if (server == null) return;

        AlphaProgressTracker tracker = AlphaProgressTracker.getOrCreate(
            server.overworld().getDataStorage()
        );
        if (!tracker.isTrapped(player.getUUID())) {

            long currentDay = player.level().getOverworldClockTime() / 24000L;
            tracker.trapPlayer(player, 0, 0, 0, player.getYRot(), player.getXRot(), currentDay);
        }

        long currentDay = player.level().getOverworldClockTime() / 24000L;

        int before = tracker.getOrCreate(player.getUUID()).daysWithPlea.size();
        tracker.recordPlea(player.getUUID(), currentDay);
        int after = tracker.getOrCreate(player.getUUID()).daysWithPlea.size();
        DebugLogging.info("Plea input registered for {} on day {} (unique days: {} -> {}).",
            player.getGameProfile().name(), currentDay, before, after);

        if (tracker.getOrCreate(player.getUUID()).hasMetEscapeCondition()) {
            AlphaExitHandler.releasePlayer(player, tracker);
        }
    }
}
