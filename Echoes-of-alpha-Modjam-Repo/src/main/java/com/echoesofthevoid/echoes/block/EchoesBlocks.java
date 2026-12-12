package com.echoesofthevoid.echoes.block;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.HashMap;
import java.util.Map;

public class EchoesBlocks {

    public static final Map<Block, Block> ALPHA_BLOCK_MAP = new HashMap<>();

    public static Block ALPHA_CRAFTING_TABLE;
    public static Block ALPHA_PORTAL;

    public static Block ALPHA_PORTAL_FRAME;
    public static Block ALPHA_FURNACE;

    private static Block.Properties copy(String name, Block block) {
        return BlockBehaviour.Properties.ofFullCopy(block).setId(
            ResourceKey.create(
                net.minecraft.core.registries.Registries.BLOCK,
                Identifier.fromNamespaceAndPath("echoes_of_the_void", name)
            )
        );
    }

    private static void registerAlpha(String name, Block vanillaBlock, Block customInstance) {
        Identifier id = Identifier.fromNamespaceAndPath("echoes_of_the_void", name);
        Registry.register(BuiltInRegistries.BLOCK, id, customInstance);
        ALPHA_BLOCK_MAP.put(vanillaBlock, customInstance);
    }

    private static void registerAlpha(String name, Block vanillaBlock) {
        registerAlpha(name, vanillaBlock, new Block(copy(name, vanillaBlock)));
    }

    public static void register() {
        ALPHA_PORTAL = new AlphaPortalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_PORTAL).setId(
            ResourceKey.create(
                net.minecraft.core.registries.Registries.BLOCK,
                Identifier.fromNamespaceAndPath("echoes_of_the_void", "alpha_portal")
            )
        ));
        Registry.register(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath("echoes_of_the_void", "alpha_portal"), ALPHA_PORTAL);

        registerAlpha("grass_block", Blocks.GRASS_BLOCK, new GrassBlock(copy("grass_block", Blocks.GRASS_BLOCK)));
        registerAlpha("dirt", Blocks.DIRT);
        registerAlpha("stone", Blocks.STONE);
        registerAlpha("cobblestone", Blocks.COBBLESTONE);
        registerAlpha("sand", Blocks.SAND, new Block(copy("sand", Blocks.SAND)));
        registerAlpha("gravel", Blocks.GRAVEL, new Block(copy("gravel", Blocks.GRAVEL)));
        registerAlpha("oak_log", Blocks.OAK_LOG, new RotatedPillarBlock(copy("oak_log", Blocks.OAK_LOG)));
        registerAlpha("oak_leaves", Blocks.OAK_LEAVES, new Block(copy("oak_leaves", Blocks.OAK_LEAVES)));

        registerAlpha("coal_ore", Blocks.COAL_ORE, new DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(0, 2), copy("coal_ore", Blocks.COAL_ORE)));
        registerAlpha("iron_ore", Blocks.IRON_ORE);
        registerAlpha("gold_ore", Blocks.GOLD_ORE);
        registerAlpha("diamond_ore", Blocks.DIAMOND_ORE, new DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(3, 7), copy("diamond_ore", Blocks.DIAMOND_ORE)));
        registerAlpha("redstone_ore", Blocks.REDSTONE_ORE, new RedStoneOreBlock(copy("redstone_ore", Blocks.REDSTONE_ORE)));
        registerAlpha("lapis_ore", Blocks.LAPIS_ORE, new DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(2, 5), copy("lapis_ore", Blocks.LAPIS_ORE)));

        registerAlpha("oak_planks", Blocks.OAK_PLANKS);
        registerAlpha("glass", Blocks.GLASS, new TransparentBlock(copy("glass", Blocks.GLASS)));
        registerAlpha("bricks", Blocks.BRICKS);
        registerAlpha("bookshelf", Blocks.BOOKSHELF);
        registerAlpha("mossy_cobblestone", Blocks.MOSSY_COBBLESTONE);
        registerAlpha("obsidian", Blocks.OBSIDIAN);
        registerAlpha("iron_block", Blocks.IRON_BLOCK);
        registerAlpha("gold_block", Blocks.GOLD_BLOCK);
        registerAlpha("diamond_block", Blocks.DIAMOND_BLOCK);

        ALPHA_CRAFTING_TABLE = new net.minecraft.world.level.block.CraftingTableBlock(copy("crafting_table", Blocks.CRAFTING_TABLE));
        registerAlpha("crafting_table", Blocks.CRAFTING_TABLE, ALPHA_CRAFTING_TABLE);

        ALPHA_FURNACE = new FurnaceBlock(copy("furnace", Blocks.FURNACE));
        registerAlpha("furnace", Blocks.FURNACE, ALPHA_FURNACE);

        registerAlpha("bedrock", Blocks.BEDROCK);
        registerAlpha("cactus", Blocks.CACTUS, new CactusBlock(copy("cactus", Blocks.CACTUS)));
        registerAlpha("sugar_cane", Blocks.SUGAR_CANE, new SugarCaneBlock(copy("sugar_cane", Blocks.SUGAR_CANE)));
        registerAlpha("snow", Blocks.SNOW, new SnowLayerBlock(copy("snow", Blocks.SNOW)));
        registerAlpha("ice", Blocks.ICE, new IceBlock(copy("ice", Blocks.ICE)));
        registerAlpha("clay", Blocks.CLAY);
        registerAlpha("torch", Blocks.TORCH, new TorchBlock(net.minecraft.core.particles.ParticleTypes.FLAME, copy("torch", Blocks.TORCH)));
        registerAlpha("ladder", Blocks.LADDER, new LadderBlock(copy("ladder", Blocks.LADDER)));
        registerAlpha("tnt", Blocks.TNT, new TntBlock(copy("tnt", Blocks.TNT)));
        registerAlpha("dispenser", Blocks.DISPENSER, new DispenserBlock(copy("dispenser", Blocks.DISPENSER)));
    }
}
