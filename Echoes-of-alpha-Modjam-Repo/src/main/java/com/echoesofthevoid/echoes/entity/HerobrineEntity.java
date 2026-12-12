package com.echoesofthevoid.echoes.entity;

import com.echoesofthevoid.echoes.debug.DebugLogging;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class HerobrineEntity extends PathfinderMob {

    public static EntityType<HerobrineEntity> TYPE;

    public HerobrineEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setNoAi(true);
        this.setSilent(true);
        this.setCustomNameVisible(false);
        this.setPersistenceRequired();
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel serverLevel) {
            Player nearestPlayer = serverLevel.getNearestPlayer(this, 96.0D);
            if (nearestPlayer instanceof ServerPlayer nearest) {
                facePlayer(nearest);
                double currentDist = nearest.distanceTo(this);

                boolean withinTenBlocks = currentDist <= 10.0D;

                Vec3 eyePos = nearest.getEyePosition();
                Vec3 viewVec = nearest.getViewVector(1.0F);
                Vec3 reachEnd = eyePos.add(viewVec.scale(96.0D));
                boolean lookedDirectly = getBoundingBox().inflate(0.3D).clip(eyePos, reachEnd).isPresent()
                    && nearest.hasLineOfSight(this);

                if (tickCount > 4 && (withinTenBlocks || lookedDirectly)) {
                    DebugLogging.debug("Herobrine {} vanished (withinTen={}, lookedDirectly={}, dist={}).",
                        getId(), withinTenBlocks, lookedDirectly, currentDist);
                    serverLevel.sendParticles(
                        net.minecraft.core.particles.ParticleTypes.SMOKE,
                        getX(), getY() + 0.9D, getZ(),
                        8, 0.25D, 0.4D, 0.25D, 0.02D
                    );
                    discard();
                    return;
                }

                if (currentDist > 96.0D) {
                    discard();
                }
            } else {
                discard();
            }
        }
    }

    @Override
    protected void registerGoals() {}

    @Override public boolean isPushable() { return false; }
    @Override public boolean isInvulnerable() { return true; }
    @Override public boolean removeWhenFarAway(double d) { return false; }

    public void facePlayer(ServerPlayer player) {
        double dx = player.getX() - getX();
        double dz = player.getZ() - getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
        float pitch = (float)-Math.toDegrees(Math.atan2(player.getEyeY() - getEyeY(), horizontal));
        setYRot(yaw);
        yRotO = yaw;
        setYHeadRot(yaw);
        setYBodyRot(yaw);
        yBodyRotO = yaw;
        setXRot(pitch);
        xRotO = pitch;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    public static EntityType<HerobrineEntity> register() {
        TYPE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath("echoes_of_the_void", "herobrine"),
            EntityType.Builder.<HerobrineEntity>of(HerobrineEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .build(ResourceKey.create(
                    BuiltInRegistries.ENTITY_TYPE.key(),
                    Identifier.fromNamespaceAndPath("echoes_of_the_void", "herobrine")
                ))
        );
        FabricDefaultAttributeRegistry.register(TYPE, createAttributes());
        return TYPE;
    }

    public static HerobrineEntity spawnAtFogEdge(ServerPlayer player, ServerLevel level,
                                                   float fogEndBlocks) {
        float dist = Math.max(fogEndBlocks - 4.0F, 16.0F);

        float baseYaw = player.getYRot();
        float spread  = 30.0F;
        float angle   = baseYaw + (player.getRandom().nextFloat() * spread * 2 - spread);
        double rad    = Math.toRadians(angle);

        double tx = player.getX() - dist * Math.sin(rad);
        double tz = player.getZ() + dist * Math.cos(rad);
        int    ty = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) tx, (int) tz);

        HerobrineEntity hero = new HerobrineEntity(TYPE, level);

        hero.setPos(tx, ty, tz);
        hero.facePlayer(player);

        level.addFreshEntity(hero);
        DebugLogging.info("Herobrine sighting for {} spawned entity {} at [{}, {}, {}].",
            player.getGameProfile().name(), hero.getId(), String.format(java.util.Locale.ROOT, "%.1f", tx), ty,
            String.format(java.util.Locale.ROOT, "%.1f", tz));
        return hero;
    }
}
