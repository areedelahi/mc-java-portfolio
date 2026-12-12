package com.areedelahi.modwhitelist;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.handshake.NetworkDispatcher;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerJoinHandler {

    // Store players that need to be kicked and the mod ID that caused it, along with a tick delay.
    private static final Map<EntityPlayerMP, KickData> pendingKicks = new ConcurrentHashMap<>();

    private static class KickData {
        int ticksRemaining = 10; // 0.5 second delay to ensure packet is sent
        String modId;

        KickData(String modId) {
            this.modId = modId;
        }
    }

    @SubscribeEvent
    public void onPlayerJoin(PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) event.player;
            NetworkDispatcher dispatcher = NetworkDispatcher.get(player.connection.netManager);

            if (dispatcher != null) {
                Map<String, String> clientMods = dispatcher.getModList();
                
                if (clientMods != null) {
                    Set<String> serverMods = new HashSet<>();
                    for (ModContainer mod : Loader.instance().getActiveModList()) {
                        serverMods.add(mod.getModId().toLowerCase());
                    }

                    java.util.List<String> unauthorizedMods = new java.util.ArrayList<>();
                    for (String modId : clientMods.keySet()) {
                        String lowerModId = modId.toLowerCase();
                        
                        if (!serverMods.contains(lowerModId) && !WhitelistConfig.isWhitelisted(lowerModId)) {
                            unauthorizedMods.add(modId);
                        }
                    }

                    if (!unauthorizedMods.isEmpty()) {
                        String modsList = String.join(", ", unauthorizedMods);
                        ModWhitelist.getLogger().info("Queueing kick for player {} due to unauthorized mods: {}", player.getName(), modsList);
                        pendingKicks.put(player, new KickData(modsList));
                    }
                }
            } else {
                ModWhitelist.getLogger().info("Player {} connected without Forge/FML.", player.getName());
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !pendingKicks.isEmpty()) {
            Iterator<Map.Entry<EntityPlayerMP, KickData>> iterator = pendingKicks.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<EntityPlayerMP, KickData> entry = iterator.next();
                EntityPlayerMP player = entry.getKey();
                KickData data = entry.getValue();

                if (player.hasDisconnected()) {
                    iterator.remove();
                    continue;
                }

                data.ticksRemaining--;
                if (data.ticksRemaining <= 0) {
                    player.connection.disconnect(new TextComponentString(
                            "§cYou have been disconnected.\n\n§7Reason: §fUnauthorized Client Mod Detected\n§7Mod ID: §e" + data.modId + "\n\n§7Please remove this mod or ask staff to whitelist it."
                    ));
                    iterator.remove();
                }
            }
        }
    }
}
