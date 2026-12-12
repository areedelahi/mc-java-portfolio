package com.claims.data;

import org.bukkit.Location;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ClaimData {

    private final String id; 
    private final String worldName;
    private final int minX, minY, minZ;
    private final int maxX, maxY, maxZ;

    private final UUID ownerUUID;
    private String ownerName;

    private boolean allowEntry;
    private boolean allowBuild;
    private boolean allowPickup;

    private final Set<UUID> entryWhitelist = new HashSet<>();
    private final Set<UUID> buildWhitelist = new HashSet<>();
    private final Set<UUID> pickupWhitelist = new HashSet<>();

    public ClaimData(String id, String worldName, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, 
                     UUID ownerUUID, String ownerName, boolean allowEntry, boolean allowBuild, boolean allowPickup) {
        this.id = id;
        this.worldName = worldName;
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
        this.ownerUUID = ownerUUID;
        this.ownerName = ownerName;
        this.allowEntry = allowEntry;
        this.allowBuild = allowBuild;
        this.allowPickup = allowPickup;
    }

    public String getId() {
        return id;
    }

    public String getWorldName() {
        return worldName;
    }

    public int getMinX() { return minX; }
    public int getMinY() { return minY; }
    public int getMinZ() { return minZ; }
    public int getMaxX() { return maxX; }
    public int getMaxY() { return maxY; }
    public int getMaxZ() { return maxZ; }

    public boolean contains(Location loc) {
        if (loc == null || loc.getWorld() == null) return false;
        if (!loc.getWorld().getName().equals(worldName)) return false;

        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();

        return x >= minX && x <= maxX &&
               y >= minY && y <= maxY &&
               z >= minZ && z <= maxZ;
    }

    public UUID getOwnerUUID() {
        return ownerUUID;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public boolean isAllowEntry() { return allowEntry; }
    public void setAllowEntry(boolean allowEntry) { this.allowEntry = allowEntry; }

    public boolean isAllowBuild() { return allowBuild; }
    public void setAllowBuild(boolean allowBuild) { this.allowBuild = allowBuild; }

    public boolean isAllowPickup() { return allowPickup; }
    public void setAllowPickup(boolean allowPickup) { this.allowPickup = allowPickup; }

    public Set<UUID> getEntryWhitelist() { return entryWhitelist; }
    public Set<UUID> getBuildWhitelist() { return buildWhitelist; }
    public Set<UUID> getPickupWhitelist() { return pickupWhitelist; }

    public boolean isPlayerAllowedEntry(UUID playerUUID) {
        if (playerUUID.equals(ownerUUID)) return true;
        if (allowEntry) return true;
        return entryWhitelist.contains(playerUUID);
    }

    public boolean isPlayerAllowedBuild(UUID playerUUID) {
        if (playerUUID.equals(ownerUUID)) return true;
        if (allowBuild) return true;
        return buildWhitelist.contains(playerUUID);
    }

    public boolean isPlayerAllowedPickup(UUID playerUUID) {
        if (playerUUID.equals(ownerUUID)) return true;
        if (allowPickup) return true;
        return pickupWhitelist.contains(playerUUID);
    }

    public void togglePlayerEntry(UUID playerUUID) {
        if (entryWhitelist.contains(playerUUID)) entryWhitelist.remove(playerUUID);
        else entryWhitelist.add(playerUUID);
    }

    public void togglePlayerBuild(UUID playerUUID) {
        if (buildWhitelist.contains(playerUUID)) buildWhitelist.remove(playerUUID);
        else buildWhitelist.add(playerUUID);
    }

    public void togglePlayerPickup(UUID playerUUID) {
        if (pickupWhitelist.contains(playerUUID)) pickupWhitelist.remove(playerUUID);
        else pickupWhitelist.add(playerUUID);
    }
}
