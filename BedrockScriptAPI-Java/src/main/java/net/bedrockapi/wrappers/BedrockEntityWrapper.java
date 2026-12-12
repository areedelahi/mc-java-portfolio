package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityWrapper extends BedrockProxyObject {

    public final net.minecraft.world.entity.Entity minecraftEntity;

    public BedrockEntityWrapper(net.minecraft.world.entity.Entity minecraftEntity) {
        this.minecraftEntity = minecraftEntity;
    }

    @HostAccess.Export
    public Object getDimension() {
        if (this.minecraftEntity.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            return new BedrockDimensionWrapper(sl);
        }
        throw new UnsupportedOperationException("Entity.dimension: not on server level");
    }

    @HostAccess.Export
    public String getId() {
        return this.minecraftEntity.getStringUUID();
    }

    @HostAccess.Export
    public boolean getIsClimbing() {
        if (this.minecraftEntity instanceof net.minecraft.world.entity.LivingEntity le) {
            return le.onClimbable();
        }
        return false;
    }

    @HostAccess.Export
    public boolean getIsFalling() {
        return this.minecraftEntity.getDeltaMovement().y < 0 && !this.minecraftEntity.onGround();
    }

    @HostAccess.Export
    public boolean getIsInWater() {
        return this.minecraftEntity.isInWater();
    }

    @HostAccess.Export
    public boolean getIsOnGround() {
        return this.minecraftEntity.onGround();
    }

    @HostAccess.Export
    public boolean getIsSleeping() {
        if (this.minecraftEntity instanceof net.minecraft.world.entity.LivingEntity le) {
            return le.isSleeping();
        }
        return false;
    }

    @HostAccess.Export
    public boolean getIsSneaking() {
        return this.minecraftEntity.isShiftKeyDown();
    }

    @HostAccess.Export
    public boolean getIsSprinting() {
        return this.minecraftEntity.isSprinting();
    }

    @HostAccess.Export
    public boolean getIsSwimming() {
        return this.minecraftEntity.isSwimming();
    }

    @HostAccess.Export
    public boolean getIsValid() {
        return this.minecraftEntity.isAlive() && !this.minecraftEntity.isRemoved();
    }

    @HostAccess.Export
    public String localizationKey() {
        return this.minecraftEntity.getType().getDescriptionId();
    }

    @HostAccess.Export
    public Object getLocation() {
        net.minecraft.world.phys.Vec3 pos = this.minecraftEntity.position();
        return new BedrockVector3Wrapper(pos.x, pos.y, pos.z);
    }

    @HostAccess.Export
    public String getNameTag() {
        net.minecraft.network.chat.Component name = this.minecraftEntity.getCustomName();
        return name != null ? name.getString() : "";
    }

    @HostAccess.Export
    public String getTypeId() {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
            .getKey(this.minecraftEntity.getType()).toString();
    }

    @HostAccess.Export
    public Object addEffect(String effectType, double duration) {
        return addEffect(effectType, duration, null);
    }

    @HostAccess.Export
    public Object addEffect(String effectType, double duration, Object options) {
        net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect =
            net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT
                .get(net.minecraft.resources.Identifier.tryParse(effectType))
                .orElse(null);
        if (effect == null) {
            System.err.println("[BedrockJS] Warning: Unknown effect type: " + effectType);
            return null;
        }
        if (this.minecraftEntity instanceof net.minecraft.world.entity.LivingEntity le) {
            le.addEffect(new net.minecraft.world.effect.MobEffectInstance(effect, (int)(duration * 20)));
        } else {
            System.err.println("[BedrockJS] Warning: Cannot add effect to non-living entity.");
        }
        return null;
    }

    @HostAccess.Export
    public Object addItem(Object itemStack) {
        if (itemStack instanceof BedrockItemStackWrapper wrapper) {
            if (this.minecraftEntity instanceof net.minecraft.world.entity.player.Player p) {
                p.getInventory().add(wrapper.minecraftStack.copy());
            }
        }
        return null;
    }

    @HostAccess.Export
    public boolean addTag(String tag) {
        return this.minecraftEntity.addTag(tag);
    }

    @HostAccess.Export
    public boolean applyDamage(double amount) {
        return applyDamage(amount, null);
    }

    @HostAccess.Export
    public boolean applyDamage(double amount, Object options) {
        if (this.minecraftEntity instanceof net.minecraft.world.entity.LivingEntity le &&
            this.minecraftEntity.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            return le.hurtServer(sl,
                sl.damageSources().generic(),
                (float) amount);
        } else {
            System.err.println("[BedrockJS] Warning: Cannot apply damage to non-living or non-server entity.");
        }
        return false;
    }

    @HostAccess.Export
    public void applyImpulse(Object vector) {
        if (vector instanceof BedrockVector3Wrapper v) {
            this.minecraftEntity.setDeltaMovement(
                this.minecraftEntity.getDeltaMovement().add(v.x, v.y, v.z));
            this.minecraftEntity.hurtMarked = true;
        }
    }

    @HostAccess.Export
    public void applyKnockback(Object horizontalForce, double verticalStrength) {
        if (horizontalForce instanceof BedrockVector3Wrapper v &&
            this.minecraftEntity instanceof net.minecraft.world.entity.LivingEntity le) {
            le.knockback(verticalStrength, -v.x, -v.z, le.damageSources().generic(), 0.0f);
        }
    }

    @HostAccess.Export
    public void clearDynamicProperties() {
        // Bridge limitation
    }

    @HostAccess.Export
    public void clearVelocity() {
        this.minecraftEntity.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        this.minecraftEntity.hurtMarked = true;
    }

    @HostAccess.Export
    public boolean extinguishFire(boolean useEffects) {
        if (this.minecraftEntity.isOnFire()) {
            this.minecraftEntity.clearFire();
            return true;
        }
        return false;
    }

    @HostAccess.Export
    public Object getAABB() {
        net.minecraft.world.phys.AABB bb = this.minecraftEntity.getBoundingBox();
        return java.util.Map.of(
            "minX", bb.minX, "minY", bb.minY, "minZ", bb.minZ,
            "maxX", bb.maxX, "maxY", bb.maxY, "maxZ", bb.maxZ
        );
    }

    @HostAccess.Export
    public Object getAllBlocksStandingOn(Object options) {
        throw new UnsupportedOperationException("Entity.getAllBlocksStandingOn not implemented");
    }

    @HostAccess.Export
    public Object getBlockFromViewDirection(Object options) {
        throw new UnsupportedOperationException("Entity.getBlockFromViewDirection not implemented");
    }

    @HostAccess.Export
    public Object getBlockStandingOn() {
        return getBlockStandingOn(null);
    }

    @HostAccess.Export
    public Object getBlockStandingOn(Object options) {
        net.minecraft.core.BlockPos pos = this.minecraftEntity.getOnPos();
        if (this.minecraftEntity.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            return new BedrockBlockWrapper(sl.getBlockState(pos), pos, sl);
        }
        throw new UnsupportedOperationException("Entity.getBlockStandingOn: not on server level");
    }

    @HostAccess.Export
    public Object getComponents() {
        return BedrockComponentHelper.getComponents(this.minecraftEntity);
    }

    @HostAccess.Export
    public Object getComponent(String componentId) {
        return BedrockComponentHelper.getComponent(this.minecraftEntity, componentId);
    }

    @HostAccess.Export
    public Object getDynamicProperty(String identifier) {
        String key = this.minecraftEntity.getUUID().toString();
        java.util.Map<String, Object> props = net.bedrockapi.BedrockScriptManager.DYNAMIC_PROPERTIES.get(key);
        return props != null ? props.get(identifier) : null;
    }

    @HostAccess.Export
    public Object getDynamicPropertyIds() {
        String key = this.minecraftEntity.getUUID().toString();
        java.util.Map<String, Object> props = net.bedrockapi.BedrockScriptManager.DYNAMIC_PROPERTIES.get(key);
        return props != null ? new java.util.ArrayList<>(props.keySet()) : new java.util.ArrayList<>();
    }

    @HostAccess.Export
    public double getDynamicPropertyTotalByteCount() {
        return 0;
    }

    @HostAccess.Export
    public Object getEffect(String effectType) {
        if (this.minecraftEntity instanceof net.minecraft.world.entity.LivingEntity le) {
            net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect =
                net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT
                    .get(net.minecraft.resources.Identifier.parse(effectType))
                    .orElse(null);
            if (effect == null) return null;
            net.minecraft.world.effect.MobEffectInstance instance = le.getEffect(effect);
            return instance != null ? new BedrockEffectWrapper(instance) : null;
        }
        return null;
    }

    @HostAccess.Export
    public Object getEffects() {
        if (this.minecraftEntity instanceof net.minecraft.world.entity.LivingEntity le) {
            return le.getActiveEffects().stream()
                .map(e -> new BedrockEffectWrapper(e))
                .toArray();
        }
        return new Object[0];
    }

    @HostAccess.Export
    public Object getEntitiesFromViewDirection(Object options) {
        throw new UnsupportedOperationException("Entity.getEntitiesFromViewDirection not implemented");
    }

    @HostAccess.Export
    public Object getHeadLocation() {
        net.minecraft.world.phys.Vec3 eye = this.minecraftEntity.getEyePosition();
        return new BedrockVector3Wrapper(eye.x, eye.y, eye.z);
    }

    @HostAccess.Export
    public String getProperty(String identifier) {
        throw new UnsupportedOperationException("Entity.getProperty not implemented");
    }

    @HostAccess.Export
    public Object getRotation() {
        return java.util.Map.of("x", (double) this.minecraftEntity.getXRot(),
                                "y", (double) this.minecraftEntity.getYRot());
    }

    @HostAccess.Export
    public Object getTags() {
        return new java.util.ArrayList<>(this.minecraftEntity.entityTags());
    }

    @HostAccess.Export
    public Object getVelocity() {
        net.minecraft.world.phys.Vec3 v = this.minecraftEntity.getDeltaMovement();
        return new BedrockVector3Wrapper(v.x, v.y, v.z);
    }

    @HostAccess.Export
    public Object getViewDirection() {
        net.minecraft.world.phys.Vec3 look = this.minecraftEntity.getLookAngle();
        return new BedrockVector3Wrapper(look.x, look.y, look.z);
    }

    @HostAccess.Export
    public boolean hasComponent(String componentId) {
        return false;
    }

    @HostAccess.Export
    public boolean hasTag(String tag) {
        return this.minecraftEntity.entityTags().contains(tag);
    }

    @HostAccess.Export
    public boolean kill() {
        if (this.minecraftEntity.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            this.minecraftEntity.kill(sl);
            return true;
        }
        return false;
    }

    @HostAccess.Export
    public void lookAt(Object targetLocation) {
        if (targetLocation instanceof BedrockVector3Wrapper v) {
            this.minecraftEntity.lookAt(
                net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,
                new net.minecraft.world.phys.Vec3(v.x, v.y, v.z));
        }
    }

    @HostAccess.Export
    public boolean matches(Object options) {
        throw new UnsupportedOperationException("Entity.matches not implemented");
    }

    @HostAccess.Export
    public void playAnimation(String animationName, Object options) {
        throw new UnsupportedOperationException("Entity.playAnimation not implemented");
    }

    @HostAccess.Export
    public void remove() {
        this.minecraftEntity.discard();
    }

    @HostAccess.Export
    public boolean removeEffect(String effectType) {
        if (this.minecraftEntity instanceof net.minecraft.world.entity.LivingEntity le) {
            net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect =
                net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT
                    .get(net.minecraft.resources.Identifier.parse(effectType))
                    .orElse(null);
            if (effect == null) return false;
            return le.removeEffect(effect);
        }
        return false;
    }

    @HostAccess.Export
    public boolean removeTag(String tag) {
        return this.minecraftEntity.removeTag(tag);
    }

    @HostAccess.Export
    public String resetProperty(String identifier) {
        throw new UnsupportedOperationException("Entity.resetProperty not implemented");
    }

    @HostAccess.Export
    public Object runCommand(String commandString) {
        if (this.minecraftEntity.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            net.minecraft.commands.CommandSourceStack source;
            if (this.minecraftEntity instanceof net.minecraft.server.level.ServerPlayer sp) {
                source = sp.createCommandSourceStack();
            } else {
                source = sl.getServer().createCommandSourceStack()
                    .withPosition(this.minecraftEntity.position())
                    .withLevel(sl);
            }
            sl.getServer().getCommands().performPrefixedCommand(source, commandString);
            return null;
        }
        throw new UnsupportedOperationException("Entity.runCommand: not on server level");
    }

    @HostAccess.Export
    public void setDynamicProperties(Object values) {
        // Bridge limitation
    }

    @HostAccess.Export
    public void setDynamicProperty(String identifier, Object value) {
        String key = this.minecraftEntity.getUUID().toString();
        java.util.Map<String, Object> props = net.bedrockapi.BedrockScriptManager.DYNAMIC_PROPERTIES.computeIfAbsent(key, k -> new java.util.concurrent.ConcurrentHashMap<>());
        if (value == null || (value instanceof org.graalvm.polyglot.Value v && (v.isNull() || v.isNull()))) {
            props.remove(identifier);
        } else {
            props.put(identifier, value);
        }
    }

    @HostAccess.Export
    public boolean setOnFire(double seconds, boolean useEffects) {
        this.minecraftEntity.setRemainingFireTicks((int)(seconds * 20));
        return true;
    }

    @HostAccess.Export
    public void setProperty(String identifier, String value) {
        throw new UnsupportedOperationException("Entity.setProperty not implemented");
    }

    @HostAccess.Export
    public void setRotation(Object rotation) {
        if (rotation instanceof java.util.Map<?,?> r) {
            float yaw = r.containsKey("y") ? ((Number) r.get("y")).floatValue() : this.minecraftEntity.getYRot();
            float pitch = r.containsKey("x") ? ((Number) r.get("x")).floatValue() : this.minecraftEntity.getXRot();
            this.minecraftEntity.setYRot(yaw);
            this.minecraftEntity.setXRot(pitch);
        }
    }

    @HostAccess.Export
    public void teleport(Object location, Object teleportOptions) {
        if (location instanceof BedrockVector3Wrapper v &&
            this.minecraftEntity.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            this.minecraftEntity.teleportTo(sl, v.x, v.y, v.z,
                java.util.Set.of(), this.minecraftEntity.getYRot(), this.minecraftEntity.getXRot(), false);
        } else {
            System.err.println("[BedrockJS] Warning: Invalid teleport location or entity not on server level.");
        }
    }

    @HostAccess.Export
    public void triggerEvent(String eventName) {
        throw new UnsupportedOperationException("Entity.triggerEvent not implemented");
    }

    @HostAccess.Export
    public boolean tryTeleport(Object location, Object teleportOptions) {
        if (location instanceof BedrockVector3Wrapper v &&
            this.minecraftEntity.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            this.minecraftEntity.teleportTo(sl, v.x, v.y, v.z,
                java.util.Set.of(), this.minecraftEntity.getYRot(), this.minecraftEntity.getXRot(), false);
            return true;
        }
        return false;
    }
}
