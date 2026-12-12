package com.claims.commands;

import com.claims.ClaimsPlugin;
import com.claims.data.ClaimData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Map;

public class ClaimAdminCommand implements CommandExecutor {

    private final ClaimsPlugin plugin;

    public ClaimAdminCommand(ClaimsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("claims.admin")) {
            sender.sendMessage(plugin.msg("no-permission"));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload":
                plugin.reloadConfig();
                sender.sendMessage("§aClaimsPlugin configuration reloaded.");
                break;

            case "remove":
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /claimadmin remove <id>");
                    return true;
                }
                String id = args[1];
                ClaimData claim = plugin.getClaimDataManager().getClaimById(id);

                if (claim == null) {
                    sender.sendMessage("§cNo claim found with that ID.");
                    return true;
                }

                plugin.getClaimDataManager().removeClaim(id);
                sender.sendMessage("§aClaim removed successfully.");
                break;

            case "list":
                Map<String, ClaimData> allClaims = plugin.getClaimDataManager().getAllClaims();
                if (allClaims.isEmpty()) {
                    sender.sendMessage("§eNo claims found on the server.");
                    return true;
                }

                sender.sendMessage("§e--- All Claims (" + allClaims.size() + ") ---");
                for (ClaimData c : allClaims.values()) {
                    sender.sendMessage("§f" + c.getOwnerName() + " §8- §7ID: " + c.getId() + " §8[" + c.getMinX() + ", " + c.getMinZ() + " to " + c.getMaxX() + ", " + c.getMaxZ() + "]");
                }
                break;

            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§e=== Claims Admin ===");
        sender.sendMessage("§6/claimadmin reload §7- Reload config");
        sender.sendMessage("§6/claimadmin remove <id> §7- Delete a claim");
        sender.sendMessage("§6/claimadmin list §7- List all claims");
    }
}
