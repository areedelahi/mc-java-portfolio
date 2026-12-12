package com.echoesofthevoid.echoes.item;

import com.echoesofthevoid.echoes.block.EchoesBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.Map;

public class EchoesItems {

    public static final Map<Item, Item> ALPHA_ITEM_MAP = new HashMap<>();

    public static Item ALPHA_RAW_PORK, ALPHA_COOKED_PORK;
    public static Item ALPHA_RAW_FISH, ALPHA_COOKED_FISH;
    public static Item ALPHA_APPLE;

    public static Item ALPHA_IRON_INGOT, ALPHA_GOLD_INGOT, ALPHA_CLAY_BALL, ALPHA_BRICK;

    public static Item ALPHA_WOODEN_PICKAXE, ALPHA_WOODEN_AXE, ALPHA_WOODEN_SHOVEL, ALPHA_WOODEN_SWORD;
    public static Item ALPHA_STONE_PICKAXE, ALPHA_STONE_AXE, ALPHA_STONE_SHOVEL, ALPHA_STONE_SWORD;
    public static Item ALPHA_IRON_PICKAXE, ALPHA_IRON_AXE, ALPHA_IRON_SHOVEL, ALPHA_IRON_SWORD;
    public static Item ALPHA_GOLD_PICKAXE, ALPHA_GOLD_AXE, ALPHA_GOLD_SHOVEL, ALPHA_GOLD_SWORD;
    public static Item ALPHA_DIAMOND_PICKAXE, ALPHA_DIAMOND_AXE, ALPHA_DIAMOND_SHOVEL, ALPHA_DIAMOND_SWORD;

    private static Item reg(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM,
            Identifier.fromNamespaceAndPath("echoes_of_the_void", name), item);
    }

    private static Item.Properties p(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("echoes_of_the_void", name)));
    }

    private static FoodProperties food(int nutrition, float sat) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(sat).build();
    }

    private static Item pickaxe(String name, ToolMaterial mat) {
        Item.Properties props = mat.applyToolProperties(p(name), BlockTags.MINEABLE_WITH_PICKAXE,
            mat.speed(), mat.attackDamageBonus(), -2.8f);
        return new Item(props);
    }

    private static Item sword(String name, ToolMaterial mat) {
        Item.Properties props = mat.applySwordProperties(p(name),
            mat.attackDamageBonus() + 3.0f, -2.4f);
        return new Item(props);
    }

    public static void register() {

        for (Map.Entry<Block, Block> entry : EchoesBlocks.ALPHA_BLOCK_MAP.entrySet()) {
            Block alphaBlock = entry.getValue();
            Identifier id = BuiltInRegistries.BLOCK.getKey(alphaBlock);
            Item item = new BlockItem(alphaBlock, p(id.getPath()));
            Registry.register(BuiltInRegistries.ITEM, id, item);
            ALPHA_ITEM_MAP.put(entry.getKey().asItem(), item);
        }

        ALPHA_RAW_PORK      = reg("alpha_raw_pork",      new Item(p("alpha_raw_pork").food(food(3, 0.3f))));
        ALPHA_COOKED_PORK   = reg("alpha_cooked_pork",   new Item(p("alpha_cooked_pork").food(food(8, 0.8f))));
        ALPHA_RAW_FISH      = reg("alpha_raw_fish",      new Item(p("alpha_raw_fish").food(food(2, 0.1f))));
        ALPHA_COOKED_FISH   = reg("alpha_cooked_fish",   new Item(p("alpha_cooked_fish").food(food(5, 0.6f))));
        ALPHA_APPLE         = reg("alpha_apple",         new Item(p("alpha_apple").food(food(4, 0.3f))));

        ALPHA_IRON_INGOT = reg("alpha_iron_ingot", new Item(p("alpha_iron_ingot")));
        ALPHA_GOLD_INGOT = reg("alpha_gold_ingot", new Item(p("alpha_gold_ingot")));
        ALPHA_CLAY_BALL  = reg("alpha_clay_ball",  new Item(p("alpha_clay_ball")));
        ALPHA_BRICK      = reg("alpha_brick",      new Item(p("alpha_brick")));

        ALPHA_WOODEN_PICKAXE = reg("alpha_wooden_pickaxe", pickaxe("alpha_wooden_pickaxe", ToolMaterial.WOOD));
        ALPHA_WOODEN_AXE     = reg("alpha_wooden_axe",     new AxeItem(ToolMaterial.WOOD, 7.0f, -3.2f, p("alpha_wooden_axe")));
        ALPHA_WOODEN_SHOVEL  = reg("alpha_wooden_shovel",  new ShovelItem(ToolMaterial.WOOD, 1.5f, -3.0f, p("alpha_wooden_shovel")));
        ALPHA_WOODEN_SWORD   = reg("alpha_wooden_sword",   sword("alpha_wooden_sword", ToolMaterial.WOOD));

        ALPHA_STONE_PICKAXE  = reg("alpha_stone_pickaxe",  pickaxe("alpha_stone_pickaxe",  ToolMaterial.STONE));
        ALPHA_STONE_AXE      = reg("alpha_stone_axe",      new AxeItem(ToolMaterial.STONE,  9.0f, -3.2f, p("alpha_stone_axe")));
        ALPHA_STONE_SHOVEL   = reg("alpha_stone_shovel",   new ShovelItem(ToolMaterial.STONE, 1.5f, -3.0f, p("alpha_stone_shovel")));
        ALPHA_STONE_SWORD    = reg("alpha_stone_sword",    sword("alpha_stone_sword",  ToolMaterial.STONE));

        ALPHA_IRON_PICKAXE   = reg("alpha_iron_pickaxe",   pickaxe("alpha_iron_pickaxe",   ToolMaterial.IRON));
        ALPHA_IRON_AXE       = reg("alpha_iron_axe",       new AxeItem(ToolMaterial.IRON,   9.0f, -3.1f, p("alpha_iron_axe")));
        ALPHA_IRON_SHOVEL    = reg("alpha_iron_shovel",    new ShovelItem(ToolMaterial.IRON,  1.5f, -3.0f, p("alpha_iron_shovel")));
        ALPHA_IRON_SWORD     = reg("alpha_iron_sword",     sword("alpha_iron_sword",   ToolMaterial.IRON));

        ALPHA_GOLD_PICKAXE   = reg("alpha_gold_pickaxe",   pickaxe("alpha_gold_pickaxe",   ToolMaterial.GOLD));
        ALPHA_GOLD_AXE       = reg("alpha_gold_axe",       new AxeItem(ToolMaterial.GOLD,   7.0f, -3.0f, p("alpha_gold_axe")));
        ALPHA_GOLD_SHOVEL    = reg("alpha_gold_shovel",    new ShovelItem(ToolMaterial.GOLD,  1.5f, -3.0f, p("alpha_gold_shovel")));
        ALPHA_GOLD_SWORD     = reg("alpha_gold_sword",     sword("alpha_gold_sword",   ToolMaterial.GOLD));

        ALPHA_DIAMOND_PICKAXE = reg("alpha_diamond_pickaxe", pickaxe("alpha_diamond_pickaxe", ToolMaterial.DIAMOND));
        ALPHA_DIAMOND_AXE     = reg("alpha_diamond_axe",     new AxeItem(ToolMaterial.DIAMOND, 9.0f, -3.0f, p("alpha_diamond_axe")));
        ALPHA_DIAMOND_SHOVEL  = reg("alpha_diamond_shovel",  new ShovelItem(ToolMaterial.DIAMOND, 1.5f, -3.0f, p("alpha_diamond_shovel")));
        ALPHA_DIAMOND_SWORD   = reg("alpha_diamond_sword",   sword("alpha_diamond_sword", ToolMaterial.DIAMOND));

        mapToolSet(Items.WOODEN_PICKAXE, Items.WOODEN_AXE, Items.WOODEN_SHOVEL, Items.WOODEN_SWORD,
            ALPHA_WOODEN_PICKAXE, ALPHA_WOODEN_AXE, ALPHA_WOODEN_SHOVEL, ALPHA_WOODEN_SWORD);
        mapToolSet(Items.STONE_PICKAXE, Items.STONE_AXE, Items.STONE_SHOVEL, Items.STONE_SWORD,
            ALPHA_STONE_PICKAXE, ALPHA_STONE_AXE, ALPHA_STONE_SHOVEL, ALPHA_STONE_SWORD);
        mapToolSet(Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_SWORD,
            ALPHA_IRON_PICKAXE, ALPHA_IRON_AXE, ALPHA_IRON_SHOVEL, ALPHA_IRON_SWORD);
        mapToolSet(Items.GOLDEN_PICKAXE, Items.GOLDEN_AXE, Items.GOLDEN_SHOVEL, Items.GOLDEN_SWORD,
            ALPHA_GOLD_PICKAXE, ALPHA_GOLD_AXE, ALPHA_GOLD_SHOVEL, ALPHA_GOLD_SWORD);
        mapToolSet(Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_SWORD,
            ALPHA_DIAMOND_PICKAXE, ALPHA_DIAMOND_AXE, ALPHA_DIAMOND_SHOVEL, ALPHA_DIAMOND_SWORD);

        mapBlockResult(Items.OAK_LOG, EchoesBlocks.ALPHA_BLOCK_MAP.get(net.minecraft.world.level.block.Blocks.OAK_LOG));
        mapBlockResult(Items.OAK_PLANKS, EchoesBlocks.ALPHA_BLOCK_MAP.get(net.minecraft.world.level.block.Blocks.OAK_PLANKS));
        mapBlockResult(Items.CRAFTING_TABLE, EchoesBlocks.ALPHA_CRAFTING_TABLE);
        mapBlockResult(Items.FURNACE, EchoesBlocks.ALPHA_FURNACE);
        mapBlockResult(Items.GLASS, EchoesBlocks.ALPHA_BLOCK_MAP.get(net.minecraft.world.level.block.Blocks.GLASS));
        mapBlockResult(Items.BRICKS, EchoesBlocks.ALPHA_BLOCK_MAP.get(net.minecraft.world.level.block.Blocks.BRICKS));
        mapBlockResult(Items.BOOKSHELF, EchoesBlocks.ALPHA_BLOCK_MAP.get(net.minecraft.world.level.block.Blocks.BOOKSHELF));
        mapBlockResult(Items.IRON_BLOCK, EchoesBlocks.ALPHA_BLOCK_MAP.get(net.minecraft.world.level.block.Blocks.IRON_BLOCK));
        mapBlockResult(Items.GOLD_BLOCK, EchoesBlocks.ALPHA_BLOCK_MAP.get(net.minecraft.world.level.block.Blocks.GOLD_BLOCK));
        mapBlockResult(Items.DIAMOND_BLOCK, EchoesBlocks.ALPHA_BLOCK_MAP.get(net.minecraft.world.level.block.Blocks.DIAMOND_BLOCK));
    }

    private static void mapToolSet(Item vanillaPickaxe, Item vanillaAxe, Item vanillaShovel, Item vanillaSword,
                                   Item alphaPickaxe, Item alphaAxe, Item alphaShovel, Item alphaSword) {
        ALPHA_ITEM_MAP.put(vanillaPickaxe, alphaPickaxe);
        ALPHA_ITEM_MAP.put(vanillaAxe, alphaAxe);
        ALPHA_ITEM_MAP.put(vanillaShovel, alphaShovel);
        ALPHA_ITEM_MAP.put(vanillaSword, alphaSword);
    }

    private static void mapBlockResult(Item vanillaItem, Block alphaBlock) {
        if (alphaBlock != null) {
            ALPHA_ITEM_MAP.put(vanillaItem, alphaBlock.asItem());
        }
    }

    public static boolean hasAlphaItem(Identifier alphaId) {
        return BuiltInRegistries.ITEM.containsKey(alphaId);
    }
}
