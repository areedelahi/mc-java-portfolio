package com.dregoraauctions.events;

import com.dregoraauctions.data.CombatData;
import com.dregoraauctions.data.CurrencyData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Collection;

public class TabListHandler {

    // Team name prefix unique to this mod so we don't interfere with other teams.
    private static final String TEAM_PREFIX = "dregora_r_";

    private int tickCounter = 0;

    // -----------------------------------------------------------------------
    // TEAM SORTING & CUSTOM DISPLAY NAME
    // We assign players to teams named like "dregora_r_0001" (richest) ... 
    // The CLIENT sorts the tab list alphabetically by teamName+playerName.
    // Then we send an SPacketPlayerListItem(UPDATE_DISPLAY_NAME) to force
    // the client to render our custom stats. This does not change the 
    // general player display name (used in chat/death messages).
    // -----------------------------------------------------------------------
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (tickCounter++ % 40 != 0) return; // every 2 seconds

        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) return;

        List<EntityPlayerMP> players = new ArrayList<>(server.getPlayerList().getPlayers());
        if (players.isEmpty()) return;

        CurrencyData cd = CurrencyData.get(server.getWorld(0));
        CombatData combat = CombatData.get(server.getWorld(0));

        // Sort richest → poorest
        players.sort((p1, p2) -> Long.compare(cd.getCoins(p2.getUniqueID()), cd.getCoins(p1.getUniqueID())));

        Scoreboard sb = server.getWorld(0).getScoreboard();

        // Remove all players from our mod's teams to avoid stale entries
        for (ScorePlayerTeam team : new ArrayList<>(sb.getTeams())) {
            if (team.getName().startsWith(TEAM_PREFIX)) {
                java.util.Collection<String> members = team.getMembershipCollection();
                for (String member : new ArrayList<>(members)) {
                    sb.removePlayerFromTeam(member, team);
                }
            }
        }

        // We prepare a packet to update everyone's display name
        net.minecraft.network.play.server.SPacketPlayerListItem packet = new net.minecraft.network.play.server.SPacketPlayerListItem();
        List<net.minecraft.network.play.server.SPacketPlayerListItem.AddPlayerData> entries = net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
            net.minecraft.network.play.server.SPacketPlayerListItem.class, packet, new String[]{"players", "field_179769_b", "b"}
        );
        // Set action via reflection as well
        net.minecraftforge.fml.relauncher.ReflectionHelper.setPrivateValue(
            net.minecraft.network.play.server.SPacketPlayerListItem.class, packet, net.minecraft.network.play.server.SPacketPlayerListItem.Action.UPDATE_DISPLAY_NAME, new String[]{"action", "field_179770_a", "a"}
        );

        // Assign each player to a team based on their rank and add to packet
        for (int i = 0; i < players.size(); i++) {
            EntityPlayerMP player = players.get(i);
            String teamName = TEAM_PREFIX + String.format("%04d", i);

            ScorePlayerTeam team = sb.getTeam(teamName);
            if (team == null) {
                team = sb.createTeam(teamName);
            }

            sb.addPlayerToTeam(player.getName(), teamName);

            // Format custom name
            long coins  = cd.getCoins(player.getUniqueID());
            long gems   = cd.getGems(player.getUniqueID());
            int  kills  = combat.getKills(player.getUniqueID());
            int  deaths = combat.getDeaths(player.getUniqueID());
            String formatted = "\u00a78[\u00a76" + fmt(coins) + " \u00a7b" + fmt(gems) + "G\u00a78] \u00a78[\u00a7c" + kills + "K\u00a77/\u00a77" + deaths + "D\u00a78] \u00a7r" + player.getName();
            
            entries.add(packet.new AddPlayerData(player.getGameProfile(), player.ping, player.interactionManager.getGameType(), new net.minecraft.util.text.TextComponentString(formatted)));
        }

        // Broadcast the update ONLY to clients that are fully loaded
        for (EntityPlayerMP player : players) {
            if (player.connection != null && player.ticksExisted > 60) {
                player.connection.sendPacket(packet);
            }
        }
    }

    private String fmt(long num) {
        if (num >= 1_000_000_000_000L) return String.format("%.1fT", num / 1_000_000_000_000.0).replace(".0", "");
        if (num >= 1_000_000_000L) return String.format("%.1fB", num / 1_000_000_000.0).replace(".0", "");
        if (num >= 1_000_000L) return String.format("%.1fM", num / 1_000_000.0).replace(".0", "");
        if (num >= 10_000L) return (num / 1000) + "K";
        if (num >= 1_000L) return String.format("%.1fK", num / 1000.0).replace(".0", "");
        return String.valueOf(num);
    }
}
