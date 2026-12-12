package com.dregoraauctions;

import com.dregoraauctions.commands.*;
import com.dregoraauctions.config.AuctionConfig;
import com.dregoraauctions.config.RankManager;
import com.dregoraauctions.config.ShopManager;
import com.dregoraauctions.duel.DuelEventHandler;
import com.dregoraauctions.events.PlayerJoinHandler;
import com.dregoraauctions.events.PlaytimeTracker;
import com.dregoraauctions.gui.SignInputHandler;
import com.dregoraauctions.util.ScoreboardHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;

@Mod(modid = AuctionHouseMod.MODID, name = AuctionHouseMod.NAME, version = AuctionHouseMod.VERSION, acceptableRemoteVersions = "*", acceptedMinecraftVersions = "[1.12.2]")
public class AuctionHouseMod {

    public static final String MODID = "auctionhouse";
    public static final String NAME = "Auction House & Gem Economy";
    public static final String VERSION = "2.0.0";

    @Mod.Instance(MODID)
    public static AuctionHouseMod instance;

    private static RankManager rankManager;
    private static ShopManager shopManager;
    private static PlaytimeTracker playtimeTracker;
    private static com.dregoraauctions.config.ScoreboardConfig scoreboardConfig;
    private static AuctionConfig auctionConfig;
    private static SignInputHandler signInputHandler;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        System.out.println("[AuctionHouse] Pre-initializing...");

        playtimeTracker = new PlaytimeTracker();
        MinecraftForge.EVENT_BUS.register(playtimeTracker);
        MinecraftForge.EVENT_BUS.register(new PlayerJoinHandler());
        MinecraftForge.EVENT_BUS.register(new com.dregoraauctions.events.PlayerKillHandler());
        MinecraftForge.EVENT_BUS.register(new com.dregoraauctions.events.TabListHandler());

        signInputHandler = new SignInputHandler();
        MinecraftForge.EVENT_BUS.register(signInputHandler);
        
        MinecraftForge.EVENT_BUS.register(new com.dregoraauctions.gui.InventorySyncFix());
        MinecraftForge.EVENT_BUS.register(new DuelEventHandler());
        MinecraftForge.EVENT_BUS.register(new com.dregoraauctions.features.TargetDummyManager());
        MinecraftForge.EVENT_BUS.register(new com.dregoraauctions.features.StarterKitManager());
    }

    @Mod.EventHandler
    public void onServerStarting(FMLServerStartingEvent event) {
        System.out.println("[AuctionHouse] Server starting — registering commands and loading configs...");

        rankManager = new RankManager();
        rankManager.init();

        shopManager = new ShopManager();
        shopManager.init();

        scoreboardConfig = new com.dregoraauctions.config.ScoreboardConfig();
        // Pass the actual world save directory — guaranteed non-null at FMLServerStartingEvent.
        scoreboardConfig.init(event.getServer().getWorld(0).getSaveHandler().getWorldDirectory());

        auctionConfig = new AuctionConfig();
        auctionConfig.init();

        event.registerServerCommand(new CommandBalance());
        event.registerServerCommand(new CommandBalTop());
        event.registerServerCommand(new CommandPay());
        event.registerServerCommand(new CommandAuction());
        event.registerServerCommand(new CommandShop());
        event.registerServerCommand(new CommandAdmin());
        event.registerServerCommand(new CommandOrders());
        event.registerServerCommand(new CommandSell());
        event.registerServerCommand(new CommandRelist());
        event.registerServerCommand(new CommandCollections());
        event.registerServerCommand(new CommandDuel());
        event.registerServerCommand(new CommandArena());
        event.registerServerCommand(new CommandDummy());

        ScoreboardHelper.initObjectives(event.getServer());

        System.out.println("[AuctionHouse] Ready!");
    }

    @Mod.EventHandler
    public void onServerStopping(FMLServerStoppingEvent event) {
        System.out.println("[AuctionHouse] Server stopping — saving data...");

    }

    public static RankManager getRankManager() {
        return rankManager;
    }

    public static ShopManager getShopManager() {
        return shopManager;
    }

    public static com.dregoraauctions.config.ScoreboardConfig getScoreboardConfig() {
        return scoreboardConfig;
    }

    public static AuctionConfig getAuctionConfig() {
        return auctionConfig;
    }
}
