/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.network.Packet
 *  net.minecraft.network.play.server.SPacketPlayerListHeaderFooter
 *  net.minecraft.network.play.server.SPacketPlayerListItem
 *  net.minecraft.network.play.server.SPacketPlayerListItem$Action
 *  net.minecraft.network.play.server.SPacketPlayerListItem$AddPlayerData
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.util.text.ITextComponent
 *  net.minecraft.world.GameType
 *  net.minecraftforge.fml.common.ObfuscationReflectionHelper
 */
package com.areedelahi.rictrictionsmp.util;

import com.areedelahi.rictrictionsmp.RICtionSMPMod;
import com.areedelahi.rictrictionsmp.util.TextUtil;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Constructor;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.SPacketPlayerListHeaderFooter;
import net.minecraft.network.play.server.SPacketPlayerListItem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.GameType;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

public final class PacketUtil {
    private PacketUtil() {
    }

    public static SPacketPlayerListHeaderFooter createTabListPacket(ITextComponent header, ITextComponent footer) {
        SPacketPlayerListHeaderFooter packet = new SPacketPlayerListHeaderFooter();
        try {
            ObfuscationReflectionHelper.<SPacketPlayerListHeaderFooter, net.minecraft.util.text.ITextComponent>setPrivateValue(SPacketPlayerListHeaderFooter.class, packet, header, "header");
            ObfuscationReflectionHelper.<SPacketPlayerListHeaderFooter, net.minecraft.util.text.ITextComponent>setPrivateValue(SPacketPlayerListHeaderFooter.class, packet, footer, "footer");
        }
        catch (Exception e) {
            RICtionSMPMod.getLogger().warn("Failed to set tab list header/footer packet fields.", (Throwable)e);
        }
        return packet;
    }

    public static void setTabListDisplayName(EntityPlayerMP player, ITextComponent displayName) {
        if (player == null) {
            return;
        }
        try {
            ObfuscationReflectionHelper.<EntityPlayerMP, net.minecraft.util.text.ITextComponent>setPrivateValue(EntityPlayerMP.class, player, displayName, "tabListDisplayName");
        }
        catch (Exception e) {
            RICtionSMPMod.getLogger().debug("Unable to set tab list display name field for {}", (Object)player.getName());
        }
    }

    public static void broadcastPlayerListUpdate(MinecraftServer server, EntityPlayerMP target, SPacketPlayerListItem.Action action) {
        if (server == null || target == null) {
            return;
        }
        SPacketPlayerListItem packet = new SPacketPlayerListItem(action, new EntityPlayerMP[]{target});
        server.getPlayerList().sendPacketToAllPlayers((Packet)packet);
    }

    public static void broadcastDisplayNameUpdate(MinecraftServer server, EntityPlayerMP target, ITextComponent displayName) {
        if (server == null || target == null || displayName == null) {
            return;
        }
        PacketUtil.setTabListDisplayName(target, displayName);
        try {
            SPacketPlayerListItem packet = new SPacketPlayerListItem();
            ObfuscationReflectionHelper.<SPacketPlayerListItem, SPacketPlayerListItem.Action>setPrivateValue(SPacketPlayerListItem.class, packet, SPacketPlayerListItem.Action.UPDATE_DISPLAY_NAME, "action");
            List entries = packet.getEntries();
            entries.add(PacketUtil.createPlayerListEntry(packet, target.getGameProfile(), target.ping, target.interactionManager.getGameType(), displayName));
            server.getPlayerList().sendPacketToAllPlayers((Packet)packet);
        }
        catch (Exception e) {
            RICtionSMPMod.getLogger().warn("Failed to build custom tab list display packet for {}", (Object)target.getName(), (Object)e);
            PacketUtil.broadcastPlayerListUpdate(server, target, SPacketPlayerListItem.Action.UPDATE_DISPLAY_NAME);
        }
    }

    private static SPacketPlayerListItem.AddPlayerData createPlayerListEntry(SPacketPlayerListItem packet, GameProfile profile, int ping, GameType gameType, ITextComponent displayName) throws ReflectiveOperationException {
        Constructor constructor = SPacketPlayerListItem.AddPlayerData.class.getConstructor(SPacketPlayerListItem.class, GameProfile.class, Integer.TYPE, GameType.class, ITextComponent.class);
        return (SPacketPlayerListItem.AddPlayerData)constructor.newInstance(packet, profile, ping, gameType, displayName);
    }

    public static void broadcastTabListHeader(MinecraftServer server, ITextComponent header) {
        if (server == null) {
            return;
        }
        SPacketPlayerListHeaderFooter packet = PacketUtil.createTabListPacket(header, TextUtil.fromLegacy(""));
        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            player.connection.sendPacket((Packet)packet);
        }
    }
}

