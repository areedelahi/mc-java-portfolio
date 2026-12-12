package com.peacekeeper.command;

import com.peacekeeper.PeacekeeperPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PvpToggleCommand implements CommandExecutor {

    private final PeacekeeperPlugin plugin;

    public PvpToggleCommand(PeacekeeperPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        boolean isDisabled = plugin.isAddonDisabled();
        boolean newState = !isDisabled;
        plugin.setAddonDisabled(newState);

        player.sendMessage(
                "§ePVP Manager Addon is now "
                + (newState
                        ? "§cDISABLED (Vanilla PVP allowed)"
                        : "§aENABLED (Addon rules apply)")
                + "."
        );
        return true;
    }
}
