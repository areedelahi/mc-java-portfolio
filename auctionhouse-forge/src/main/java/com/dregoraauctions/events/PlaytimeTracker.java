package com.dregoraauctions.events;

import com.dregoraauctions.AuctionHouseMod;
import com.dregoraauctions.config.RankManager;
import com.dregoraauctions.data.AuctionData;
import com.dregoraauctions.data.CurrencyData;
import com.dregoraauctions.data.OrderData;
import com.dregoraauctions.data.PlaytimeData;
import com.dregoraauctions.gui.GuiManager;
import com.dregoraauctions.util.ScoreboardHelper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.event.CommandEvent;

import java.util.Map;
import java.util.UUID;

public class PlaytimeTracker {

    private static final int GEM_CHECK_INTERVAL = 1200;

    private static final int EXPIRY_CHECK_INTERVAL = 6000;

    private int gemTickCounter = 0;
    private int expiryTickCounter = 0;

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player.world.isRemote)
            return;
        if (!(event.player instanceof EntityPlayerMP))
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.player;
        MinecraftServer server = player.getServer();
        if (server == null)
            return;

        PlaytimeData playtimeData = PlaytimeData.get(server.getWorld(0));
        playtimeData.onLogin(player.getUniqueID(), server.getTickCounter());
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.player.world.isRemote)
            return;
        if (!(event.player instanceof EntityPlayerMP))
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.player;
        MinecraftServer server = player.getServer();
        if (server == null)
            return;

        PlaytimeData playtimeData = PlaytimeData.get(server.getWorld(0));
        playtimeData.onLogout(player.getUniqueID(), server.getTickCounter());

        GuiManager.closeGui(player);

        ScoreboardHelper.cleanupPlayer(player);
    }

    @SubscribeEvent
    public void onCommand(CommandEvent event) {
        String name = event.getCommand().getName().toLowerCase();

        boolean isOurCommand = name.equals("ah") || name.equals("orders") || name.equals("shop") ||
                name.equals("pay") || name.equals("balance") || name.equals("ahadmin");

        if (isOurCommand) {

            if (event.getParameters().length == 0) {
                event.setCanceled(true);
                try {
                    MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
                    if (server != null) {
                        event.getCommand().execute(server, event.getSender(), event.getParameters());
                    }
                } catch (Exception e) {

                }
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;

        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null)
            return;

        gemTickCounter++;
        expiryTickCounter++;

        if (gemTickCounter % 20 == 0) {
            for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
                ScoreboardHelper.updatePlayerScoreboard(player, server.getTickCounter());
            }
        }

        if (gemTickCounter >= GEM_CHECK_INTERVAL) {
            gemTickCounter = 0;
            processGemAwards(server);
        }

        if (expiryTickCounter >= EXPIRY_CHECK_INTERVAL) {
            expiryTickCounter = 0;
            processExpiredListings(server);
        }
    }

    private void processGemAwards(MinecraftServer server) {
        PlaytimeData playtimeData = PlaytimeData.get(server.getWorld(0));
        CurrencyData currencyData = CurrencyData.get(server.getWorld(0));
        RankManager rankManager = AuctionHouseMod.getRankManager();

        Map<UUID, Integer> awards = playtimeData.processGemAwards(
                server.getTickCounter(), server, rankManager, currencyData);

        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {

            if (awards.containsKey(player.getUniqueID())) {
                int amount = awards.get(player.getUniqueID());
                player.sendMessage(new TextComponentString(
                        TextFormatting.AQUA + "\u2666 " + TextFormatting.GREEN + "You earned "
                                + TextFormatting.AQUA + amount + " gem"
                                + (amount != 1 ? "s" : "")
                                + TextFormatting.GREEN + " for playing!"));
            }

            ScoreboardHelper.updatePlayerScoreboard(player, server.getTickCounter());
        }
    }

    private void processExpiredListings(MinecraftServer server) {
        AuctionData auctionData = AuctionData.get(server.getWorld(0));
        auctionData.processExpired();

        CurrencyData currencyData = CurrencyData.get(server.getWorld(0));
        OrderData orderData = OrderData.get(server.getWorld(0));
        orderData.processExpiredOrders(currencyData);
    }
}
