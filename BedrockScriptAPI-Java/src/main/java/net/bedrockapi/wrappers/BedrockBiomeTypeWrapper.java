package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBiomeTypeWrapper {

    public final net.minecraft.world.level.biome.Biome biome;

    public BedrockBiomeTypeWrapper(net.minecraft.world.level.biome.Biome biome) {
        this.biome = biome;
    }

    @HostAccess.Export
    public String id() {
        throw new UnsupportedOperationException("BiomeType.id not implemented");
    }

    @HostAccess.Export
    public Object getTags() {
        throw new UnsupportedOperationException("BiomeType.getTags not implemented");
    }

    @HostAccess.Export
    public boolean hasTags(Object tags) {
        throw new UnsupportedOperationException("BiomeType.hasTags not implemented");
    }
}
