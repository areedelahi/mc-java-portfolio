/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.network.Packet
 *  net.minecraft.network.play.server.SPacketCombatEvent
 *  net.minecraft.network.play.server.SPacketCombatEvent$Event
 *  net.minecraft.network.play.server.SPacketUpdateHealth
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 */
package com.areedelahi.rictrictionsmp.deathprotection;

import com.areedelahi.rictrictionsmp.config.ConfigManager;
import com.areedelahi.rictrictionsmp.config.sections.DeathProtectionConfig;
import com.areedelahi.rictrictionsmp.util.ItemUtil;
import com.areedelahi.rictrictionsmp.util.TextUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.SPacketCombatEvent;
import net.minecraft.network.play.server.SPacketUpdateHealth;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class DeathProtectionModule {
    public static final DeathProtectionModule INSTANCE = new DeathProtectionModule();

    private DeathProtectionModule() {
    }

    @SubscribeEvent(priority=EventPriority.HIGH)
    public void onPlayerDeath(LivingDeathEvent event) {
        boolean hasLocket;
        DeathProtectionConfig config = ConfigManager.getDeathProtection();
        if (!config.isEnabled() || !(event.getEntityLiving() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer)event.getEntityLiving();
        boolean hasScroll = ItemUtil.countItem(player, config.getScrollItemId()) > 0;
        boolean bl = hasLocket = ItemUtil.countItem(player, config.getLocketItemId()) > 0;
        if (!hasScroll && !hasLocket) {
            return;
        }
        event.setCanceled(true);
        if (hasScroll) {
            ItemUtil.removeAllItems(player, config.getScrollItemId());
        } else {
            ItemUtil.removeAllItems(player, config.getLocketItemId());
            ItemUtil.destroyCurseItems(player, config.getCurseOfPossessionItemIds());
        }
        if (player.world.isRemote) {
            return;
        }
        this.restorePlayerAfterProtection(player, hasScroll);
    }

    private void restorePlayerAfterProtection(EntityPlayer player, boolean usedScroll) {
        player.isDead = false;
        player.deathTime = 0;
        player.hurtTime = 0;
        player.hurtResistantTime = 0;
        player.fallDistance = 0.0f;
        player.extinguish();
        player.setHealth(player.getMaxHealth());
        player.getFoodStats().setFoodLevel(20);
        player.getFoodStats().setFoodSaturationLevel(5.0f);
        if (player instanceof EntityPlayerMP) {
            EntityPlayerMP mp = (EntityPlayerMP)player;
            mp.getCombatTracker().reset();
            mp.connection.sendPacket((Packet)new SPacketCombatEvent(mp.getCombatTracker(), SPacketCombatEvent.Event.END_COMBAT));
            mp.connection.sendPacket((Packet)new SPacketUpdateHealth(mp.getHealth(), mp.getFoodStats().getFoodLevel(), mp.getFoodStats().getSaturationLevel()));
            mp.sendMessage(TextUtil.fromLegacy(usedScroll ? "&dYour Ancient Scroll preserved your inventory." : "&6Your Locket preserved your inventory."));
        }
    }
}

