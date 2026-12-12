package com.areedelahi.modwhitelist;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import org.apache.logging.log4j.Logger;

@Mod(modid = ModWhitelist.MODID, name = ModWhitelist.NAME, version = ModWhitelist.VERSION, acceptableRemoteVersions = "*")
public class ModWhitelist {

    public static final String MODID = "modwhitelist";
    public static final String NAME = "Mod Whitelist Validator";
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static ModWhitelist instance;

    private static Logger logger;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        WhitelistConfig.init(event.getModConfigurationDirectory());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new PlayerJoinHandler());
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        // Nothing for now
    }

    @Mod.EventHandler
    public void serverLoad(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandWhitelist());
    }

    public static Logger getLogger() {
        return logger;
    }
}
