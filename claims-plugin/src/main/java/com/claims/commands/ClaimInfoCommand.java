package com.claims.commands;

import com.claims.ClaimsPlugin;
import com.claims.data.ClaimData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ClaimInfoCommand implements CommandExecutor {

    private final ClaimsPlugin plugin;

    public ClaimInfoCommand(ClaimsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        ClaimData claim = plugin.getClaimDataManager().getClaimAt(player.getLocation());

        if (claim == null) {
            player.sendMessage(plugin.msg("not-in-claim"));
            return true;
        }

        player.sendMessage(ClaimsPlugin.color("&8&m          &r &6✦ Claim Info ✦ &8&m          "));
        player.sendMessage(ClaimsPlugin.color("&7 Owner: &f" + claim.getOwnerName()));
        player.sendMessage(ClaimsPlugin.color("&7 Location: &f" + claim.getMinX() + "," + claim.getMinY() + "," + claim.getMinZ() + " to " + claim.getMaxX() + "," + claim.getMaxY() + "," + claim.getMaxZ()));
        player.sendMessage(ClaimsPlugin.color("&7 Entry: " + (claim.isAllowEntry() ? "&aPublic" : "&cRestricted")));
        player.sendMessage(ClaimsPlugin.color("&7 Build: " + (claim.isAllowBuild() ? "&aPublic" : "&cRestricted")));
        player.sendMessage(ClaimsPlugin.color("&7 Pickup: " + (claim.isAllowPickup() ? "&aPublic" : "&cRestricted")));
        player.sendMessage(ClaimsPlugin.color("&8&m                                        "));

        return true;
    }
}
