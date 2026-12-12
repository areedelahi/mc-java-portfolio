package com.claims.listeners;

import com.claims.ClaimsPlugin;
import com.claims.data.ClaimData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;

public class PickupListener implements Listener {

    private final ClaimsPlugin plugin;

    public PickupListener(ClaimsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onItemPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.hasPermission("claims.bypass")) return;

        ClaimData claim = plugin.getClaimDataManager().getClaimAt(event.getItem().getLocation());
        if (claim == null) return;

        if (!claim.isPlayerAllowedPickup(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onXPPickup(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("claims.bypass")) return;

        ClaimData claim = plugin.getClaimDataManager().getClaimAt(player.getLocation());
        if (claim == null) return;

        if (!claim.isPlayerAllowedPickup(player.getUniqueId())) {
            event.setAmount(0);
        }
    }
}
