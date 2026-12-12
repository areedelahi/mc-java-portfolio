package com.dregoraauctions.events;

import com.dregoraauctions.AuctionHouseMod;
import com.dregoraauctions.config.RankManager;
import com.dregoraauctions.data.AuctionData;
import com.dregoraauctions.data.CurrencyData;
import com.dregoraauctions.data.OrderData;
import com.dregoraauctions.util.ScoreboardHelper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

public class PlayerJoinHandler {

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player.world.isRemote) return;
        if (!(event.player instanceof EntityPlayerMP)) return;

        EntityPlayerMP player = (EntityPlayerMP) event.player;
        MinecraftServer server = player.getServer();
        if (server == null) return;

        CurrencyData cd = CurrencyData.get(server.getWorld(0));
        RankManager rm = AuctionHouseMod.getRankManager();
        AuctionData ad = AuctionData.get(server.getWorld(0));

        long coins = cd.getCoins(player.getUniqueID());
        long gems = cd.getGems(player.getUniqueID());
        String rank = rm.getPlayerRank(player.getUniqueID());
        int gemsPerHr = rm.getGemsPerHour(player.getUniqueID());

        player.sendMessage(new TextComponentString(""));
        player.sendMessage(new TextComponentString(TextFormatting.GOLD + "\u2727 " + TextFormatting.YELLOW + "Welcome back! "
                + TextFormatting.GOLD + "\u2727"));
        player.sendMessage(new TextComponentString(TextFormatting.GOLD + "  Coins: " + TextFormatting.WHITE + String.format("%,d", coins)
                + TextFormatting.GRAY + "  |  " + TextFormatting.AQUA + "Gems: " + TextFormatting.WHITE + String.format("%,d", gems)));
        player.sendMessage(new TextComponentString(TextFormatting.GRAY + "  Rank: " + TextFormatting.YELLOW + rank
                + TextFormatting.GRAY + " (" + TextFormatting.AQUA + gemsPerHr + "/hr" + TextFormatting.GRAY + ")"));

        int expired = ad.getExpiredItemCount(player.getUniqueID());
        if (expired > 0) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "  \u26a0 You have " + expired
                    + " expired listing(s)! Use " + TextFormatting.YELLOW + "/ah" + TextFormatting.RED + " to claim."));
        }

        OrderData od = OrderData.get(server.getWorld(0));
        int collectionCount = od.getCollectionCount(player.getUniqueID());
        if (collectionCount > 0) {
            player.sendMessage(new TextComponentString(TextFormatting.GREEN + "  \u2714 You have " + collectionCount
                    + " item stack(s) to collect! Use " + TextFormatting.YELLOW + "/orders collect" + TextFormatting.GREEN + " or " + TextFormatting.YELLOW + "/orders"));
        }
        player.sendMessage(new TextComponentString(""));

        ScoreboardHelper.setupPlayerScoreboard(player);
        ScoreboardHelper.updatePlayerScoreboard(player, server.getTickCounter());
    }
}
