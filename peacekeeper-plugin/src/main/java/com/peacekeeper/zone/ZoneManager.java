package com.peacekeeper.zone;

import com.peacekeeper.PeacekeeperPlugin;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ZoneManager {

    private final PeacekeeperPlugin plugin;
    private final File zonesFile;
    private final List<PvpZone> zones = new ArrayList<>();

    public ZoneManager(PeacekeeperPlugin plugin) {
        this.plugin = plugin;
        this.zonesFile = new File(plugin.getDataFolder(), "zones.yml");
        loadZones();
    }

    public boolean isInAnyPvpZone(Location location) {
        if (location == null || location.getWorld() == null) return false;
        String worldName = location.getWorld().getName();
        double x = location.getX();
        double y = location.getY();
        double z = location.getZ();

        for (PvpZone zone : zones) {
            if (!zone.world().equals(worldName)) continue;
            if (x >= zone.minX() && x <= zone.maxX()
                    && y >= zone.minY() && y <= zone.maxY()
                    && z >= zone.minZ() && z <= zone.maxZ()) {
                return true;
            }
        }
        return false;
    }

    public void addZone(String name, Location p1, Location p2) {

        zones.removeIf(z -> z.name().equalsIgnoreCase(name));
        zones.add(PvpZone.of(name, p1, p2));
        saveZones();
    }

    public boolean removeZone(String name) {
        boolean removed = zones.removeIf(z -> z.name().equalsIgnoreCase(name));
        if (removed) saveZones();
        return removed;
    }

    public List<PvpZone> getZones() {
        return List.copyOf(zones);
    }

    private void loadZones() {
        if (!zonesFile.exists()) return;

        FileConfiguration cfg = YamlConfiguration.loadConfiguration(zonesFile);
        var list = cfg.getMapList("zones");
        for (var map : list) {
            try {
                String name   = (String) map.get("name");
                String world  = (String) map.get("world");
                double minX = toDouble(map.get("minX"));
                double maxX = toDouble(map.get("maxX"));
                double minY = toDouble(map.get("minY"));
                double maxY = toDouble(map.get("maxY"));
                double minZ = toDouble(map.get("minZ"));
                double maxZ = toDouble(map.get("maxZ"));
                zones.add(new PvpZone(name, world, minX, maxX, minY, maxY, minZ, maxZ));
            } catch (Exception e) {
                plugin.getLogger().warning("Could not load zone entry: " + e.getMessage());
            }
        }
    }

    private void saveZones() {
        FileConfiguration cfg = new YamlConfiguration();
        List<java.util.Map<String, Object>> list = new ArrayList<>();
        for (PvpZone zone : zones) {
            java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("name",  zone.name());
            m.put("world", zone.world());
            m.put("minX",  zone.minX());
            m.put("maxX",  zone.maxX());
            m.put("minY",  zone.minY());
            m.put("maxY",  zone.maxY());
            m.put("minZ",  zone.minZ());
            m.put("maxZ",  zone.maxZ());
            list.add(m);
        }
        cfg.set("zones", list);
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            cfg.save(zonesFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save zones.yml: " + e.getMessage());
        }
    }

    private static double toDouble(Object o) {
        if (o instanceof Number n) return n.doubleValue();
        return Double.parseDouble(o.toString());
    }
}
