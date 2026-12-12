package com.dregoraauctions.features;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TargetDummyManager {

    private static class Session {
        long startTime;
        long lastHitTime;
        float totalDamage;
    }

    // EntityUUID -> (PlayerUUID -> Session)
    private static final Map<UUID, Map<UUID, Session>> dpsSessions = new HashMap<>();

    public static boolean isDummy(Entity entity) {
        if (entity == null) return false;
        NBTTagCompound nbt = entity.getEntityData();
        return nbt.hasKey("isTargetDummy") && nbt.getBoolean("isTargetDummy");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onDummyDamage(LivingDamageEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if (victim == null || victim.getEntityWorld().isRemote) return;

        if (!isDummy(victim)) return;

        // Cancel all damage so the dummy never dies
        event.setCanceled(true);
        
        // Make sure it doesn't flinch away or actually take damage, but we do want the hit sound/particles
        // which still play even if damage is cancelled at some stages, but let's just leave it cancelled.

        Entity source = event.getSource().getTrueSource();
        if (!(source instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) source;

        float damage = event.getAmount();
        if (damage <= 0) return;

        UUID dummyId = victim.getUniqueID();
        UUID playerId = player.getUniqueID();

        dpsSessions.putIfAbsent(dummyId, new HashMap<>());
        Map<UUID, Session> playerSessions = dpsSessions.get(dummyId);
        
        Session session = playerSessions.get(playerId);
        long now = System.currentTimeMillis();

        // If it's been more than 5 seconds since the last hit, reset the session
        if (session == null || (now - session.lastHitTime > 5000)) {
            session = new Session();
            session.startTime = now;
            session.totalDamage = 0;
            playerSessions.put(playerId, session);
        }

        session.lastHitTime = now;
        session.totalDamage += damage;

        // Calculate DPS
        double elapsedSeconds = (now - session.startTime) / 1000.0;
        double dps = elapsedSeconds > 0 ? (session.totalDamage / elapsedSeconds) : session.totalDamage;

        // Display to player (using action bar so it doesn't spam chat too much)
        String msg = String.format("%s\u2694 Hit: %.1f | %s\u23F1 DPS: %.1f | %s\u2211 Total: %.1f", 
                TextFormatting.RED, damage, 
                TextFormatting.YELLOW, dps, 
                TextFormatting.GOLD, session.totalDamage);
        
        player.sendStatusMessage(new TextComponentString(msg), true);
    }

    @SubscribeEvent
    public void onDummyInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getWorld().isRemote) return;
        Entity target = event.getTarget();
        
        if (isDummy(target)) {
            // Cancel standard interaction (like naming or trading)
            event.setCanceled(true);
            
            EntityPlayer player = event.getEntityPlayer();
            // If sneaking, remove the dummy
            if (player.isSneaking()) {
                target.setDead();
                dpsSessions.remove(target.getUniqueID());
                player.sendMessage(new TextComponentString(TextFormatting.GREEN + "Target Dummy removed."));
            }
        }
    }
}
