package com.echoesofthevoid.echoes;

import com.echoesofthevoid.echoes.debug.DebugCommands;
import com.echoesofthevoid.echoes.debug.DebugLogging;
import com.echoesofthevoid.echoes.entity.HerobrineEntity;
import com.echoesofthevoid.echoes.fluid.EchoesFluids;
import com.echoesofthevoid.echoes.herobrine.HerobrineSightingScheduler;
import com.echoesofthevoid.echoes.worldgen.alpha.AlphaChunkGenerator;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EchoesOfTheVoid implements ModInitializer {
    public static final String MOD_ID = "echoes_of_the_void";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.CHUNK_GENERATOR,
            Identifier.fromNamespaceAndPath(MOD_ID, "alpha_generator"),
            AlphaChunkGenerator.CODEC);

        com.echoesofthevoid.echoes.registry.ModBlocks.initialize();
        com.echoesofthevoid.echoes.registry.ModCreativeTabs.initialize();
        com.echoesofthevoid.echoes.block.EchoesBlocks.register();
        EchoesFluids.register();
        com.echoesofthevoid.echoes.item.EchoesItems.register();

        HerobrineEntity.register();

        HerobrineSightingScheduler.register();
        com.echoesofthevoid.echoes.block.AlphaPortalActivator.register();
        CommandRegistrationCallback.EVENT.register(DebugCommands::register);

        DebugLogging.info("Mod initialized: Alpha Era, Herobrine sightings, and Alpha water registered.");
    }
}
