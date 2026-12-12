package com.claims.listeners;

import com.claims.ClaimsPlugin;
import com.claims.data.ClaimData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class ClaimEntryListener implements Listener {

    private final ClaimsPlugin plugin;

    public ClaimEntryListener(ClaimsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {

        if (event.getFrom().getBlockX() == event.getTo().getBlockX()
                && event.getFrom().getBlockY() == event.getTo().getBlockY()
                && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }

        Player player = event.getPlayer();
        if (player.hasPermission("claims.bypass")) return;

        ClaimData toClaim = plugin.getClaimDataManager().getClaimAt(event.getTo());
        if (toClaim == null) return; 

        ClaimData fromClaim = plugin.getClaimDataManager().getClaimAt(event.getFrom());

        if (toClaim != fromClaim) {
            if (!toClaim.isPlayerAllowedEntry(player.getUniqueId())) {
                event.setCancelled(true);
                player.sendMessage(plugin.msg("not-allowed-entry"));
            }
        }
    }
}
