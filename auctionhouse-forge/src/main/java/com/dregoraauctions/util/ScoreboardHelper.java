package com.dregoraauctions.util;

import com.dregoraauctions.AuctionHouseMod;
import com.dregoraauctions.config.RankManager;
import com.dregoraauctions.config.ScoreboardConfig;
import com.dregoraauctions.data.CurrencyData;
import com.dregoraauctions.data.PlaytimeData;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketDisplayObjective;
import net.minecraft.network.play.server.SPacketScoreboardObjective;
import net.minecraft.network.play.server.SPacketUpdateScore;
import net.minecraft.scoreboard.IScoreCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;

import java.util.*;
import java.util.Collection;

public class ScoreboardHelper {

    private static final String OBJ_NAME = "dregoraauc";

    // Unique suffixes so each sidebar line has a distinct score-name identifier.
    // Color codes here make duplicate blank lines distinguishable to the client.
    private static final String[] LINE_SUFFIXES = {
            "\u00a70\u00a7r", "\u00a71\u00a7r", "\u00a72\u00a7r",
            "\u00a73\u00a7r", "\u00a74\u00a7r", "\u00a75\u00a7r",
            "\u00a76\u00a7r", "\u00a77\u00a7r", "\u00a78\u00a7r",
            "\u00a79\u00a7r", "\u00a7a\u00a7r", "\u00a7b\u00a7r"
    };

    private static final Map<UUID, List<String>> playerScoreNames = new HashMap<>();

    // ---------------------------------------------------------------------------
    //  Objective — registered in the REAL server scoreboard so vanilla's
    //  post-join scoreboard sync does not wipe our sidebar display slot.
    // ---------------------------------------------------------------------------

    private static ScoreObjective getOrCreateObjective(MinecraftServer server) {
        Scoreboard sb = server.getWorld(0).getScoreboard();
        ScoreObjective obj = sb.getObjective(OBJ_NAME);
        if (obj == null) {
            obj = sb.addScoreObjective(OBJ_NAME, IScoreCriteria.DUMMY);
        }
        // Keep the display name in sync with config on every call.
        ScoreboardConfig cfg = AuctionHouseMod.getScoreboardConfig();
        obj.setDisplayName(cfg != null ? cfg.getTitle() : "\u00a76\u00a7lDregora");
        return obj;
    }

    /**
     * Called once at server start to register the objective and claim sidebar slot 1.
     * Because the objective now lives in the real server scoreboard, vanilla's own
     * scoreboard sync will include it in the packets sent to every joining player.
     */
    public static void initObjectives(MinecraftServer server) {
        ScoreObjective obj = getOrCreateObjective(server);
        Scoreboard sb = server.getWorld(0).getScoreboard();

        // Purge any globally-saved scores that were registered in previous
        // versions. Without this, vanilla's scoreboard sync broadcasts these
        // stale entries to every client, causing the sidebar duplication bug.
        Collection<Score> existingScores = new ArrayList<>(sb.getSortedScores(obj));
        for (Score score : existingScores) {
            sb.removeObjectiveFromEntity(score.getPlayerName(), obj);
        }

        // Claim sidebar display slot globally — the server's scoreboard sync will
        // propagate this to every client on join without any extra packets from us.
        sb.setObjectiveInDisplaySlot(1, obj);
    }

    // ---------------------------------------------------------------------------
    //  Per-player update (coins/gems/etc. differ per player)
    // ---------------------------------------------------------------------------

    public static void setupPlayerScoreboard(EntityPlayerMP player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        ScoreObjective obj = getOrCreateObjective(server);

        // Vanilla scoreboard sync already sends CREATE (0) and DISPLAY (1) during login.
        // Sending CREATE again here causes an IllegalArgumentException on the client!
        // We only send action 2 (UPDATE) to ensure the title is current.
        player.connection.sendPacket(new SPacketScoreboardObjective(obj, 2));
    }

    public static void updatePlayerScoreboard(EntityPlayerMP player, long currentTick) {
        ScoreboardConfig config = AuctionHouseMod.getScoreboardConfig();
        if (config != null && !config.isEnabled()) return;

        MinecraftServer server = player.getServer();
        if (server == null) return;

        ScoreObjective obj = getOrCreateObjective(server);
        Scoreboard sb  = server.getWorld(0).getScoreboard();
        UUID uuid = player.getUniqueID();

        // DO NOT send action 0 (CREATE) here, as the client already has the objective
        // and it will trigger an IllegalArgumentException and crash their game!
        player.connection.sendPacket(new SPacketScoreboardObjective(obj, 2)); // update display name
        player.connection.sendPacket(new SPacketDisplayObjective(1, obj));

        // Remove previous per-player score entries from the client.
        List<String> prevNames = playerScoreNames.get(uuid);
        if (prevNames != null) {
            for (String name : prevNames) {
                // SPacketUpdateScore(playerName, objective) = REMOVE action
                player.connection.sendPacket(new SPacketUpdateScore(name, obj));
            }
        }

        // Build the new lines.
        CurrencyData cd = CurrencyData.get(player.getServer().getWorld(0));
        PlaytimeData pd = PlaytimeData.get(player.getServer().getWorld(0));
        com.dregoraauctions.data.CombatData cData = com.dregoraauctions.data.CombatData.get(player.getServer().getWorld(0));
        RankManager rm  = AuctionHouseMod.getRankManager();

        long coins    = cd.getCoins(uuid);
        long gems     = cd.getGems(uuid);
        int  kills    = cData.getKills(uuid);
        int  deaths   = cData.getDeaths(uuid);
        int  minsLeft = pd.getMinutesUntilNextGem(uuid, currentTick);
        int  mult     = rm.getGemsPerHour(uuid);

        String line1     = config != null ? config.getLine1() : "";
        String line2     = config != null ? config.getLine2() : "";
        String line3     = config != null ? config.getLine3() : "";
        String coinLine  = (config != null ? config.getCoinPrefix() : "\u00a76Coins: \u00a7f")
                           + String.format("%,d", coins);
        String gemLine   = String.format("%,d", gems)
                           + (config != null ? config.getGemSuffix() : " \u00a7bGems");
        String killLine  = (config != null ? config.getKillPrefix() : "\u00a7cKills: \u00a7f")
                           + String.format("%,d", kills);
        String deathLine = (config != null ? config.getDeathPrefix() : "\u00a77Deaths: \u00a7f")
                           + String.format("%,d", deaths);
        String timerLine = "\u00a7e" + minsLeft + "m \u00a77until next Gem";
        String multLine  = "\u00a77Multiplier: \u00a7a" + mult + "x";

        List<String> newNames = new ArrayList<>();
        newNames.add(sendScore(player, obj, sb, line1,     9, 0));
        newNames.add(sendScore(player, obj, sb, line2,     8, 1));
        newNames.add(sendScore(player, obj, sb, line3,     7, 2));
        newNames.add(sendScore(player, obj, sb, coinLine,  6, 3));
        newNames.add(sendScore(player, obj, sb, gemLine,   5, 4));
        newNames.add(sendScore(player, obj, sb, killLine,  4, 5));
        newNames.add(sendScore(player, obj, sb, deathLine, 3, 6));
        newNames.add(sendScore(player, obj, sb, timerLine, 2, 7));
        newNames.add(sendScore(player, obj, sb, multLine,  1, 8));

        playerScoreNames.put(uuid, newNames);
    }

    private static final Scoreboard DUMMY_SB = new Scoreboard();

    private static String sendScore(EntityPlayerMP player, ScoreObjective obj,
                                    Scoreboard sb, String text, int value, int lineIndex) {
        String suffix    = LINE_SUFFIXES[lineIndex % LINE_SUFFIXES.length];
        String scoreName = text + suffix;

        // Minecraft 1.12.2 score names are capped at 40 chars.
        if (scoreName.length() > 40) {
            scoreName = text.substring(0, Math.max(0, 40 - suffix.length())) + suffix;
        }

        // CRITICAL FIX: We MUST use a dummy Scoreboard here!
        // If we use the ServerScoreboard, calling score.setScorePoints(value) will
        // trigger ServerScoreboard.onScoreUpdated, which forcefully BROADCASTS this
        // player-specific score to EVERY player on the server!
        Score score = new Score(DUMMY_SB, obj, scoreName);
        score.setScorePoints(value);
        player.connection.sendPacket(new SPacketUpdateScore(score));

        return scoreName;
    }

    public static void updateScores(EntityPlayerMP player, long coins, long gems) {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) return;
        updatePlayerScoreboard(player, server.getTickCounter());
    }

    public static void cleanupPlayer(EntityPlayerMP player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        Scoreboard sb  = server.getWorld(0).getScoreboard();
        ScoreObjective obj = sb.getObjective(OBJ_NAME);
        UUID uuid = player.getUniqueID();

        List<String> names = playerScoreNames.remove(uuid);
        if (names != null && obj != null) {
            for (String name : names) {
                player.connection.sendPacket(new SPacketUpdateScore(name, obj));
                sb.removeObjectiveFromEntity(name, obj);
            }
        }
    }
}
