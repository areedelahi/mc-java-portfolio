package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockWorldWrapper {

    public final net.minecraft.server.MinecraftServer server;

    @HostAccess.Export
    public final BedrockWorldAfterEventsWrapper afterEvents = new BedrockWorldAfterEventsWrapper();

    @HostAccess.Export
    public final BedrockWorldBeforeEventsWrapper beforeEvents = new BedrockWorldBeforeEventsWrapper();

    @HostAccess.Export
    public final BedrockGameRulesWrapper gameRules;

    @HostAccess.Export
    public final BedrockScoreboardWrapper scoreboard;

    public BedrockWorldWrapper(net.minecraft.server.MinecraftServer server) {
        this.server = server;
        if (server != null) {
            this.gameRules = new BedrockGameRulesWrapper(server);
            this.scoreboard = new BedrockScoreboardWrapper(server.getScoreboard());
        } else {
            this.gameRules = null;
            this.scoreboard = null;
        }
    }

    @HostAccess.Export
    public boolean isHardcore() {
        return this.server.isHardcore();
    }

    @HostAccess.Export
    public Object primitiveShapesManager() {
        throw new UnsupportedOperationException("World.primitiveShapesManager not implemented");
    }

    @HostAccess.Export
    public String seed() {
        return String.valueOf(this.server.getWorldGenSettings().options().seed());
    }

    @HostAccess.Export
    public Object structureManager() {
        throw new UnsupportedOperationException("Structures not supported");
    }

    @HostAccess.Export
    public Object tickingAreaManager() {
        throw new UnsupportedOperationException("World.tickingAreaManager not implemented");
    }

    @HostAccess.Export
    public void clearDynamicProperties() {
        // Bridge limitation
    }

    @HostAccess.Export
    public double getAbsoluteTime() {
        return this.server.getWorldData().overworldData().getGameTime();
    }

    @HostAccess.Export
    public Object getAimAssist() {
        throw new UnsupportedOperationException("World.getAimAssist not implemented");
    }

    @HostAccess.Export
    public Object getAllPlayers() {
        return this.server.getPlayerList().getPlayers().stream().map(p -> new BedrockPlayerWrapper(p)).toArray();
    }

    @HostAccess.Export
    public double getDay() {
        return this.server.getWorldData().overworldData().getGameTime() / 24000L;
    }

    @HostAccess.Export
    public Object getDefaultSpawnLocation() {
        net.minecraft.world.level.storage.LevelData.RespawnData respawn =
            this.server.getWorldData().overworldData().getRespawnData();
        if (respawn != null) {
            net.minecraft.core.BlockPos spawn = respawn.pos();
            return new BedrockVector3Wrapper(spawn.getX(), spawn.getY(), spawn.getZ());
        }
        return null;
    }

    @HostAccess.Export
    public Object getDifficulty() {
        return this.server.getWorldData().getDifficulty().getSerializedName();
    }

    @HostAccess.Export
    public Object getDimension(String dimensionId) {
        return new BedrockDimensionWrapper(this.server.getLevel(dimensionId.equals("minecraft:the_end") ? net.minecraft.world.level.Level.END : dimensionId.equals("minecraft:nether") ? net.minecraft.world.level.Level.NETHER : net.minecraft.world.level.Level.OVERWORLD));
    }

    @HostAccess.Export
    public Object getDynamicProperty(String identifier) {
        String key = "world";
        java.util.Map<String, Object> props = net.bedrockapi.BedrockScriptManager.DYNAMIC_PROPERTIES.get(key);
        return props != null ? props.get(identifier) : null;
    }

    @HostAccess.Export
    public Object getDynamicPropertyIds() {
        String key = "world";
        java.util.Map<String, Object> props = net.bedrockapi.BedrockScriptManager.DYNAMIC_PROPERTIES.get(key);
        return props != null ? new java.util.ArrayList<>(props.keySet()) : new java.util.ArrayList<>();
    }

    @HostAccess.Export
    public double getDynamicPropertyTotalByteCount() {
        return 0;
    }

    @HostAccess.Export
    public Object getEntity(String id) {
        java.util.UUID uuid;
        try { uuid = java.util.UUID.fromString(id); } catch (IllegalArgumentException e) { return null; }
        for (net.minecraft.server.level.ServerLevel level : this.server.getAllLevels()) {
            net.minecraft.world.entity.Entity entity = level.getEntity(uuid);
            if (entity != null) return new BedrockEntityWrapper(entity);
        }
        return null;
    }

    @HostAccess.Export
    public Object getLootTableManager() {
        throw new UnsupportedOperationException("World.getLootTableManager not implemented");
    }

    @HostAccess.Export
    public Object getMoonPhase() {
        // Tick cycle
        long gameTime = this.server.getWorldData().overworldData().getGameTime();
        return (int)((gameTime / 24000L) % 8);
    }

    @HostAccess.Export
    public String getPackSettings() {
        throw new UnsupportedOperationException("World.getPackSettings not implemented");
    }

    @HostAccess.Export
    public Object getPlayers(Object options) {
        return this.server.getPlayerList().getPlayers().stream()
            .map(p -> new BedrockPlayerWrapper(p)).toArray();
    }

    @HostAccess.Export
    public double getTimeOfDay() {
        return this.server.getWorldData().overworldData().getGameTime() % 24000L;
    }

    @HostAccess.Export
    public void playMusic(String trackId, Object musicOptions) {
        throw new UnsupportedOperationException("World.playMusic not implemented");
    }

    @HostAccess.Export
    public void queueMusic(String trackId, Object musicOptions) {
        throw new UnsupportedOperationException("World.queueMusic not implemented");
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
        for (net.minecraft.server.level.ServerPlayer p : this.server.getPlayerList().getPlayers()) {
            p.sendSystemMessage(net.minecraft.network.chat.Component.literal(str));
        }
    }

    @HostAccess.Export
    public void setAbsoluteTime(double absoluteTime) {
        long current = this.server.getWorldData().overworldData().getGameTime();
        long diff = (long)absoluteTime - current;
        this.server.getWorldData().overworldData().setGameTime(current + diff);
    }

    @HostAccess.Export
    public void setDefaultSpawnLocation(Object spawnLocation) {
        if (spawnLocation instanceof BedrockVector3Wrapper v) {
            net.minecraft.world.level.storage.LevelData.RespawnData rd =
                net.minecraft.world.level.storage.LevelData.RespawnData.of(
                    net.minecraft.world.level.Level.OVERWORLD,
                    new net.minecraft.core.BlockPos((int)v.x, (int)v.y, (int)v.z), 0f, 0f);
            this.server.getWorldData().overworldData().setSpawn(rd);
        }
    }

    @HostAccess.Export
    public void setDifficulty(Object difficulty) {
        if (difficulty instanceof String s) {
            net.minecraft.world.Difficulty d = net.minecraft.world.Difficulty.byName(s);
            if (d != null) this.server.setDifficulty(d, true);
        }
    }

    @HostAccess.Export
    public void setDynamicProperties(Object values) {
        // Bridge limitation
    }

    @HostAccess.Export
    public void setDynamicProperty(String identifier, Object value) {
        String key = "world";
        java.util.Map<String, Object> props = net.bedrockapi.BedrockScriptManager.DYNAMIC_PROPERTIES.computeIfAbsent(key, k -> new java.util.concurrent.ConcurrentHashMap<>());
        if (value == null || (value instanceof org.graalvm.polyglot.Value v && v.isNull())) {
            props.remove(identifier);
        } else {
            props.put(identifier, value);
        }
    }

    @HostAccess.Export
    public void setTimeOfDay(Object timeOfDay) {
        if (timeOfDay instanceof Number n) {
            long current = this.server.getWorldData().overworldData().getGameTime();
            long newTime = (current / 24000L) * 24000L + n.longValue();
            this.server.getWorldData().overworldData().setGameTime(newTime);
        }
    }

    @HostAccess.Export
    public void stopMusic() {
        throw new UnsupportedOperationException("World.stopMusic not implemented");
    }
}
