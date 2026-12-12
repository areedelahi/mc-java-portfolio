package com.dregoraauctions.duel;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextFormatting;

import java.util.HashMap;
import java.util.Map;

import static com.dregoraauctions.duel.DuelInventoryHelper.msg;

/**
 * Runs the pre-duel countdown on the server thread using scheduled ticks.
 *
 * We can't use Thread.sleep on the server thread (it would freeze the whole server),
 * so instead we register a per-tick callback that counts down using the tick counter.
 *
 * DuelManager.startDuel() calls DuelCountdown.schedule() after teleporting both players.
 * Each second of the countdown is handled by the tick method called from DuelEventHandler's
 * ServerTickEvent handler.
 */
public class DuelCountdown {

    private static final Map<String, CountdownEntry> pending = new HashMap<>();

    private static class CountdownEntry {
        final String p1;
        final String p2;
        final String kitName;
        final int arenaSlot;
        int secondsLeft;
        long nextTickMs;

        CountdownEntry(String p1, String p2, String kitName, int arenaSlot, int seconds) {
            this.p1 = p1;
            this.p2 = p2;
            this.kitName = kitName;
            this.arenaSlot = arenaSlot;
            this.secondsLeft = seconds;
            this.nextTickMs = System.currentTimeMillis() + 1000L;
        }
    }

    /**
     * Schedule a countdown for two players.
     * Called from the server thread (DuelManager.startDuel).
     */
    public static void schedule(MinecraftServer server,
                                 String p1Name, String p2Name,
                                 String kitName, int arenaSlot, int seconds) {
        // Key by the pair so we can cancel it on forfeit/disconnect
        pending.put(pairKey(p1Name, p2Name),
                new CountdownEntry(p1Name, p2Name, kitName, arenaSlot, seconds));
    }

    /** Cancel any pending countdown for these two players. */
    public static void cancel(String p1Name, String p2Name) {
        pending.remove(pairKey(p1Name, p2Name));
        pending.remove(pairKey(p2Name, p1Name));
    }

    /**
     * Called every server tick from DuelEventHandler.
     * Processes all pending countdowns and fires kit application when time is up.
     */
    public static void tick(MinecraftServer server) {
        if (pending.isEmpty()) return;
        long now = System.currentTimeMillis();

        pending.entrySet().removeIf(entry -> {
            CountdownEntry cd = entry.getValue();
            if (now < cd.nextTickMs) return false; // not yet

            cd.nextTickMs += 1000L;
            cd.secondsLeft--;

            EntityPlayerMP p1 = server.getPlayerList().getPlayerByUsername(cd.p1);
            EntityPlayerMP p2 = server.getPlayerList().getPlayerByUsername(cd.p2);

            // If either player went offline during countdown, abort the whole duel
            if (p1 == null || p2 == null) {
                String offline = (p1 == null) ? cd.p1 : cd.p2;
                String online  = (p1 == null) ? cd.p2 : cd.p1;
                EntityPlayerMP onlinePlayer = (p1 == null) ? p2 : p1;
                // endDuel handles everything including restore
                DuelManager.endDuel(online, offline, "disconnect", server);
                return true; // remove
            }

            if (cd.secondsLeft > 0) {
                // Countdown tick
                msg(p1, TextFormatting.YELLOW, cd.secondsLeft + "...");
                msg(p2, TextFormatting.YELLOW, cd.secondsLeft + "...");
                p1.playSound(net.minecraft.init.SoundEvents.BLOCK_NOTE_HAT, 1.0f, 1.0f);
                p2.playSound(net.minecraft.init.SoundEvents.BLOCK_NOTE_HAT, 1.0f, 1.0f);
                return false; // keep
            } else {
                // Countdown finished — apply kit and start fight
                DuelManager.applyKit(p1, cd.kitName, server);
                DuelManager.applyKit(p2, cd.kitName, server);

                String kitDisplay = cd.kitName == null ? "§6No Kit" : "§e" + cd.kitName;
                msg(p1, TextFormatting.GREEN,
                        "§a§lFIGHT! §r§7vs §b" + cd.p2 + " §7— " + kitDisplay
                        + " §8(Arena #" + cd.arenaSlot + ")");
                msg(p2, TextFormatting.GREEN,
                        "§a§lFIGHT! §r§7vs §b" + cd.p1 + " §7— " + kitDisplay
                        + " §8(Arena #" + cd.arenaSlot + ")");

                p1.playSound(net.minecraft.init.SoundEvents.ENTITY_WITHER_SPAWN, 0.8f, 1.2f);
                p2.playSound(net.minecraft.init.SoundEvents.ENTITY_WITHER_SPAWN, 0.8f, 1.2f);

                return true; // remove from pending — duel is live
            }
        });
    }

    private static String pairKey(String a, String b) {
        // Canonical order so both (a,b) and (b,a) map to the same key when looked up both ways
        return a + "|" + b;
    }
}
