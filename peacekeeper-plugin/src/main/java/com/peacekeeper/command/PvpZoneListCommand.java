package com.peacekeeper.command;

import com.peacekeeper.PeacekeeperPlugin;
import com.peacekeeper.zone.PvpZone;
import com.peacekeeper.zone.ZoneManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class PvpZoneListCommand implements CommandExecutor {

    private final PeacekeeperPlugin plugin;
    private final ZoneManager zoneManager;

    public PvpZoneListCommand(PeacekeeperPlugin plugin, ZoneManager zoneManager) {
        this.plugin = plugin;
        this.zoneManager = zoneManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        List<PvpZone> zones = zoneManager.getZones();
        if (zones.isEmpty()) {
            player.sendMessage("§eNo PVP zones exist.");
            return true;
        }

        player.sendMessage("§6--- PVP Zones ---");
        for (PvpZone zone : zones) {

            player.sendMessage(String.format(
                    "§e- %s §7(%d,%d,%d to %d,%d,%d) [%s]",
                    zone.name(),
                    Math.round(zone.minX()), Math.round(zone.minY()), Math.round(zone.minZ()),
                    Math.round(zone.maxX()), Math.round(zone.maxY()), Math.round(zone.maxZ()),
                    zone.world()
            ));
        }
        return true;
    }
}
