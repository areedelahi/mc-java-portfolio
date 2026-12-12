package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockGameRulesWrapper {

    public final net.minecraft.server.MinecraftServer server;

    public BedrockGameRulesWrapper(net.minecraft.server.MinecraftServer server) {
        this.server = server;
    }

    private net.minecraft.world.level.gamerules.GameRules getRules() {
        return this.server.getGameRules();
    }

    @HostAccess.Export
    public boolean commandBlockOutput() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.COMMAND_BLOCK_OUTPUT);
    }

    @HostAccess.Export
    public boolean commandBlocksEnabled() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.COMMAND_BLOCKS_WORK);
    }

    @HostAccess.Export
    public boolean doDayLightCycle() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.ADVANCE_TIME);
    }

    @HostAccess.Export
    public boolean doEntityDrops() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.ENTITY_DROPS);
    }

    @HostAccess.Export
    public boolean doFireTick() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.FIRE_DAMAGE);
    }

    @HostAccess.Export
    public boolean doImmediateRespawn() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.IMMEDIATE_RESPAWN);
    }

    @HostAccess.Export
    public boolean doInsomnia() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.SPAWN_PHANTOMS);
    }

    @HostAccess.Export
    public boolean doLimitedCrafting() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.LIMITED_CRAFTING);
    }

    @HostAccess.Export
    public boolean doMobLoot() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_DROPS);
    }

    @HostAccess.Export
    public boolean doMobSpawning() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.SPAWN_MOBS);
    }

    @HostAccess.Export
    public boolean doTileDrops() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.BLOCK_DROPS);
    }

    @HostAccess.Export
    public boolean doWeatherCycle() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.ADVANCE_WEATHER);
    }

    @HostAccess.Export
    public boolean drowningDamage() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.DROWNING_DAMAGE);
    }

    @HostAccess.Export
    public boolean fallDamage() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.FALL_DAMAGE);
    }

    @HostAccess.Export
    public boolean fireDamage() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.FIRE_DAMAGE);
    }

    @HostAccess.Export
    public boolean freezeDamage() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.FREEZE_DAMAGE);
    }

    @HostAccess.Export
    public double functionCommandLimit() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.MAX_COMMAND_SEQUENCE_LENGTH);
    }

    @HostAccess.Export
    public boolean keepInventory() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY);
    }

    @HostAccess.Export
    public double maxCommandChainLength() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.MAX_COMMAND_SEQUENCE_LENGTH);
    }

    @HostAccess.Export
    public boolean mobGriefing() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING);
    }

    @HostAccess.Export
    public boolean naturalRegeneration() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.NATURAL_HEALTH_REGENERATION);
    }

    @HostAccess.Export
    public double playersSleepingPercentage() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.PLAYERS_SLEEPING_PERCENTAGE);
    }

    @HostAccess.Export
    public boolean projectilesCanBreakBlocks() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.PROJECTILES_CAN_BREAK_BLOCKS);
    }

    @HostAccess.Export
    public boolean pvp() {
        return true;
    }

    @HostAccess.Export
    public double randomTickSpeed() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.RANDOM_TICK_SPEED);
    }

    @HostAccess.Export
    public boolean recipesUnlock() {
        return false;
    }

    @HostAccess.Export
    public boolean respawnBlocksExplode() {
        return true;
    }

    @HostAccess.Export
    public boolean sendCommandFeedback() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.SEND_COMMAND_FEEDBACK);
    }

    @HostAccess.Export
    public boolean showBorderEffect() {
        return true;
    }

    @HostAccess.Export
    public boolean showCoordinates() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.REDUCED_DEBUG_INFO) == false;
    }

    @HostAccess.Export
    public boolean showDaysPlayed() {
        return true;
    }

    @HostAccess.Export
    public boolean showDeathMessages() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.SHOW_DEATH_MESSAGES);
    }

    @HostAccess.Export
    public boolean showRecipeMessages() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.SHOW_ADVANCEMENT_MESSAGES);
    }

    @HostAccess.Export
    public boolean showTags() {
        return true;
    }

    @HostAccess.Export
    public double spawnRadius() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.RESPAWN_RADIUS);
    }

    @HostAccess.Export
    public boolean tntExplodes() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.TNT_EXPLODES);
    }

    @HostAccess.Export
    public boolean tntExplosionDropDecay() {
        return getRules().get(net.minecraft.world.level.gamerules.GameRules.TNT_EXPLOSION_DROP_DECAY);
    }
}
