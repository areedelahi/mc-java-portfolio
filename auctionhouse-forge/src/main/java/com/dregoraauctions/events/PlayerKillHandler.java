package com.dregoraauctions.events;

import com.dregoraauctions.data.CombatData;
import com.dregoraauctions.data.CurrencyData;
import com.dregoraauctions.util.ScoreboardHelper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerKillHandler {

    // Map<KillerUUID, Map<VictimUUID, LastKillTimeMillis>>
    private static final Map<UUID, Map<UUID, Long>> killCooldowns = new ConcurrentHashMap<>();
    private static final long COOLDOWN_MS = 30L * 60L * 1000L; // 30 minutes

    @SubscribeEvent
    public void onAnyPlayerDeath(LivingDeathEvent event) {
        // Track ALL player deaths (mob, fall, fire, etc.)
        if (!(event.getEntity() instanceof EntityPlayerMP)) return;
        EntityPlayerMP victim = (EntityPlayerMP) event.getEntity();

        CombatData combatData = CombatData.get(victim.getServer().getWorld(0));
        combatData.addDeath(victim.getUniqueID());

        // If this is also a PvP kill, handle killer rewards separately below.
        if (event.getSource().getTrueSource() instanceof EntityPlayerMP) {
            EntityPlayerMP killer = (EntityPlayerMP) event.getSource().getTrueSource();
            if (killer != victim) {
                handlePvpKill(killer, victim);
            }
        }

        // Refresh the victim's sidebar
        ScoreboardHelper.updatePlayerScoreboard(victim, victim.mcServer.getTickCounter());
    }

    private void handlePvpKill(EntityPlayerMP killer, EntityPlayerMP victim) {
        UUID killerUUID = killer.getUniqueID();
        UUID victimUUID = victim.getUniqueID();

        CombatData combatData = CombatData.get(killer.getServer().getWorld(0));
        combatData.addKill(killerUUID);

        // Cooldown check for Gems
        long now = System.currentTimeMillis();
        Map<UUID, Long> victims = killCooldowns.computeIfAbsent(killerUUID, k -> new ConcurrentHashMap<>());
        long lastKillTime = victims.getOrDefault(victimUUID, 0L);

        if (now - lastKillTime > COOLDOWN_MS) {
            victims.put(victimUUID, now);
            CurrencyData cd = CurrencyData.get(killer.getServer().getWorld(0));
            cd.addGems(killerUUID, 10);
            killer.sendMessage(new TextComponentString(TextFormatting.AQUA + "You received " + TextFormatting.WHITE + "10 Gems" + TextFormatting.AQUA + " for killing " + TextFormatting.YELLOW + victim.getName() + TextFormatting.AQUA + "!"));
        } else {
            long left = COOLDOWN_MS - (now - lastKillTime);
            long minsLeft = left / 60000;
            killer.sendMessage(new TextComponentString(TextFormatting.GRAY + "You recently killed " + victim.getName() + ". No gem reward. (" + minsLeft + "m left)"));
        }

        ScoreboardHelper.updatePlayerScoreboard(killer, killer.mcServer.getTickCounter());
    }
}
