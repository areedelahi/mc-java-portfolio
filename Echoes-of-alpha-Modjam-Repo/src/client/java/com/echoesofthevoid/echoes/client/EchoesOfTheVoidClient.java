package com.echoesofthevoid.echoes.client;

import com.echoesofthevoid.echoes.client.render.HerobrineRenderer;
import com.echoesofthevoid.echoes.entity.HerobrineEntity;
import com.echoesofthevoid.echoes.fluid.EchoesFluids;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

public class EchoesOfTheVoidClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(HerobrineEntity.TYPE, HerobrineRenderer::new);

        Material still = new Material(Identifier.fromNamespaceAndPath(
            "echoes_of_the_void", "block/alpha_water_still"), true);
        Material flowing = new Material(Identifier.fromNamespaceAndPath(
            "echoes_of_the_void", "block/alpha_water_flow"), true);
        FluidModel.Unbaked alphaWaterModel = new FluidModel.Unbaked(
            still, flowing, still, BlockTintSources.constant(0xFF3F5FBF));
        FluidRenderingRegistry.register(
            EchoesFluids.ALPHA_WATER, EchoesFluids.FLOWING_ALPHA_WATER, alphaWaterModel);
    }
}
