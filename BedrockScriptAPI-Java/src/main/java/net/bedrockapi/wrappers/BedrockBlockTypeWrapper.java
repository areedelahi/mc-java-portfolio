package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockTypeWrapper {

    public final net.minecraft.world.level.block.Block block;

    public BedrockBlockTypeWrapper(net.minecraft.world.level.block.Block block) {
        this.block = block;
    }

    @HostAccess.Export
    public String id() {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this.block).toString();
    }

    @HostAccess.Export
    public String localizationKey() {
        throw new UnsupportedOperationException("BlockType.localizationKey not implemented");
    }
}
