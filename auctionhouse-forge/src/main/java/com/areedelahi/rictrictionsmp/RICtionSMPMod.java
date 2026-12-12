/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.common.Mod$EventHandler
 *  net.minecraftforge.fml.common.Mod$Instance
 *  net.minecraftforge.fml.common.event.FMLInitializationEvent
 *  net.minecraftforge.fml.common.event.FMLPostInitializationEvent
 *  net.minecraftforge.fml.common.event.FMLPreInitializationEvent
 *  net.minecraftforge.fml.common.event.FMLServerStartingEvent
 *  net.minecraftforge.fml.common.event.FMLServerStoppingEvent
 *  org.apache.logging.log4j.Logger
 */
package com.areedelahi.rictrictionsmp;


import com.areedelahi.rictrictionsmp.autocrafter.AutoCrafterModule;
import com.areedelahi.rictrictionsmp.combat.CombatLogModule;
import com.areedelahi.rictrictionsmp.config.ConfigManager;
import com.areedelahi.rictrictionsmp.deathprotection.DeathProtectionModule;
import com.areedelahi.rictrictionsmp.fasthopper.FastHopperModule;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import org.apache.logging.log4j.Logger;

@Mod(modid="rictrictionsmp", name="3RICtionSMP", version="1.0", acceptableRemoteVersions="*")
public class RICtionSMPMod {
    public static final String MODID = "rictrictionsmp";
    public static final String NAME = "3RICtionSMP";
    public static final String VERSION = "1.0";
    @Mod.Instance(value="rictrictionsmp")
    public static RICtionSMPMod INSTANCE;
    private static Logger logger;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        ConfigManager.init(event.getModConfigurationDirectory());
        AutoCrafterModule.preInit();
        MinecraftForge.EVENT_BUS.register(AutoCrafterModule.INSTANCE);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        AutoCrafterModule.init(event);
        MinecraftForge.EVENT_BUS.register((Object)DeathProtectionModule.INSTANCE);
        MinecraftForge.EVENT_BUS.register((Object)CombatLogModule.INSTANCE);
        MinecraftForge.EVENT_BUS.register((Object)FastHopperModule.INSTANCE);

    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        AutoCrafterModule.postInit();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {

        AutoCrafterModule.serverStarting(event);
    }

    @Mod.EventHandler
    public void serverStopping(FMLServerStoppingEvent event) {

        ConfigManager.saveAll();
    }

    public static Logger getLogger() {
        return logger;
    }
}

