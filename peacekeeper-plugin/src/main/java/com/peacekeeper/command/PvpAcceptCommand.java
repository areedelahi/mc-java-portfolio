package com.peacekeeper.command;

import com.peacekeeper.PeacekeeperPlugin;
import com.peacekeeper.combat.CombatManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PvpAcceptCommand implements CommandExecutor {

    private final PeacekeeperPlugin plugin;
    private final CombatManager combatManager;

    public PvpAcceptCommand(PeacekeeperPlugin plugin, CombatManager combatManager) {
        this.plugin = plugin;
        this.combatManager = combatManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        if (args.length > 0) {
            String hostName = args[0];
            if (combatManager.joinFfaRequest(hostName, player)) {
                plugin.getServer().broadcastMessage(
                        "§a[PVP] " + player.getName() + " joined " + hostName + "'s open PVP request!");
                return true;
            }

        }

        String requesterName = combatManager.getPendingRequester(player.getName());
        if (requesterName == null) {
            player.sendMessage("§cYou have no pending PVP requests.");
            return true;
        }

        Player sourcePlayer = plugin.getServer().getPlayerExact(requesterName);
        if (sourcePlayer == null) {
            player.sendMessage("§cThe player who requested PVP is no longer online.");
            combatManager.clearDuelRequest(player.getName());
            return true;
        }

        combatManager.clearDuelRequest(player.getName());
        combatManager.setCombatWith(sourcePlayer, player);
        sourcePlayer.sendMessage("§aPVP request accepted! You are now in combat with " + player.getName() + ".");
        player.sendMessage("§aPVP request accepted! You are now in combat with " + sourcePlayer.getName() + ".");
        return true;
    }
}
