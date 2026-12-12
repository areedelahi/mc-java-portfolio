package com.claims.listeners;

import com.claims.ClaimsPlugin;
import com.claims.data.ClaimData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.Material;

public class ClaimProtectionListener implements Listener {

    private final ClaimsPlugin plugin;

    public ClaimProtectionListener(ClaimsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("claims.bypass")) return;

        ClaimData claim = plugin.getClaimDataManager().getClaimAt(event.getBlock().getLocation());
        if (claim == null) return;

        if (!claim.isPlayerAllowedBuild(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("not-allowed-build"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("claims.bypass")) return;

        ClaimData claim = plugin.getClaimDataManager().getClaimAt(event.getBlock().getLocation());
        if (claim == null) return;

        if (!claim.isPlayerAllowedBuild(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("not-allowed-build"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("claims.bypass")) return;

        ClaimData claim = plugin.getClaimDataManager().getClaimAt(event.getBlock().getLocation());
        if (claim == null) return;

        if (!claim.isPlayerAllowedBuild(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("not-allowed-build"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBucketFill(PlayerBucketFillEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("claims.bypass")) return;

        ClaimData claim = plugin.getClaimDataManager().getClaimAt(event.getBlock().getLocation());
        if (claim == null) return;

        if (!claim.isPlayerAllowedBuild(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("not-allowed-build"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHangingBreak(HangingBreakByEntityEvent event) {
        if (!(event.getRemover() instanceof Player player)) return;
        if (player.hasPermission("claims.bypass")) return;

        ClaimData claim = plugin.getClaimDataManager().getClaimAt(event.getEntity().getLocation());
        if (claim == null) return;

        if (!claim.isPlayerAllowedBuild(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("not-allowed-build"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHangingPlace(HangingPlaceEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.hasPermission("claims.bypass")) return;

        ClaimData claim = plugin.getClaimDataManager().getClaimAt(event.getEntity().getLocation());
        if (claim == null) return;

        if (!claim.isPlayerAllowedBuild(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("not-allowed-build"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null) return;
        Player player = event.getPlayer();
        if (player.hasPermission("claims.bypass")) return;

        ClaimData claim = plugin.getClaimDataManager().getClaimAt(event.getClickedBlock().getLocation());
        if (claim == null) return;

        Material blockType = event.getClickedBlock().getType();

        if (isProtectedInteraction(blockType)) {
            if (!claim.isPlayerAllowedBuild(player.getUniqueId())) {
                event.setCancelled(true);
                player.sendMessage(plugin.msg("not-allowed-build"));
            }
        }
    }

    private boolean isProtectedInteraction(Material mat) {
        String name = mat.name();
        return name.contains("CHEST") || name.contains("FURNACE") || name.contains("HOPPER")
                || name.contains("DROPPER") || name.contains("DISPENSER") || name.contains("BARREL")
                || name.contains("SHULKER") || name.contains("ANVIL") || name.contains("BEACON")
                || name.contains("BREWING") || name.contains("ENCHANTING")
                || name.contains("DOOR") || name.contains("GATE") || name.contains("TRAPDOOR")
                || name.contains("BUTTON") || name.contains("LEVER") || name.contains("REPEATER")
                || name.contains("COMPARATOR") || name.contains("NOTE_BLOCK") || name.contains("JUKEBOX")
                || name.contains("BELL") || name.contains("LECTERN") || name.contains("GRINDSTONE")
                || name.contains("STONECUTTER") || name.contains("LOOM") || name.contains("CARTOGRAPHY")
                || name.contains("SMITHING") || name.contains("CAMPFIRE")
                || mat == Material.CRAFTING_TABLE || mat == Material.FLOWER_POT;
    }
}
