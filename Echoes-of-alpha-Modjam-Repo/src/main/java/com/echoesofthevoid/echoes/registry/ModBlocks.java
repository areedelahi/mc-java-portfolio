package com.echoesofthevoid.echoes.registry;

import com.echoesofthevoid.echoes.EchoesOfTheVoid;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

public class ModBlocks {

    public static final Block LEGACY_GRASS = register("legacy_grass", BlockBehaviour.Properties.of().instabreak().noTerrainParticles().sound(SoundType.EMPTY));
    public static final Block LEGACY_DIRT = register("legacy_dirt", BlockBehaviour.Properties.of().instabreak().noTerrainParticles().sound(SoundType.EMPTY));
    public static final Block LEGACY_STONE = register("legacy_stone", BlockBehaviour.Properties.of().instabreak().noTerrainParticles().sound(SoundType.EMPTY));

    public static final Block LEGACY_ALPHA_GRASS = register("legacy_alpha_grass", BlockBehaviour.Properties.of().destroyTime(0.6f).sound(SoundType.GRASS));
    public static final Block LEGACY_ALPHA_LEAVES = register("legacy_alpha_leaves", BlockBehaviour.Properties.of().destroyTime(0.2f).sound(SoundType.GRASS).noOcclusion());
    public static final Block LEGACY_ALPHA_LOG = registerLog("legacy_alpha_log", BlockBehaviour.Properties.of().destroyTime(2.0f).sound(SoundType.WOOD));
    public static final Block LEGACY_COBBLESTONE = register("legacy_cobblestone", BlockBehaviour.Properties.of().destroyTime(2.0f).sound(SoundType.STONE));
    public static final Block LEGACY_GRAVEL = register("legacy_gravel", BlockBehaviour.Properties.of().destroyTime(0.6f).sound(SoundType.GRAVEL));

    private static Block registerLog(String name, BlockBehaviour.Properties properties) {
        Identifier id = Identifier.fromNamespaceAndPath(EchoesOfTheVoid.MOD_ID, name);
        net.minecraft.resources.ResourceKey<Block> blockKey = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id);
        Block block = new net.minecraft.world.level.block.RotatedPillarBlock(properties.setId(blockKey));
        Registry.register(BuiltInRegistries.BLOCK, id, block);

        net.minecraft.resources.ResourceKey<Item> itemKey = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id);
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties().setId(itemKey)));
        return block;
    }

    private static Block register(String name, BlockBehaviour.Properties properties) {
        Identifier id = Identifier.fromNamespaceAndPath(EchoesOfTheVoid.MOD_ID, name);
        net.minecraft.resources.ResourceKey<Block> blockKey = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id);
        Block block = new Block(properties.setId(blockKey));
        Registry.register(BuiltInRegistries.BLOCK, id, block);

        net.minecraft.resources.ResourceKey<Item> itemKey = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id);
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties().setId(itemKey)));
        return block;
    }

    public static void initialize() {

    }
}
