package com.claims.data;

import com.claims.ClaimsPlugin;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Level;

public class ClaimDataManager {

    private final ClaimsPlugin plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;

    private final Map<String, ClaimData> claims = new HashMap<>();
    private final Map<UUID, String> ownerClaims = new HashMap<>();

    public ClaimDataManager(ClaimsPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "claims.yml");
    }

    public void loadAll() {
        claims.clear();
        ownerClaims.clear();

        if (!dataFile.exists()) {
            return;
        }

        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        ConfigurationSection claimsSec = dataConfig.getConfigurationSection("claims");
        if (claimsSec == null) return;

        for (String key : claimsSec.getKeys(false)) {
            ConfigurationSection cs = claimsSec.getConfigurationSection(key);
            if (cs == null) continue;

            String worldName = cs.getString("world", "world");
            int minX = cs.getInt("minX");
            int minY = cs.getInt("minY");
            int minZ = cs.getInt("minZ");
            int maxX = cs.getInt("maxX");
            int maxY = cs.getInt("maxY");
            int maxZ = cs.getInt("maxZ");

            UUID ownerUUID = UUID.fromString(cs.getString("ownerUUID"));
            String ownerName = cs.getString("ownerName", "Unknown");
            boolean allowEntry = cs.getBoolean("allowEntry", true);
            boolean allowBuild = cs.getBoolean("allowBuild", false);
            boolean allowPickup = cs.getBoolean("allowPickup", false);

            ClaimData claim = new ClaimData(key, worldName, minX, minY, minZ, maxX, maxY, maxZ, ownerUUID, ownerName,
                    allowEntry, allowBuild, allowPickup);

            loadUUIDSet(cs, "entryWhitelist", claim.getEntryWhitelist());
            loadUUIDSet(cs, "buildWhitelist", claim.getBuildWhitelist());
            loadUUIDSet(cs, "pickupWhitelist", claim.getPickupWhitelist());

            claims.put(key, claim);
            ownerClaims.put(ownerUUID, key);
        }

        plugin.getLogger().info("Loaded " + claims.size() + " claim(s).");
    }

    private void loadUUIDSet(ConfigurationSection cs, String path, Set<UUID> target) {
        List<String> list = cs.getStringList(path);
        for (String s : list) {
            try { target.add(UUID.fromString(s)); } catch (IllegalArgumentException ignored) {}
        }
    }

    public void saveAll() {
        dataConfig = new YamlConfiguration();

        for (Map.Entry<String, ClaimData> entry : claims.entrySet()) {
            String key = entry.getKey();
            ClaimData claim = entry.getValue();
            String path = "claims." + key;

            dataConfig.set(path + ".world", claim.getWorldName());
            dataConfig.set(path + ".minX", claim.getMinX());
            dataConfig.set(path + ".minY", claim.getMinY());
            dataConfig.set(path + ".minZ", claim.getMinZ());
            dataConfig.set(path + ".maxX", claim.getMaxX());
            dataConfig.set(path + ".maxY", claim.getMaxY());
            dataConfig.set(path + ".maxZ", claim.getMaxZ());
            dataConfig.set(path + ".ownerUUID", claim.getOwnerUUID().toString());
            dataConfig.set(path + ".ownerName", claim.getOwnerName());
            dataConfig.set(path + ".allowEntry", claim.isAllowEntry());
            dataConfig.set(path + ".allowBuild", claim.isAllowBuild());
            dataConfig.set(path + ".allowPickup", claim.isAllowPickup());

            dataConfig.set(path + ".entryWhitelist", uuidsToStrings(claim.getEntryWhitelist()));
            dataConfig.set(path + ".buildWhitelist", uuidsToStrings(claim.getBuildWhitelist()));
            dataConfig.set(path + ".pickupWhitelist", uuidsToStrings(claim.getPickupWhitelist()));
        }

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save claims data!", e);
        }
    }

    private List<String> uuidsToStrings(Set<UUID> uuids) {
        List<String> list = new ArrayList<>();
        for (UUID uuid : uuids) { list.add(uuid.toString()); }
        return list;
    }

    public ClaimData getClaimAt(Location location) {
        if (location == null || location.getWorld() == null) return null;
        for (ClaimData claim : claims.values()) {
            if (claim.contains(location)) {
                return claim;
            }
        }
        return null;
    }

    public ClaimData getClaimById(String id) {
        return claims.get(id);
    }

    public ClaimData getClaimByOwner(UUID ownerUUID) {
        String key = ownerClaims.get(ownerUUID);
        if (key == null) return null;
        return claims.get(key);
    }

    public int getClaimCount(UUID ownerUUID) {
        return ownerClaims.containsKey(ownerUUID) ? 1 : 0;
    }

    public Map<String, ClaimData> getAllClaims() {
        return Collections.unmodifiableMap(claims);
    }

    public ClaimData createClaim(String worldName, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, UUID ownerUUID, String ownerName) {
        String key = UUID.randomUUID().toString();

        int maxClaims = plugin.getConfig().getInt("claims.max-claims-per-player", 1);
        if (getClaimCount(ownerUUID) >= maxClaims) {
            return null; 
        }

        boolean allowEntry = plugin.getConfig().getBoolean("permission-defaults.allow-entry", true);
        boolean allowBuild = plugin.getConfig().getBoolean("permission-defaults.allow-build", false);
        boolean allowPickup = plugin.getConfig().getBoolean("permission-defaults.allow-pickup", false);

        ClaimData claim = new ClaimData(key, worldName, minX, minY, minZ, maxX, maxY, maxZ, ownerUUID, ownerName,
                allowEntry, allowBuild, allowPickup);

        claims.put(key, claim);
        ownerClaims.put(ownerUUID, key);

        saveAll();
        return claim;
    }

    public boolean removeClaim(String id) {
        ClaimData claim = claims.remove(id);
        if (claim == null) return false;

        ownerClaims.remove(claim.getOwnerUUID());
        saveAll();
        return true;
    }

    public boolean removeClaimByOwner(UUID ownerUUID) {
        String key = ownerClaims.get(ownerUUID);
        if (key == null) return false;
        return removeClaim(key);
    }

    public void saveClaim(ClaimData claim) {
        saveAll();
    }
}
