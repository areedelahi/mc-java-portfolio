package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockDimensionWrapper {

    public final net.minecraft.server.level.ServerLevel minecraftLevel;

    public BedrockDimensionWrapper(net.minecraft.server.level.ServerLevel minecraftLevel) {
        this.minecraftLevel = minecraftLevel;
    }

    @HostAccess.Export
    public Object heightRange() {
        return new Object() {
            @HostAccess.Export public int min = minecraftLevel.getMinY();
            @HostAccess.Export public int max = minecraftLevel.getMaxY();
        };
    }

    @HostAccess.Export
    public String id() {
        return this.minecraftLevel.dimension().identifier().toString();
    }

    @HostAccess.Export
    public String localizationKey() {
        return this.minecraftLevel.dimension().identifier().toString();
    }

    @HostAccess.Export
    public boolean containsBiomes(Object volume, Object biomeFilter, boolean isSuperset) {
        throw new UnsupportedOperationException("Dimension.containsBiomes not implemented");
    }

    @HostAccess.Export
    public boolean containsBlock(Object volume, Object filter, boolean allowUnloadedChunks) {
        throw new UnsupportedOperationException("Dimension.containsBlock not implemented");
    }

    @HostAccess.Export
    public boolean createExplosion(Object location, double radius) {
        return createExplosion(location, radius, null);
    }

    @HostAccess.Export
    public boolean createExplosion(Object location, double radius, Object explosionOptions) {
        net.minecraft.world.phys.Vec3 v = VectorHelper.toVec3(location);
        this.minecraftLevel.explode(null, v.x, v.y, v.z, (float) radius, net.minecraft.world.level.Level.ExplosionInteraction.BLOCK);
        return true;
    }

    @HostAccess.Export
    public Object volume() {
        throw new UnsupportedOperationException("Dimension.volume not implemented");
    }

    @HostAccess.Export
    public String block() {
        throw new UnsupportedOperationException("Dimension.block not implemented");
    }

    @HostAccess.Export
    public Object getBiome(Object location) {
        net.minecraft.core.BlockPos pos = VectorHelper.toBlockPos(location);
        return this.minecraftLevel.getBiome(pos).unwrapKey().map(k -> k.identifier().toString()).orElse("minecraft:plains");
    }

    @HostAccess.Export
    public Object getBlock(Object location) {
        net.minecraft.core.BlockPos pos = VectorHelper.toBlockPos(location);
        return new BedrockBlockWrapper(this.minecraftLevel.getBlockState(pos), pos, this.minecraftLevel);
    }

    @HostAccess.Export
    public Object getBlockAbove(Object location) {
        return getBlockAbove(location, null);
    }

    @HostAccess.Export
    public Object getBlockAbove(Object location, Object options) {
        net.minecraft.core.BlockPos pos = VectorHelper.toBlockPos(location).above();
        return new BedrockBlockWrapper(this.minecraftLevel.getBlockState(pos), pos, this.minecraftLevel);
    }

    @HostAccess.Export
    public Object getBlockBelow(Object location) {
        return getBlockBelow(location, null);
    }

    @HostAccess.Export
    public Object getBlockBelow(Object location, Object options) {
        net.minecraft.core.BlockPos pos = VectorHelper.toBlockPos(location).below();
        return new BedrockBlockWrapper(this.minecraftLevel.getBlockState(pos), pos, this.minecraftLevel);
    }

    @HostAccess.Export
    public Object getBlockFromRay(Object location, Object direction) {
        return getBlockFromRay(location, direction, null);
    }

    @HostAccess.Export
    public Object getBlockFromRay(Object location, Object direction, Object options) {
        net.minecraft.world.phys.Vec3 start = VectorHelper.toVec3(location);
        net.minecraft.world.phys.Vec3 dir = VectorHelper.toVec3(direction).normalize();
        double maxDist = 32.0;
        if (options instanceof org.graalvm.polyglot.Value v && v.hasMember("maxDistance")) {
            maxDist = v.getMember("maxDistance").asDouble();
        }
        net.minecraft.world.phys.Vec3 end = start.add(dir.scale(maxDist));

        net.minecraft.world.level.ClipContext ctx = new net.minecraft.world.level.ClipContext(
            start, end,
            net.minecraft.world.level.ClipContext.Block.OUTLINE,
            net.minecraft.world.level.ClipContext.Fluid.NONE,
            (net.minecraft.world.entity.Entity) null
        );
        net.minecraft.world.phys.BlockHitResult hit = this.minecraftLevel.clip(ctx);
        if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
            net.minecraft.core.BlockPos pos = hit.getBlockPos();
            BedrockBlockWrapper foundBlock = new BedrockBlockWrapper(this.minecraftLevel.getBlockState(pos), pos, this.minecraftLevel);
            return new Object() {
                @HostAccess.Export public Object block = foundBlock;
                @HostAccess.Export public String face = hit.getDirection().getName();
                @HostAccess.Export public Object faceLocation = new BedrockVector3Wrapper(hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
            };
        }
        return null;
    }

    @HostAccess.Export
    public Object getEntitiesFromRay(Object location, Object direction) {
        return getEntitiesFromRay(location, direction, null);
    }

    @HostAccess.Export
    public Object getEntitiesFromRay(Object location, Object direction, Object options) {
        net.minecraft.world.phys.Vec3 start = VectorHelper.toVec3(location);
        net.minecraft.world.phys.Vec3 dir = VectorHelper.toVec3(direction).normalize();
        double maxDist = 32.0;
        if (options instanceof org.graalvm.polyglot.Value v && v.hasMember("maxDistance")) {
            maxDist = v.getMember("maxDistance").asDouble();
        }
        net.minecraft.world.phys.Vec3 end = start.add(dir.scale(maxDist));
        net.minecraft.world.phys.AABB rayBox = new net.minecraft.world.phys.AABB(start, end).inflate(1.0);

        java.util.List<Object> hits = new java.util.ArrayList<>();
        for (net.minecraft.world.entity.Entity e : this.minecraftLevel.getEntities((net.minecraft.world.entity.Entity)null, rayBox, ent -> true)) {
            net.minecraft.world.phys.AABB box = e.getBoundingBox().inflate(0.3);
            java.util.Optional<net.minecraft.world.phys.Vec3> clip = box.clip(start, end);
            if (clip.isPresent()) {
                double dist = start.distanceTo(clip.get());
                hits.add(new Object() {
                    @HostAccess.Export public Object entity = new BedrockEntityWrapper(e);
                    @HostAccess.Export public double distance = dist;
                    @HostAccess.Export public Object faceLocation = new BedrockVector3Wrapper(clip.get().x, clip.get().y, clip.get().z);
                });
            }
        }
        return hits.toArray();
    }

    @HostAccess.Export
    public double getLightLevel(Object location) {
        net.minecraft.core.BlockPos pos = VectorHelper.toBlockPos(location);
        return this.minecraftLevel.getLightEngine().getRawBrightness(pos, 0);
    }

    @HostAccess.Export
    public Object getPlayers() {
        return getPlayers(null);
    }

    @HostAccess.Export
    public Object getPlayers(Object options) {
        return this.minecraftLevel.players().stream().map(p -> new BedrockPlayerWrapper((net.minecraft.server.level.ServerPlayer)p)).toList();
    }

    @HostAccess.Export
    public double getSkyLightLevel(Object location) {
        net.minecraft.core.BlockPos pos = VectorHelper.toBlockPos(location);
        return this.minecraftLevel.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos);
    }

    @HostAccess.Export
    public Object getTopmostBlock(Object locationXZ, double minHeight) {
        net.minecraft.core.BlockPos v = VectorHelper.toBlockPos(locationXZ);
        int y = this.minecraftLevel.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, v.getX(), v.getZ());
        if (y >= minHeight) {
            net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(v.getX(), y - 1, v.getZ());
            return new BedrockBlockWrapper(this.minecraftLevel.getBlockState(pos), pos, this.minecraftLevel);
        }
        return null;
    }

    @HostAccess.Export
    public boolean isChunkLoaded(Object location) {
        net.minecraft.core.BlockPos pos = VectorHelper.toBlockPos(location);
        return this.minecraftLevel.isLoaded(pos);
    }

    @HostAccess.Export
    public boolean placeFeature(String featureName, Object location, boolean shouldThrow) {
        throw new UnsupportedOperationException("Dimension.placeFeature not implemented");
    }

    @HostAccess.Export
    public boolean placeFeatureRule(String featureRuleName, Object location) {
        throw new UnsupportedOperationException("Dimension.placeFeatureRule not implemented");
    }

    @HostAccess.Export
    public void playSound(String soundId, Object location) {
        playSound(soundId, location, null);
    }

    @HostAccess.Export
    public void playSound(String soundId, Object location, Object soundOptions) {
        net.minecraft.sounds.SoundEvent sound = net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT
            .getValue(net.minecraft.resources.Identifier.parse(soundId));
        net.minecraft.world.phys.Vec3 v = VectorHelper.toVec3(location);
        if (sound != null) {
            this.minecraftLevel.playSound(null, v.x, v.y, v.z, sound,
                net.minecraft.sounds.SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }

    @HostAccess.Export
    public Object runCommand(String commandString) {
        net.minecraft.commands.CommandSourceStack source = this.minecraftLevel.getServer()
            .createCommandSourceStack().withLevel(this.minecraftLevel);
        this.minecraftLevel.getServer().getCommands().performPrefixedCommand(source, commandString);
        return null;
    }

    @HostAccess.Export
    public void setBlockPermutation(Object location, Object permutation) {
        net.minecraft.core.BlockPos pos = VectorHelper.toBlockPos(location);
        if (permutation instanceof BedrockBlockPermutationWrapper p) {
            this.minecraftLevel.setBlock(pos, p.blockState, 3);
        }
    }

    @HostAccess.Export
    public void setBlockType(Object location, String blockType) {
        net.minecraft.core.BlockPos pos = VectorHelper.toBlockPos(location);
        net.minecraft.world.level.block.Block block = net.minecraft.core.registries.BuiltInRegistries.BLOCK
            .getValue(net.minecraft.resources.Identifier.parse(blockType));
        if (block != null) this.minecraftLevel.setBlock(pos, block.defaultBlockState(), 3);
    }

    @HostAccess.Export
    public void setWeather(Object weatherType, double duration) {
        net.minecraft.world.level.saveddata.WeatherData wd = this.minecraftLevel.getWeatherData();
        if ("Clear".equalsIgnoreCase(String.valueOf(weatherType))) {
            wd.setRaining(false); wd.setThundering(false);
        } else if ("Rain".equalsIgnoreCase(String.valueOf(weatherType))) {
            wd.setRaining(true); wd.setThundering(false);
        } else if ("Thunder".equalsIgnoreCase(String.valueOf(weatherType))) {
            wd.setRaining(true); wd.setThundering(true);
        }
    }

    @HostAccess.Export
    public Object spawnEntity(String identifier, Object location) {
        return spawnEntity(identifier, location, null);
    }

    @HostAccess.Export
    public Object spawnEntity(String identifier, Object location, Object options) {
        net.minecraft.world.phys.Vec3 v = VectorHelper.toVec3(location);
        net.minecraft.world.entity.EntityType<?> type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
            .getValue(net.minecraft.resources.Identifier.parse(identifier));
        if (type != null) {
            net.minecraft.world.entity.Entity entity = type.create(this.minecraftLevel,
                net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            if (entity != null) {
                entity.setPos(v.x, v.y, v.z);
                this.minecraftLevel.addFreshEntity(entity);
                return new BedrockEntityWrapper(entity);
            }
        }
        return null;
    }

    @HostAccess.Export
    public Object spawnItem(Object itemStack, Object location) {
        net.minecraft.world.phys.Vec3 v = VectorHelper.toVec3(location);
        if (itemStack instanceof BedrockItemStackWrapper wrapper) {
            net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(
                this.minecraftLevel, v.x, v.y, v.z, wrapper.minecraftStack.copy());
            this.minecraftLevel.addFreshEntity(item);
            return new BedrockEntityWrapper(item);
        }
        return null;
    }

    @HostAccess.Export
    public void spawnParticle(String effectName, Object location) {
        spawnParticle(effectName, location, null);
    }

    @HostAccess.Export
    public void spawnParticle(String effectName, Object location, Object molangVariables) {
        net.minecraft.world.phys.Vec3 v = VectorHelper.toVec3(location);
        net.minecraft.core.particles.ParticleType<?> type = net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE
            .getValue(net.minecraft.resources.Identifier.parse(effectName));
        if (type instanceof net.minecraft.core.particles.SimpleParticleType st) {
            this.minecraftLevel.sendParticles(st, v.x, v.y, v.z, 1, 0, 0, 0, 0);
        }
    }
}
