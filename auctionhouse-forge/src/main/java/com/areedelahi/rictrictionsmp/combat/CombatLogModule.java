/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.item.EntityTNTPrimed
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.entity.projectile.EntityFireball
 *  net.minecraft.entity.projectile.EntityFishHook
 *  net.minecraft.entity.projectile.EntityThrowable
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.text.ITextComponent
 *  net.minecraft.world.GameType
 *  net.minecraftforge.event.CommandEvent
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.fml.common.FMLCommonHandler
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.common.gameevent.PlayerEvent$PlayerChangedDimensionEvent
 *  net.minecraftforge.fml.common.gameevent.PlayerEvent$PlayerLoggedOutEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$Phase
 *  net.minecraftforge.fml.common.gameevent.TickEvent$ServerTickEvent
 */
package com.areedelahi.rictrictionsmp.combat;

import com.areedelahi.rictrictionsmp.config.ConfigManager;
import com.areedelahi.rictrictionsmp.config.sections.CombatConfig;
import com.areedelahi.rictrictionsmp.util.EntityOwnerUtil;
import com.areedelahi.rictrictionsmp.util.TextUtil;
import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.GameType;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class CombatLogModule {
    public static final CombatLogModule INSTANCE = new CombatLogModule();
    private final Map<UUID, CombatState> combatPlayers = new ConcurrentHashMap<UUID, CombatState>();

    private CombatLogModule() {
    }

    public static boolean isInCombat(UUID playerId) {
        if (playerId == null) {
            return false;
        }
        CombatState state = CombatLogModule.INSTANCE.combatPlayers.get(playerId);
        return state != null && state.remainingTicks > 0;
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        CombatConfig config = ConfigManager.getCombat();
        if (!config.isEnabled() || event.getEntityLiving().world.isRemote) {
            return;
        }
        if (!(event.getEntityLiving() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer victim = (EntityPlayer)event.getEntityLiving();
        EntityPlayer attacker = this.resolveAttackingPlayer(event.getSource());
        if (attacker == null || attacker == victim || this.shouldIgnorePlayer(attacker) || this.shouldIgnorePlayer(victim)) {
            return;
        }
        if (!this.isPlayerCombatDamage(event.getSource(), attacker)) {
            return;
        }
        this.tagCombat(victim, config);
        this.tagCombat(attacker, config);
    }

    @SubscribeEvent
    public void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            this.combatPlayers.remove(event.getEntityLiving().getUniqueID());
        }
    }

    @SubscribeEvent
    public void onCommand(CommandEvent event) {
        CombatConfig config = ConfigManager.getCombat();
        if (!config.isEnabled() || !(event.getSender() instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP)event.getSender();
        if (!CombatLogModule.isInCombat(player.getUniqueID()) || config.getBlockedCommandsDuringCombat().isEmpty()) {
            return;
        }
        String commandName = this.extractCommandName(event);
        if (commandName.isEmpty()) {
            return;
        }
        for (String blocked : config.getBlockedCommandsDuringCombat()) {
            if (!blocked.equals(commandName)) continue;
            event.setCanceled(true);
            player.sendMessage(TextUtil.fromLegacy(config.getBlockedCommandMessage()));
            return;
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        CombatConfig config = ConfigManager.getCombat();
        if (!config.isEnabled()) {
            return;
        }
        Iterator<Map.Entry<UUID, CombatState>> iterator = this.combatPlayers.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, CombatState> entry = iterator.next();
            CombatState state = entry.getValue();
            state.remainingTicks--;
            EntityPlayerMP player = this.resolveOnlinePlayer(entry.getKey(), state);
            if (player == null || player.isDead || this.shouldIgnorePlayer((EntityPlayer)player)) {
                iterator.remove();
                continue;
            }
            if (state.remainingTicks <= 0) {
                iterator.remove();
                continue;
            }
            int seconds = (state.remainingTicks + 19) / 20;
            if (seconds == state.lastDisplayedSecond) continue;
            state.lastDisplayedSecond = seconds;
            String actionBar = String.format(config.getActionBarFormat(), seconds);
            ITextComponent message = TextUtil.fromLegacy(actionBar);
            player.sendStatusMessage(message, true);
        }
    }

    @SubscribeEvent
    public void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP)event.player;
        CombatState state = this.combatPlayers.get(player.getUniqueID());
        if (state != null) {
            state.playerRef = new WeakReference<EntityPlayerMP>(player);
        }
    }

    @SubscribeEvent
    public void onPlayerDisconnect(PlayerEvent.PlayerLoggedOutEvent event) {
        CombatConfig config = ConfigManager.getCombat();
        if (!config.isEnabled() || !(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP)event.player;
        CombatState state = this.combatPlayers.get(player.getUniqueID());
        if (state == null || state.remainingTicks <= 0) {
            return;
        }
        this.combatPlayers.remove(player.getUniqueID());
        this.broadcastCombatLogout(player, config);
        if (!player.isDead) {
            player.attackEntityFrom(DamageSource.GENERIC, Float.MAX_VALUE);
        }
    }

    private void broadcastCombatLogout(EntityPlayerMP player, CombatConfig config) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        String message = config.getLogoutBroadcastMessage().replace("%player%", player.getName());
        ITextComponent component = TextUtil.fromLegacy(message);
        for (EntityPlayerMP online : server.getPlayerList().getPlayers()) {
            online.sendMessage(component);
        }
    }

    private void tagCombat(EntityPlayer player, CombatConfig config) {
        if (player.world.isRemote || !(player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP mp = (EntityPlayerMP)player;
        int durationTicks = config.getCombatDurationSeconds() * 20;
        CombatState existing = this.combatPlayers.get(mp.getUniqueID());
        if (existing == null) {
            String enterMessage = String.format(config.getEnterCombatMessage(), config.getCombatDurationSeconds());
            mp.sendMessage(TextUtil.fromLegacy(enterMessage));
            this.combatPlayers.put(mp.getUniqueID(), new CombatState(mp, durationTicks));
        } else {
            existing.remainingTicks = durationTicks;
            existing.lastDisplayedSecond = -1;
            existing.playerRef = new WeakReference<EntityPlayerMP>(mp);
        }
    }

    private String extractCommandName(CommandEvent event) {
        if (event.getCommand() == null) {
            return "";
        }
        String commandName = event.getCommand().getName();
        if (commandName == null || commandName.isEmpty()) {
            return "";
        }
        int colon = commandName.indexOf(58);
        if (colon >= 0) {
            commandName = commandName.substring(colon + 1);
        }
        return commandName.toLowerCase(Locale.ROOT);
    }

    private boolean shouldIgnorePlayer(EntityPlayer player) {
        if (player == null) {
            return true;
        }
        if (player.capabilities.isCreativeMode) {
            return true;
        }
        if (player instanceof EntityPlayerMP) {
            GameType gameType = ((EntityPlayerMP)player).interactionManager.getGameType();
            return gameType == GameType.CREATIVE || gameType == GameType.SPECTATOR;
        }
        return false;
    }

    private EntityPlayer resolveAttackingPlayer(DamageSource source) {
        EntityPlayer angler;
        EntityLivingBase thrower;
        EntityLivingBase placer;
        Entity shooter;
        Entity trueSource = source.getTrueSource();
        if (trueSource instanceof EntityPlayer) {
            return (EntityPlayer)trueSource;
        }
        Entity immediate = source.getImmediateSource();
        if (immediate instanceof EntityArrow && (shooter = ((EntityArrow)immediate).shootingEntity) instanceof EntityPlayer) {
            return (EntityPlayer)shooter;
        }
        if (immediate instanceof EntityTNTPrimed && (placer = ((EntityTNTPrimed)immediate).getTntPlacedBy()) instanceof EntityPlayer) {
            return (EntityPlayer)placer;
        }
        if (immediate instanceof EntityThrowable && (thrower = ((EntityThrowable)immediate).getThrower()) instanceof EntityPlayer) {
            return (EntityPlayer)thrower;
        }
        if (immediate instanceof EntityFireball && (shooter = ((EntityFireball)immediate).shootingEntity) instanceof EntityPlayer) {
            return (EntityPlayer)shooter;
        }
        if (immediate instanceof EntityFishHook && (angler = ((EntityFishHook)immediate).getAngler()) != null) {
            return angler;
        }
        EntityLivingBase owner = EntityOwnerUtil.resolveLivingOwner(immediate);
        if (owner instanceof EntityPlayer) {
            return (EntityPlayer)owner;
        }
        if (trueSource != null && trueSource != immediate && (owner = EntityOwnerUtil.resolveLivingOwner(trueSource)) instanceof EntityPlayer) {
            return (EntityPlayer)owner;
        }
        return null;
    }

    private EntityPlayerMP resolveOnlinePlayer(UUID playerId, CombatState state) {
        EntityPlayerMP player = (EntityPlayerMP)state.playerRef.get();
        if (player != null) {
            return player;
        }
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) {
            return null;
        }
        player = server.getPlayerList().getPlayerByUUID(playerId);
        if (player != null) {
            state.playerRef = new WeakReference<EntityPlayerMP>(player);
        }
        return player;
    }

    private boolean isPlayerCombatDamage(DamageSource source, EntityPlayer attacker) {
        if (source == DamageSource.IN_WALL || source == DamageSource.DROWN || source == DamageSource.FALL || source == DamageSource.FALLING_BLOCK || source == DamageSource.LAVA || source == DamageSource.HOT_FLOOR || source == DamageSource.CRAMMING || source == DamageSource.FIREWORKS) {
            return false;
        }
        return attacker != null;
    }

    private static final class CombatState {
        private WeakReference<EntityPlayerMP> playerRef;
        private int remainingTicks;
        private int lastDisplayedSecond = -1;

        private CombatState(EntityPlayerMP player, int remainingTicks) {
            this.playerRef = new WeakReference<EntityPlayerMP>(player);
            this.remainingTicks = remainingTicks;
        }
    }
}

