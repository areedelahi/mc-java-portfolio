package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerWrapper extends BedrockEntityWrapper {

    public final net.minecraft.server.level.ServerPlayer minecraftPlayer;

    public BedrockPlayerWrapper(net.minecraft.server.level.ServerPlayer minecraftPlayer) {
        super(minecraftPlayer);
        this.minecraftPlayer = minecraftPlayer;
    }

    @HostAccess.Export
    public Object camera() {
        throw new UnsupportedOperationException("Player.camera not implemented");
    }

    @HostAccess.Export
    public Object clientSystemInfo() {
        throw new UnsupportedOperationException("Player.clientSystemInfo not implemented");
    }

    @HostAccess.Export
    public double commandPermissionLevel() {
        if (!(this.minecraftPlayer.level() instanceof net.minecraft.server.level.ServerLevel sl)) return 0;
        return sl.getServer().getProfilePermissions(
            new net.minecraft.server.players.NameAndId(this.minecraftPlayer.getGameProfile())
        ).level().id();
    }

    @HostAccess.Export
    public Object graphicsMode() {
        throw new UnsupportedOperationException("Player.graphicsMode not implemented");
    }

    @HostAccess.Export
    public Object inputInfo() {
        throw new UnsupportedOperationException("Player.inputInfo not implemented");
    }

    @HostAccess.Export
    public Object inputPermissions() {
        throw new UnsupportedOperationException("Player.inputPermissions not implemented");
    }

    @HostAccess.Export
    public boolean isEmoting() {
        throw new UnsupportedOperationException("Player.isEmoting not implemented");
    }

    @HostAccess.Export
    public boolean getIsFlying() {
        return this.minecraftPlayer.getAbilities().flying;
    }

    @HostAccess.Export
    public boolean getIsGliding() {
        return this.minecraftPlayer.isFallFlying();
    }

    @HostAccess.Export
    public boolean getIsJumping() {
        // Velocity fallback
        return !this.minecraftPlayer.onGround() && this.minecraftPlayer.getDeltaMovement().y > 0
            && !this.minecraftPlayer.isFallFlying() && !this.minecraftPlayer.isSwimming();
    }

    @HostAccess.Export
    public double getLevel() {
        return this.minecraftPlayer.experienceLevel;
    }

    @HostAccess.Export
    public Object getLocatorBar() {
        throw new UnsupportedOperationException("Player.locatorBar not implemented");
    }

    @HostAccess.Export
    public String getName() {
        return this.minecraftPlayer.getName().getString();
    }

    @HostAccess.Export
    public String name() {
        return getName();
    }

    @HostAccess.Export
    public String nameTag() {
        return getNameTag();
    }

    @HostAccess.Export
    public Object location() {
        return getLocation();
    }

    @HostAccess.Export
    public Object getOnScreenDisplay() {
        throw new UnsupportedOperationException("Player.onScreenDisplay not implemented");
    }

    @HostAccess.Export
    public double getPlayerPermissionLevel() {
        return commandPermissionLevel();
    }

    @HostAccess.Export
    public double getSelectedSlotIndex() {
        return this.minecraftPlayer.getInventory().getSelectedSlot();
    }

    @HostAccess.Export
    public double getTotalXpNeededForNextLevel() {
        return this.minecraftPlayer.getXpNeededForNextLevel();
    }

    @HostAccess.Export
    public double getXpEarnedAtCurrentLevel() {
        return (double)(this.minecraftPlayer.experienceProgress * this.minecraftPlayer.getXpNeededForNextLevel());
    }

    @HostAccess.Export
    public double addExperience(double amount) {
        this.minecraftPlayer.giveExperiencePoints((int)amount);
        return this.minecraftPlayer.experienceProgress;
    }

    @HostAccess.Export
    public double addLevels(double amount) {
        this.minecraftPlayer.giveExperienceLevels((int)amount);
        return this.minecraftPlayer.experienceLevel;
    }

    @HostAccess.Export
    public void clearPropertyOverridesForEntity(String targetEntity) {
        throw new UnsupportedOperationException("Player.clearPropertyOverridesForEntity not implemented");
    }

    @HostAccess.Export
    public Object getAimAssist() {
        throw new UnsupportedOperationException("Player.getAimAssist not implemented");
    }

    @HostAccess.Export
    public Object getControlScheme() {
        throw new UnsupportedOperationException("Player.getControlScheme not implemented");
    }

    @HostAccess.Export
    public Object getGameMode() {
        return this.minecraftPlayer.gameMode().getName();
    }

    @HostAccess.Export
    public double getItemCooldown(String cooldownCategory) {
        net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.parse(cooldownCategory);
        net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.EMPTY;
        return this.minecraftPlayer.getCooldowns().isOnCooldown(stack) ? 1.0 : 0.0;
    }

    @HostAccess.Export
    public Object getSpawnPoint() {
        net.minecraft.server.level.ServerPlayer.RespawnConfig respawn = this.minecraftPlayer.getRespawnConfig();
        if (respawn != null) {
            net.minecraft.core.BlockPos pos = respawn.respawnData().pos();
            return new BedrockVector3Wrapper(pos.getX(), pos.getY(), pos.getZ());
        }
        return null;
    }

    @HostAccess.Export
    public double getTotalXp() {
        return this.minecraftPlayer.totalExperience;
    }

    @HostAccess.Export
    public void playMusic(String trackId, Object musicOptions) {
        throw new UnsupportedOperationException("Player.playMusic not implemented");
    }

    @HostAccess.Export
    public void playSound(String soundId, Object soundOptions) {
        net.minecraft.sounds.SoundEvent sound = net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT
            .getValue(net.minecraft.resources.Identifier.parse(soundId));
        if (sound != null) {
            this.minecraftPlayer.playSound(sound, 1.0f, 1.0f);
        }
    }

    @HostAccess.Export
    public void queueMusic(String trackId, Object musicOptions) {
        throw new UnsupportedOperationException("Player.queueMusic not implemented");
    }

    @HostAccess.Export
    public void removePropertyOverrideForEntity(Object targetEntity, String identifier) {
        throw new UnsupportedOperationException("Player.removePropertyOverrideForEntity not implemented");
    }

    @HostAccess.Export
    public void resetLevel() {
        this.minecraftPlayer.setExperienceLevels(0);
        this.minecraftPlayer.setExperiencePoints(0);
    }

    @HostAccess.Export
    public void sendMessage(Object message) {
        String str = "";
        if (message instanceof String s) {
            str = s;
        } else if (message instanceof org.graalvm.polyglot.Value v) {
            str = v.isString() ? v.asString() : v.toString();
        } else if (message != null) {
            str = String.valueOf(message);
        }
        this.minecraftPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal(str));
    }

    @HostAccess.Export
    public void setControlScheme(Object controlScheme) {
        throw new UnsupportedOperationException("Player.setControlScheme not implemented");
    }

    @HostAccess.Export
    public void setGameMode(Object gameMode) {
        if (gameMode instanceof String s) {
            net.minecraft.world.level.GameType type = net.minecraft.world.level.GameType.byName(s,
                net.minecraft.world.level.GameType.SURVIVAL);
            this.minecraftPlayer.setGameMode(type);
        }
    }

    @HostAccess.Export
    public void setPropertyOverrideForEntity(Object targetEntity, String identifier, String value) {
        throw new UnsupportedOperationException("Player.setPropertyOverrideForEntity not implemented");
    }

    @HostAccess.Export
    public void setSpawnPoint(Object spawnPoint) {
        if (spawnPoint instanceof BedrockVector3Wrapper v) {
            net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos((int)v.x, (int)v.y, (int)v.z);
            net.minecraft.world.level.storage.LevelData.RespawnData rd =
                net.minecraft.world.level.storage.LevelData.RespawnData.of(
                    this.minecraftPlayer.level().dimension(), pos, 0f, 0f);
            this.minecraftPlayer.setRespawnPosition(
                new net.minecraft.server.level.ServerPlayer.RespawnConfig(rd, true), true);
        }
    }

    @HostAccess.Export
    public void spawnParticle(String effectName, Object location, Object molangVariables) {
        if (location instanceof BedrockVector3Wrapper v && this.minecraftPlayer.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            net.minecraft.core.particles.ParticleType<?> type = net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE
                .getValue(net.minecraft.resources.Identifier.parse(effectName));
            if (type instanceof net.minecraft.core.particles.SimpleParticleType st) {
                sl.sendParticles(st, v.x, v.y, v.z, 1, 0, 0, 0, 0);
            }
        }
    }

    @HostAccess.Export
    public void startItemCooldown(String cooldownCategory, double tickDuration) {
        net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.parse(cooldownCategory);
        this.minecraftPlayer.getCooldowns().addCooldown(id, (int)tickDuration);
    }

    @HostAccess.Export
    public void stopMusic() {
        throw new UnsupportedOperationException("Player.stopMusic not implemented");
    }
}
