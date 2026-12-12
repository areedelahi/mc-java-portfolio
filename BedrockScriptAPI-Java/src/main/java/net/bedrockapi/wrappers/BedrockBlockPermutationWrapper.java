package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockPermutationWrapper {

    public final net.minecraft.world.level.block.state.BlockState blockState;

    public BedrockBlockPermutationWrapper(net.minecraft.world.level.block.state.BlockState blockState) {
        this.blockState = blockState;
    }

    @HostAccess.Export
    public String localizationKey() {
        return this.blockState.getBlock().getDescriptionId();
    }

    @HostAccess.Export
    public boolean canBeDestroyedByLiquidSpread() {
        return canBeDestroyedByLiquidSpread(null);
    }

    @HostAccess.Export
    public boolean canBeDestroyedByLiquidSpread(Object liquidType) {
        return this.blockState.canBeReplaced();
    }

    @HostAccess.Export
    public boolean canContainLiquid() {
        return canContainLiquid(null);
    }

    @HostAccess.Export
    public boolean canContainLiquid(Object liquidType) {
        return this.blockState.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED);
    }

    @HostAccess.Export
    public String getAllStates() {
        throw new UnsupportedOperationException("BlockPermutation.getAllStates not implemented");
    }

    @HostAccess.Export
    public Object getItemStack() {
        return getItemStack(1.0);
    }

    @HostAccess.Export
    public Object getItemStack(double amount) {
        return new BedrockItemStackWrapper(new net.minecraft.world.item.ItemStack(this.blockState.getBlock().asItem(), (int)amount));
    }

    @HostAccess.Export
    public Object stateName() {
        throw new UnsupportedOperationException("BlockPermutation.stateName not implemented");
    }

    @HostAccess.Export
    public Object getTags() {
        return this.blockState.getBlock().builtInRegistryHolder().tags()
            .map(t -> t.location().toString())
            .toArray();
    }

    @HostAccess.Export
    public boolean hasTag(String tag) {
        net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> tagKey =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                net.minecraft.resources.Identifier.parse(tag));
        return this.blockState.is(tagKey);
    }

    @HostAccess.Export
    public boolean isLiquidBlocking() {
        return isLiquidBlocking(null);
    }

    @HostAccess.Export
    public boolean isLiquidBlocking(Object liquidType) {
        return this.blockState.isSolid();
    }

    @HostAccess.Export
    public boolean liquidSpreadCausesSpawn() {
        return liquidSpreadCausesSpawn(null);
    }

    @HostAccess.Export
    public boolean liquidSpreadCausesSpawn(Object liquidType) {
        return false;
    }

    @HostAccess.Export
    public Object blockName() {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this.blockState.getBlock()).toString();
    }

    @HostAccess.Export
    public Object name() {
        return blockName();
    }

    @HostAccess.Export
    public Object value() {
        throw new UnsupportedOperationException("Permutation not implemented");
    }
}
