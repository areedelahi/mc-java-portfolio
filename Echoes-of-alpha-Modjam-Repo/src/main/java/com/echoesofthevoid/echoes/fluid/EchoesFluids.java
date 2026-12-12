package com.echoesofthevoid.echoes.fluid;

import com.echoesofthevoid.echoes.EchoesOfTheVoid;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.WaterFluid;

public final class EchoesFluids {
    public static FlowingFluid ALPHA_WATER;
    public static FlowingFluid FLOWING_ALPHA_WATER;
    public static Block ALPHA_WATER_BLOCK;
    public static Item ALPHA_WATER_BUCKET;

    private EchoesFluids() {}

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(EchoesOfTheVoid.MOD_ID, name);
    }

    private static <T> T register(net.minecraft.core.Registry<T> registry, String name, T value) {
        return Registry.register(registry, id(name), value);
    }

    public static void register() {
        ALPHA_WATER = new AlphaWater.Source();
        FLOWING_ALPHA_WATER = new AlphaWater.Flowing();
        Registry.register(BuiltInRegistries.FLUID, id("alpha_water"), ALPHA_WATER);
        Registry.register(BuiltInRegistries.FLUID, id("flowing_alpha_water"), FLOWING_ALPHA_WATER);
        ALPHA_WATER_BLOCK = register(BuiltInRegistries.BLOCK, "alpha_water",
            new LiquidBlock(ALPHA_WATER, BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).setId(
                ResourceKey.create(Registries.BLOCK, id("alpha_water")))));
        ALPHA_WATER_BUCKET = register(BuiltInRegistries.ITEM, "alpha_water_bucket",
            new BucketItem(ALPHA_WATER, new Item.Properties().stacksTo(1).setId(
                ResourceKey.create(Registries.ITEM, id("alpha_water_bucket")))));
        EchoesOfTheVoid.LOGGER.info("Registered custom Alpha water fluid and bucket.");
    }

    private abstract static class AlphaWater extends WaterFluid {
        @Override public Fluid getSource() { return ALPHA_WATER; }
        @Override public Fluid getFlowing() { return FLOWING_ALPHA_WATER; }
        @Override public Item getBucket() { return ALPHA_WATER_BUCKET; }
        @Override public boolean isSame(Fluid fluid) { return fluid == ALPHA_WATER || fluid == FLOWING_ALPHA_WATER; }
        @Override public net.minecraft.world.level.block.state.BlockState createLegacyBlock(
                net.minecraft.world.level.material.FluidState state) {
            return ALPHA_WATER_BLOCK.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
        }

        public static final class Source extends AlphaWater {
            @Override public int getAmount(net.minecraft.world.level.material.FluidState state) { return 8; }
            @Override public boolean isSource(net.minecraft.world.level.material.FluidState state) { return true; }
        }

        public static final class Flowing extends AlphaWater {
            @Override protected void createFluidStateDefinition(
                    net.minecraft.world.level.block.state.StateDefinition.Builder<Fluid, net.minecraft.world.level.material.FluidState> builder) {
                builder.add(FALLING, LEVEL);
            }
            @Override public int getAmount(net.minecraft.world.level.material.FluidState state) {
                return state.getValue(LEVEL);
            }
            @Override public boolean isSource(net.minecraft.world.level.material.FluidState state) { return false; }
        }
    }
}