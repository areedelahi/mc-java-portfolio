package com.peacekeeper.command;

import com.peacekeeper.PeacekeeperPlugin;
import com.peacekeeper.combat.CombatManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PvpCommand implements CommandExecutor {

    private final PeacekeeperPlugin plugin;
    private final CombatManager combatManager;

    public PvpCommand(PeacekeeperPlugin plugin, CombatManager combatManager) {
        this.plugin = plugin;
        this.combatManager = combatManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player sourcePlayer)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        if (args.length == 0) {
            combatManager.openFfaRequest(sourcePlayer);
            plugin.getServer().broadcastMessage(
                    "§a[PVP] " + sourcePlayer.getName()
                    + " has opened a Free-For-All request! Type /pvp_accept "
                    + sourcePlayer.getName() + " to join it!");
            return true;
        }

        String targetName = args[0];

        Player targetPlayer = null;
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            if (p.getName().equalsIgnoreCase(targetName)) {
                targetPlayer = p;
                break;
            }
        }

        if (targetPlayer == null) {
            sourcePlayer.sendMessage("§cPlayer " + targetName + " not found.");
            return true;
        }

        if (targetPlayer.equals(sourcePlayer)) {
            sourcePlayer.sendMessage("§cYou cannot challenge yourself.");
            return true;
        }

        combatManager.sendDuelRequest(sourcePlayer, targetPlayer);
        sourcePlayer.sendMessage("§eRequest sent to " + targetPlayer.getName() + "! They have 60 seconds to accept.");
        targetPlayer.sendMessage("§eYou received a PVP request from " + sourcePlayer.getName()
                + "! Type /pvp_accept to accept it and start combat.");
        return true;
    }
}
