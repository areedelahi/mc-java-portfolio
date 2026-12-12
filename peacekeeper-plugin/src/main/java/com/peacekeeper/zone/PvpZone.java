package com.peacekeeper.zone;

import org.bukkit.Location;

public record PvpZone(
        String name,
        String world,
        double minX, double maxX,
        double minY, double maxY,
        double minZ, double maxZ
) {

    public static PvpZone of(String name, Location p1, Location p2) {
        String world = p1.getWorld().getName();
        return new PvpZone(
                name, world,
                Math.min(p1.getX(), p2.getX()), Math.max(p1.getX(), p2.getX()),
                Math.min(p1.getY(), p2.getY()), Math.max(p1.getY(), p2.getY()),
                Math.min(p1.getZ(), p2.getZ()), Math.max(p1.getZ(), p2.getZ())
        );
    }
}
