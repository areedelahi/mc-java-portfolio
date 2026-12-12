package com.dregoraauctions.duel;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPacketTitle;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.world.WorldServer;

import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.nio.charset.StandardCharsets;
import com.dregoraauctions.duel.DuelData.ActiveDuel;
import com.dregoraauctions.duel.DuelData.PlayerSaveState;
import com.dregoraauctions.data.CurrencyData;
import com.dregoraauctions.data.CombatData;
import com.dregoraauctions.util.ScoreboardHelper;

import static com.dregoraauctions.duel.DuelInventoryHelper.msg;

/**
 * Core logic for the Duel system, mirroring crossblades duelManager.js.
 *
 * Inventory snapshot/restore/apply is delegated to {@link DuelInventoryHelper}
 * so the logic lives in one place and is reused by CommandArena kit save.
 *
 * Flow:
 *   1. Challenger runs /duel <player> → DuelGui opens for kit selection.
 *   2. Challenger clicks a kit → sendChallenge() is called → target gets a clickable chat msg.
 *   3. Target runs /duel accept → acceptDuel() → startDuel().
 *   4. startDuel(): save both inventories + locations, teleport to arena, 5-second countdown
 *      with full resistance, then apply kit.
 *   5. On death (DuelEventHandler): endDuel() → restore inventories + teleport back.
 */
public class DuelManager {

    /** How long (ms) before a pending request expires automatically. */
    public static final long REQUEST_TTL_MS = 60_000L;

    // ────────────────────────────────────────────────────────────────────────
    // Challenge flow
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Called after challenger picks a kit from the GUI.
     * Validates state, saves a pending request and sends a clickable chat message to the target.
     */
    public static void sendChallenge(EntityPlayerMP challenger, EntityPlayerMP target,
                                     String kitName, MinecraftServer server, long wager) {
        DuelData data = DuelData.get(server.getWorld(0));

        if (data.isInDuel(challenger.getName())) {
            msg(challenger, TextFormatting.RED, "You are already in a duel! Use /duel leave to forfeit.");
            return;
        }
        if (data.isInDuel(target.getName())) {
            msg(challenger, TextFormatting.RED, target.getName() + " is already in a duel.");
            return;
        }
        if (challenger.getName().equals(target.getName())) {
            msg(challenger, TextFormatting.RED, "You cannot duel yourself.");
            return;
        }

        // Deduct wager from challenger
        if (wager > 0) {
            CurrencyData cd = CurrencyData.get(server.getWorld(0));
            if (cd.getCoins(challenger.getUniqueID()) < wager) {
                msg(challenger, TextFormatting.RED, "You do not have enough coins.");
                return;
            }
            cd.removeCoins(challenger.getUniqueID(), wager);
            msg(challenger, TextFormatting.GRAY, "Escrowed " + String.format("%,d", wager) + " coins for the wager.");
        }

        // If the target already challenged the challenger with the same kit and wager → auto-accept
        DuelData.PendingRequest reverse = data.getPendingRequest(target.getName(), challenger.getName());
        if (reverse != null && Objects.equals(reverse.kitName, kitName) && reverse.wager == wager) {
            data.clearPendingRequest(target.getName(), challenger.getName());
            msg(challenger, TextFormatting.GREEN, "Starting duel with " + target.getName() + "!");
            msg(target,     TextFormatting.GREEN, "Starting duel with " + challenger.getName() + "!");
            startDuel(challenger, target, kitName, wager, server);
            return;
        }

        if (data.hasOutgoingChallenge(challenger.getName())) {
            msg(challenger, TextFormatting.RED, "You already have an outgoing challenge. Wait for it to expire or be accepted!");
            return;
        }

        // Save the request
        data.savePendingRequest(challenger.getName(), target.getName(), kitName, wager);

        String kitDisplay = kitName == null ? "§6No Kit" : "§e" + kitName;
        String wagerStr = wager > 0 ? " §7(Wager: §6" + String.format("%,d", wager) + " coins§7)" : "";
        msg(challenger, TextFormatting.GREEN, "Challenge sent to " + target.getName() + "!" + wagerStr);

        // Build clickable accept / decline message for target
        ITextComponent acceptAction = new TextComponentString(TextFormatting.GREEN + "[Accept]");
        acceptAction.getStyle().setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/duel accept " + challenger.getName()));

        ITextComponent declineAction = new TextComponentString(TextFormatting.RED + " [Decline]");
        declineAction.getStyle().setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/duel decline " + challenger.getName()));

        ITextComponent wagerText = new TextComponentString(wager > 0 ? "\n§7Wager: §e" + String.format("%,d", wager) + " coins" : "");

        ITextComponent message = new TextComponentString(TextFormatting.AQUA + challenger.getName()
                + TextFormatting.GRAY + " challenged you to a duel! " + kitDisplay)
                .appendSibling(wagerText)
                .appendSibling(new TextComponentString("\n"))
                .appendSibling(acceptAction)
                .appendSibling(declineAction);

        target.sendMessage(message);
        target.playSound(net.minecraft.init.SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.2f);
    }

    // ────────────────────────────────────────────────────────────────────────
    // Accept / Decline
    // ────────────────────────────────────────────────────────────────────────

    public static void acceptDuel(EntityPlayerMP target, String challengerName,
                                   MinecraftServer server) {
        DuelData data = DuelData.get(server.getWorld(0));

        if (challengerName == null || challengerName.isEmpty()) {
            List<String> incoming = data.getIncomingChallenges(target.getName());
            if (incoming.isEmpty()) {
                msg(target, TextFormatting.RED, "You have no pending duel requests.");
                return;
            }
            challengerName = incoming.get(incoming.size() - 1);
        }

        DuelData.PendingRequest req = data.getPendingRequest(challengerName, target.getName());
        if (req == null) {
            msg(target, TextFormatting.RED, "No pending request from " + challengerName + ".");
            return;
        }

        EntityPlayerMP challenger = server.getPlayerList().getPlayerByUsername(challengerName);
        if (challenger == null) {
            msg(target, TextFormatting.RED, challengerName + " is no longer online.");
            data.clearPendingRequest(challengerName, target.getName());
            return;
        }
        if (data.isInDuel(challengerName)) {
            msg(target, TextFormatting.RED, challengerName + " is already in another duel.");
            data.clearPendingRequest(challengerName, target.getName());
            return;
        }
        if (data.isInDuel(target.getName())) {
            msg(target, TextFormatting.RED, "You are already in a duel!");
            return;
        }

        // Deduct wager from target
        if (req.wager > 0) {
            CurrencyData cd = CurrencyData.get(server.getWorld(0));
            if (cd.getCoins(target.getUniqueID()) < req.wager) {
                msg(target, TextFormatting.RED, "You do not have enough coins for the wager.");
                msg(challenger, TextFormatting.RED, target.getName() + " does not have enough coins for the wager.");
                return;
            }
            cd.removeCoins(target.getUniqueID(), req.wager);
        }

        data.clearPendingRequest(challengerName, target.getName());
        msg(target,      TextFormatting.GREEN, "Accepted duel with §b" + challengerName + "§a!");
        msg(challenger,  TextFormatting.GREEN, "§b" + target.getName() + "§a accepted your duel!");

        startDuel(challenger, target, req.kitName, req.wager, server);
    }

    public static void declineDuel(EntityPlayerMP target, String challengerName,
                                    MinecraftServer server) {
        DuelData data = DuelData.get(server.getWorld(0));

        if (challengerName == null || challengerName.isEmpty()) {
            List<String> incoming = data.getIncomingChallenges(target.getName());
            if (incoming.isEmpty()) {
                msg(target, TextFormatting.RED, "You have no pending duel requests.");
                return;
            }
            for (String c : incoming) {
                DuelData.PendingRequest req = data.getPendingRequest(c, target.getName());
                if (req != null && req.wager > 0) {
                    CurrencyData.get(server.getWorld(0)).addCoins(
                            server.getPlayerList().getPlayerByUsername(c).getUniqueID(), req.wager);
                }
                data.clearPendingRequest(c, target.getName());
                EntityPlayerMP ch = server.getPlayerList().getPlayerByUsername(c);
                if (ch != null) msg(ch, TextFormatting.GRAY,
                        target.getName() + " declined your duel request.");
            }
            msg(target, TextFormatting.GRAY, "Declined " + incoming.size() + " request(s).");
            return;
        }

        DuelData.PendingRequest req = data.getPendingRequest(challengerName, target.getName());
        if (req == null) {
            msg(target, TextFormatting.RED, "No pending request from " + challengerName + ".");
            return;
        }
        if (req.wager > 0) {
            CurrencyData.get(server.getWorld(0)).addCoins(
                    server.getPlayerList().getPlayerByUsername(challengerName).getUniqueID(), req.wager);
        }
        data.clearPendingRequest(challengerName, target.getName());
        msg(target, TextFormatting.GRAY, "Declined duel from §e" + challengerName + "§7.");
        EntityPlayerMP challenger = server.getPlayerList().getPlayerByUsername(challengerName);
        if (challenger != null) {
            msg(challenger, TextFormatting.GRAY, target.getName() + " declined your duel request.");
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // Start duel
    // ────────────────────────────────────────────────────────────────────────

    public static void startDuel(EntityPlayerMP p1, EntityPlayerMP p2,
                                  String kitName, long wager, MinecraftServer server) {
        DuelData data = DuelData.get(server.getWorld(0));

        int slot = data.findFreeArenaSlot();
        if (slot < 0) {
            String errorMsg = !data.hasAnyArena()
                    ? "No arenas have been configured yet. Tell an admin to use /arena set."
                    : "All arenas are currently occupied. Try again in a moment.";
            msg(p1, TextFormatting.RED, errorMsg);
            msg(p2, TextFormatting.RED, errorMsg);
            return;
        }

        DuelData.ArenaEntry arena = data.getArena(slot);

        // Save both players' states (inventory + location) via shared helper
        data.savePlayerState(p1.getName(), DuelInventoryHelper.snapshotPlayer(p1));
        data.savePlayerState(p2.getName(), DuelInventoryHelper.snapshotPlayer(p2));

        data.markArenaInUse(slot, p1.getName(), p2.getName());
        data.setActiveDuel(p1.getName(), p2.getName(), kitName, slot, wager);

        // Dismount any riding entities or passengers
        p1.dismountRidingEntity();
        p1.removePassengers();
        p2.dismountRidingEntity();
        p2.removePassengers();

        // Teleport to arena
        WorldServer targetWorld = getWorldForArena(server, arena);
        teleportPlayer(p1, targetWorld, arena.x1, arena.y1, arena.z1, p1.rotationYaw, p1.rotationPitch);
        teleportPlayer(p2, targetWorld, arena.x2, arena.y2, arena.z2, p2.rotationYaw, p2.rotationPitch);

        // Clear inventories for kit-based duels, or clear baubles for all duels
        if (kitName != null) {
            DuelInventoryHelper.clearInventory(p1);
            DuelInventoryHelper.clearInventory(p2);
        } else {
            DuelInventoryHelper.clearBaubles(p1);
            DuelInventoryHelper.clearBaubles(p2);
        }

        applyCountdownEffects(p1);
        applyCountdownEffects(p2);
        
        p1.setHealth(p1.getMaxHealth());
        p1.getFoodStats().addStats(20, 1.0f);
        p2.setHealth(p2.getMaxHealth());
        p2.getFoodStats().addStats(20, 1.0f);
        server.getCommandManager().executeCommand(server, "/thirst " + p1.getName() + " full");
        server.getCommandManager().executeCommand(server, "/thirst " + p2.getName() + " full");

        String kitDisplay = kitName == null ? "§6No Kit" : "§e" + kitName;
        msg(p1, TextFormatting.AQUA, "Duel starting in 5 seconds! Kit: " + kitDisplay + " §8(Arena #" + slot + ")");
        msg(p2, TextFormatting.AQUA, "Duel starting in 5 seconds! Kit: " + kitDisplay + " §8(Arena #" + slot + ")");

        DuelCountdown.schedule(server, p1.getName(), p2.getName(), kitName, slot, 5);
    }

    // ────────────────────────────────────────────────────────────────────────
    // End duel
    // ────────────────────────────────────────────────────────────────────────

    private static final Map<UUID, Map<UUID, Long>> killCooldowns = new ConcurrentHashMap<>();
    private static final long COOLDOWN_MS = 30L * 60L * 1000L; // 30 minutes

    public static void endDuel(final String winnerName, final String loserName, final String reason,
                                final MinecraftServer server) {
        server.addScheduledTask(() -> {
            DuelData data = DuelData.get(server.getWorld(0));

            DuelData.ActiveDuel duel = data.getActiveDuel(winnerName);
            if (duel == null) duel = data.getActiveDuel(loserName);
            if (duel == null) return; // already cleaned up

            int arenaSlot = duel.arenaSlot;
            long wager = duel.wager;
            data.clearActiveDuel(winnerName, loserName);

            if (wager > 0) {
                CurrencyData cd = CurrencyData.get(server.getWorld(0));
                EntityPlayerMP winner = server.getPlayerList().getPlayerByUsername(winnerName);
                if (winner != null) {
                    cd.addCoins(winner.getUniqueID(), wager * 2);
                    msg(winner, TextFormatting.YELLOW, "You won the wager pot of " + String.format("%,d", wager * 2) + " coins!");
                } else {
                    cd.addCoins(UUID.nameUUIDFromBytes(("OfflinePlayer:" + winnerName).getBytes(StandardCharsets.UTF_8)), wager * 2);
                }
            }
            
            data.clearArenaInUse(arenaSlot);

            if (arenaSlot > 0) cleanupArenaItems(arenaSlot, duel, data, server);

            String reasonDisplay = reason.equals("kill") ? "KO"
                    : reason.equals("forfeit") ? "Forfeit" : "Disconnect";
            server.getPlayerList().sendMessage(new TextComponentString(
                    TextFormatting.GRAY + "[" + TextFormatting.AQUA + "Duels"
                    + TextFormatting.GRAY + "] " + TextFormatting.AQUA + winnerName
                    + TextFormatting.GREEN + " won" + TextFormatting.WHITE
                    + " against " + TextFormatting.AQUA + loserName
                    + TextFormatting.GRAY + "! (" + reasonDisplay + ")"));

            if ("kill".equals(reason)) {
                EntityPlayerMP winner = server.getPlayerList().getPlayerByUsername(winnerName);
                EntityPlayerMP loser = server.getPlayerList().getPlayerByUsername(loserName);
                CombatData combatData = CombatData.get(server.getWorld(0));
                
                if (winner != null) {
                    combatData.addKill(winner.getUniqueID());
                    if (loser != null) {
                        combatData.addDeath(loser.getUniqueID());
                        
                        long now = System.currentTimeMillis();
                        Map<UUID, Long> victims = killCooldowns.computeIfAbsent(winner.getUniqueID(), k -> new ConcurrentHashMap<>());
                        long lastKillTime = victims.getOrDefault(loser.getUniqueID(), 0L);

                        if (now - lastKillTime > COOLDOWN_MS) {
                            victims.put(loser.getUniqueID(), now);
                            CurrencyData cd = CurrencyData.get(server.getWorld(0));
                            cd.addGems(winner.getUniqueID(), 10);
                            msg(winner, TextFormatting.AQUA, "You received " + TextFormatting.WHITE + "10 Gems" + TextFormatting.AQUA + " for killing " + TextFormatting.YELLOW + loserName + TextFormatting.AQUA + "!");
                        } else {
                            long left = COOLDOWN_MS - (now - lastKillTime);
                            long minsLeft = left / 60000;
                            msg(winner, TextFormatting.GRAY, "You recently killed " + loserName + ". No gem reward. (" + minsLeft + "m left)");
                        }
                    }
                    ScoreboardHelper.updatePlayerScoreboard(winner, server.getTickCounter());
                }
                if (loser != null) {
                    ScoreboardHelper.updatePlayerScoreboard(loser, server.getTickCounter());
                }
            }

            restorePlayer(winnerName, server, data,
                    TextFormatting.GREEN + "Victory!", TextFormatting.WHITE + "vs " + loserName,
                    TextFormatting.GREEN, "Duel over! Inventory and location restored.");

            restorePlayer(loserName, server, data,
                    TextFormatting.RED + "Defeated!", TextFormatting.WHITE + "by " + winnerName,
                    TextFormatting.RED, "Duel over. Inventory and location restored.");
        });
    }

    public static void forfeitDuel(EntityPlayerMP player, MinecraftServer server) {
        DuelData data = DuelData.get(server.getWorld(0));
        DuelData.ActiveDuel duel = data.getActiveDuel(player.getName());
        if (duel == null) {
            msg(player, TextFormatting.RED, "You are not in a duel.");
            return;
        }
        endDuel(duel.opponent, player.getName(), "forfeit", server);
    }

    // ────────────────────────────────────────────────────────────────────────
    // Kit application (called by DuelCountdown after the delay)
    // ────────────────────────────────────────────────────────────────────────

    public static void applyKit(EntityPlayerMP player, String kitName, MinecraftServer server) {
        if (kitName == null) return; // No-Kit mode — player keeps their own gear

        DuelData data = DuelData.get(server.getWorld(0));
        DuelData.SavedKit kit = data.getKit(kitName);
        if (kit == null) {
            msg(player, TextFormatting.RED, "Kit '" + kitName + "' no longer exists — fighting with no kit.");
            return;
        }
        DuelInventoryHelper.applyKit(player, kit);
    }

    // ────────────────────────────────────────────────────────────────────────
    // Internal helpers
    // ────────────────────────────────────────────────────────────────────────

    /** Restore one participant after a duel ends. Handles the offline case gracefully. */
    private static void restorePlayer(String playerName, MinecraftServer server,
                                       DuelData data, String titleText, String subtitleText,
                                       TextFormatting msgColour, String msgText) {
        EntityPlayerMP player = server.getPlayerList().getPlayerByUsername(playerName);
        if (player != null) {
            player.clearActivePotions();
            DuelData.PlayerSaveState state = data.getPlayerState(playerName);
            data.clearPlayerState(playerName);
            if (state != null) {
                DuelInventoryHelper.restoreInventory(player, state);
                WorldServer targetWorld = server.getWorld(state.dimension);
                if (targetWorld == null) targetWorld = server.getWorld(0);
                teleportPlayer(player, targetWorld, state.x, state.y, state.z, state.yaw, state.pitch);
            }
            player.setHealth(player.getMaxHealth());
            player.getFoodStats().addStats(20, 1.0f);
            server.getCommandManager().executeCommand(server, "/thirst " + player.getName() + " full");
            sendTitle(player, titleText, subtitleText);
            msg(player, msgColour, msgText);
        } else {
            // Player offline — clear their save state so it doesn't persist indefinitely
            data.clearPlayerState(playerName);
        }
    }

    /** Teleport a player, handling cross-dimension travel correctly for Forge 1.12.2. */
    private static void teleportPlayer(EntityPlayerMP player, WorldServer targetWorld,
                                        double x, double y, double z, float yaw, float pitch) {
        MinecraftServer server = player.mcServer;
        if (player.dimension != targetWorld.provider.getDimension()) {
            server.getPlayerList().transferPlayerToDimension(
                    player, targetWorld.provider.getDimension(),
                    new NoPortalTeleporter(targetWorld));
        }
        player.connection.setPlayerLocation(x, y, z, yaw, pitch);
    }

    private static void applyCountdownEffects(EntityPlayerMP player) {
        // Resistance 5 + Regen 5 for 7 seconds (140 ticks) — immune during countdown
        player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,   140, 4, false, false));
        player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 140, 4, false, false));
    }

    private static void cleanupArenaItems(int slot, DuelData.ActiveDuel duel, DuelData data, MinecraftServer server) {
        DuelData.ArenaEntry arena = data.getArena(slot);
        if (arena == null) return;

        WorldServer world = getWorldForArena(server, arena);
        
        // 1. Rollback placed blocks
        for (net.minecraft.util.math.BlockPos pos : duel.placedBlocks) {
            world.setBlockToAir(pos);
        }
        duel.placedBlocks.clear();
        
        // 2. Clear entities
        double minX = Math.min(arena.x1, arena.x2) - 20;
        double minY = Math.min(arena.y1, arena.y2) - 5;
        double minZ = Math.min(arena.z1, arena.z2) - 20;
        double maxX = Math.max(arena.x1, arena.x2) + 20;
        double maxY = Math.max(arena.y1, arena.y2) + 20;
        double maxZ = Math.max(arena.z1, arena.z2) + 20;

        List<net.minecraft.entity.Entity> entities = world.getEntitiesWithinAABB(
                net.minecraft.entity.Entity.class, new net.minecraft.util.math.AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ));
        for (net.minecraft.entity.Entity e : entities) {
            if (e instanceof net.minecraft.entity.player.EntityPlayer) continue;
            // In RLCraft, summons/pets extend EntityLiving or EntityLivingBase, we generally leave them or clear them. 
            // The safest is to clear items and projectiles.
            if (e instanceof net.minecraft.entity.item.EntityItem ||
                e instanceof net.minecraft.entity.IProjectile ||
                e instanceof net.minecraft.entity.projectile.EntityFireball ||
                e instanceof net.minecraft.entity.EntityAreaEffectCloud) {
                e.setDead();
            }
        }
    }

    private static WorldServer getWorldForArena(MinecraftServer server, DuelData.ArenaEntry arena) {
        if (arena.dimension == null) return server.getWorld(0);
        switch (arena.dimension.toLowerCase()) {
            case "nether":  return server.getWorld(-1);
            case "the_end":
            case "end":     return server.getWorld(1);
            default:        return server.getWorld(0);
        }
    }

    private static void sendTitle(EntityPlayerMP player, String title, String subtitle) {
        player.connection.sendPacket(new SPacketTitle(
                SPacketTitle.Type.TITLE,    new TextComponentString(title),    -1, -1, -1));
        player.connection.sendPacket(new SPacketTitle(
                SPacketTitle.Type.SUBTITLE, new TextComponentString(subtitle), -1, -1, -1));
        player.connection.sendPacket(new SPacketTitle(
                SPacketTitle.Type.TIMES, null, 10, 40, 20));
    }
}
