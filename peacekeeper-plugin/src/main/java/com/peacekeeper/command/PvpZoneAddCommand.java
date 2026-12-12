package com.peacekeeper.command;

import com.peacekeeper.PeacekeeperPlugin;
import com.peacekeeper.zone.ZoneManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PvpZoneAddCommand implements CommandExecutor {

    private final PeacekeeperPlugin plugin;
    private final ZoneManager zoneManager;

    public PvpZoneAddCommand(PeacekeeperPlugin plugin, ZoneManager zoneManager) {
        this.plugin = plugin;
        this.zoneManager = zoneManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        if (args.length < 7) {
            player.sendMessage("§cUsage: /pvpzone_add <name> <x1> <y1> <z1> <x2> <y2> <z2>");
            return true;
        }

        String name = args[0];
        try {
            double x1 = Double.parseDouble(args[1]);
            double y1 = Double.parseDouble(args[2]);
            double z1 = Double.parseDouble(args[3]);
            double x2 = Double.parseDouble(args[4]);
            double y2 = Double.parseDouble(args[5]);
            double z2 = Double.parseDouble(args[6]);

            World world = player.getWorld();
            Location p1 = new Location(world, x1, y1, z1);
            Location p2 = new Location(world, x2, y2, z2);

            zoneManager.addZone(name, p1, p2);
            player.sendMessage("§aSuccessfully added zone '" + name + "'.");
        } catch (NumberFormatException e) {
            player.sendMessage("§cError parsing coordinates: " + e.getMessage());
        }
        return true;
    }
}
