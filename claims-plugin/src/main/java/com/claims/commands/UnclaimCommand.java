package com.claims.commands;

import com.claims.ClaimsPlugin;
import com.claims.data.ClaimData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class UnclaimCommand implements CommandExecutor {

    private final ClaimsPlugin plugin;

    public UnclaimCommand(ClaimsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        ClaimData claim = plugin.getClaimDataManager().getClaimByOwner(player.getUniqueId());

        if (claim == null) {
            player.sendMessage(plugin.msg("not-your-claim"));
            return true;
        }

        plugin.getClaimDataManager().removeClaim(claim.getId());

        player.sendMessage(plugin.msg("chunk-unclaimed"));
        return true;
    }
}
