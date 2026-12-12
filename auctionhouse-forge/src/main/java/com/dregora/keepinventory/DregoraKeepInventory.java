package com.dregora.keepinventory;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = DregoraKeepInventory.MODID, name = DregoraKeepInventory.NAME, version = DregoraKeepInventory.VERSION, acceptableRemoteVersions = "*")
public class DregoraKeepInventory {
    public static final String MODID = "dregorakeepinventory";
    public static final String NAME = "Dregora KeepInventory";
    public static final String VERSION = "1.0.0";

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // Pre-initialization logic
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new DeathEventHandler());
    }
}
