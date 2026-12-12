package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockWrapper {

    public final net.minecraft.world.level.block.state.BlockState blockState;
    public final net.minecraft.core.BlockPos pos;
    public final net.minecraft.server.level.ServerLevel level;

    public BedrockBlockWrapper(net.minecraft.world.level.block.state.BlockState blockState, net.minecraft.core.BlockPos pos, net.minecraft.server.level.ServerLevel level) {
        this.blockState = blockState;
        this.pos = pos;
        this.level = level;
    }

    @HostAccess.Export
    public Object dimension() {
        return new BedrockDimensionWrapper(this.level);
    }

    @HostAccess.Export
    public boolean isAir() {
        return this.blockState.isAir();
    }

    @HostAccess.Export
    public boolean isLiquid() {
        return !this.blockState.getFluidState().isEmpty();
    }

    @HostAccess.Export
    public boolean isValid() {
        return this.level.isInWorldBounds(this.pos);
    }

    @HostAccess.Export
    public boolean isWaterlogged() {
        return this.blockState.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED)
            && this.blockState.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED);
    }

    @HostAccess.Export
    public String localizationKey() {
        return this.blockState.getBlock().getDescriptionId();
    }

    @HostAccess.Export
    public Object location() {
        return new BedrockVector3Wrapper(this.pos.getX(), this.pos.getY(), this.pos.getZ());
    }

    @HostAccess.Export
    public Object permutation() {
        return new BedrockBlockPermutationWrapper(this.blockState);
    }

    @HostAccess.Export
    public String typeId() {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this.blockState.getBlock()).toString();
    }

    @HostAccess.Export
    public double x() {
        return this.pos.getX();
    }

    @HostAccess.Export
    public double y() {
        return this.pos.getY();
    }

    @HostAccess.Export
    public double z() {
        return this.pos.getZ();
    }

    @HostAccess.Export
    public Object above() {
        return above(1.0);
    }

    @HostAccess.Export
    public Object above(double steps) {
        int s = (int)(steps <= 0 ? 1 : steps);
        return new BedrockBlockWrapper(this.level.getBlockState(this.pos.above(s)), this.pos.above(s), this.level);
    }

    @HostAccess.Export
    public Object below() {
        return below(1.0);
    }

    @HostAccess.Export
    public Object below(double steps) {
        int s = (int)(steps <= 0 ? 1 : steps);
        return new BedrockBlockWrapper(this.level.getBlockState(this.pos.below(s)), this.pos.below(s), this.level);
    }

    @HostAccess.Export
    public Object bottomCenter() {
        net.minecraft.world.phys.Vec3 v = net.minecraft.world.phys.Vec3.atBottomCenterOf(this.pos);
        return new BedrockVector3Wrapper(v.x, v.y, v.z);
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
    public Object center() {
        net.minecraft.world.phys.Vec3 v = net.minecraft.world.phys.Vec3.atCenterOf(this.pos);
        return new BedrockVector3Wrapper(v.x, v.y, v.z);
    }

    @HostAccess.Export
    public Object east() {
        return east(1.0);
    }

    @HostAccess.Export
    public Object east(double steps) {
        int s = (int)(steps <= 0 ? 1 : steps);
        return new BedrockBlockWrapper(this.level.getBlockState(this.pos.east(s)), this.pos.east(s), this.level);
    }

    @HostAccess.Export
    public Object getComponents() {
        return new Object[0];
    }

    @HostAccess.Export
    public Object getItemStack() {
        return getItemStack(1.0, false);
    }

    @HostAccess.Export
    public Object getItemStack(double amount) {
        return getItemStack(amount, false);
    }

    @HostAccess.Export
    public Object getItemStack(double amount, boolean withData) {
        return new BedrockItemStackWrapper(new net.minecraft.world.item.ItemStack(this.blockState.getBlock().asItem(), (int)amount));
    }

    @HostAccess.Export
    public double getLightLevel() {
        return this.level.getMaxLocalRawBrightness(this.pos);
    }

    @HostAccess.Export
    public Object getRedstonePower() {
        return (double) this.level.getBestNeighborSignal(this.pos);
    }

    @HostAccess.Export
    public double getSkyLightLevel() {
        return this.level.getBrightness(net.minecraft.world.level.LightLayer.SKY, this.pos);
    }

    @HostAccess.Export
    public Object getTags() {
        return this.blockState.getBlock().builtInRegistryHolder().tags()
            .map(t -> t.location().toString())
            .toArray();
    }

    @HostAccess.Export
    public boolean hasComponent(String componentId) {
        return false;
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
    public boolean liquidCanFlowFromDirection(Object liquidType, Object flowDirection) {
        return false;
    }

    @HostAccess.Export
    public boolean liquidSpreadCausesSpawn() {
        return false;
    }

    @HostAccess.Export
    public boolean liquidSpreadCausesSpawn(Object liquidType) {
        return false;
    }

    @HostAccess.Export
    public boolean matches(String blockName) {
        return matches(blockName, null);
    }

    @HostAccess.Export
    public boolean matches(String blockName, Object states) {
        return typeId().equals(blockName);
    }

    @HostAccess.Export
    public Object north() {
        return north(1.0);
    }

    @HostAccess.Export
    public Object north(double steps) {
        int s = (int)(steps <= 0 ? 1 : steps);
        return new BedrockBlockWrapper(this.level.getBlockState(this.pos.north(s)), this.pos.north(s), this.level);
    }

    @HostAccess.Export
    public Object offset(Object offset) {
        net.minecraft.core.BlockPos v = VectorHelper.toBlockPos(offset);
        net.minecraft.core.BlockPos newPos = this.pos.offset(v.getX(), v.getY(), v.getZ());
        return new BedrockBlockWrapper(this.level.getBlockState(newPos), newPos, this.level);
    }

    @HostAccess.Export
    public void setPermutation(Object permutation) {
        if (permutation instanceof BedrockBlockPermutationWrapper p) {
            this.level.setBlock(this.pos, p.blockState, 3);
        }
    }

    @HostAccess.Export
    public void setType(String blockType) {
        net.minecraft.world.level.block.Block block = net.minecraft.core.registries.BuiltInRegistries.BLOCK
            .getValue(net.minecraft.resources.Identifier.parse(blockType));
        if (block != null) {
            this.level.setBlock(this.pos, block.defaultBlockState(), 3);
        }
    }

    @HostAccess.Export
    public void setWaterlogged(boolean isWaterlogged) {
        if (this.blockState.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED)) {
            this.level.setBlock(this.pos, this.blockState.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, isWaterlogged), 3);
        }
    }

    @HostAccess.Export
    public Object south() {
        return south(1.0);
    }

    @HostAccess.Export
    public Object south(double steps) {
        int s = (int)(steps <= 0 ? 1 : steps);
        return new BedrockBlockWrapper(this.level.getBlockState(this.pos.south(s)), this.pos.south(s), this.level);
    }

    @HostAccess.Export
    public Object west() {
        return west(1.0);
    }

    @HostAccess.Export
    public Object west(double steps) {
        int s = (int)(steps <= 0 ? 1 : steps);
        return new BedrockBlockWrapper(this.level.getBlockState(this.pos.west(s)), this.pos.west(s), this.level);
    }
}
