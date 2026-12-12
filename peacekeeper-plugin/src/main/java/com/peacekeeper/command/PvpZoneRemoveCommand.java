package com.peacekeeper.command;

import com.peacekeeper.PeacekeeperPlugin;
import com.peacekeeper.zone.ZoneManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PvpZoneRemoveCommand implements CommandExecutor {

    private final PeacekeeperPlugin plugin;
    private final ZoneManager zoneManager;

    public PvpZoneRemoveCommand(PeacekeeperPlugin plugin, ZoneManager zoneManager) {
        this.plugin = plugin;
        this.zoneManager = zoneManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        if (args.length < 1) {
            player.sendMessage("§cUsage: /pvpzone_remove <name>");
            return true;
        }

        String name = args[0];
        if (zoneManager.removeZone(name)) {
            player.sendMessage("§aSuccessfully removed zone '" + name + "'.");
        } else {
            player.sendMessage("§cZone '" + name + "' not found.");
        }
        return true;
    }
}
