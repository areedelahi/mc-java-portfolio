package com.claims.listeners;

import com.claims.ClaimsPlugin;
import com.claims.data.ClaimData;
import com.claims.gui.PermissionGUI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.UUID;

public class PermissionGUIListener implements Listener {

    private final ClaimsPlugin plugin;

    public PermissionGUIListener(ClaimsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();

        if (title.equals(PermissionGUI.MAIN_TITLE)) {
            handleMainMenu(event, player);
        } else if (title.equals(PermissionGUI.PLAYER_LIST_TITLE)) {
            handlePlayerListMenu(event, player);
        } else if (title.startsWith(ChatColor.DARK_AQUA + "⚙ " + ChatColor.AQUA + "Perms: ")) {
            handlePlayerPermMenu(event, player);
        }
    }

    private void handleMainMenu(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        ClaimData claim = plugin.getClaimDataManager().getClaimByOwner(player.getUniqueId());
        if (claim == null) {
            player.closeInventory();
            player.sendMessage(plugin.msg("no-claim-owned"));
            return;
        }

        int slot = event.getRawSlot();

        switch (slot) {
            case 10 -> {

                claim.setAllowEntry(!claim.isAllowEntry());
                plugin.getClaimDataManager().saveClaim(claim);
                player.sendMessage(ClaimsPlugin.color("&8[&6Claims&8] &rEntry is now "
                        + (claim.isAllowEntry() ? "&a&lENABLED" : "&c&lDISABLED") + "&r for all players."));
                PermissionGUI.openMainMenu(player, claim);
            }
            case 12 -> {

                claim.setAllowBuild(!claim.isAllowBuild());
                plugin.getClaimDataManager().saveClaim(claim);
                player.sendMessage(ClaimsPlugin.color("&8[&6Claims&8] &rBuilding is now "
                        + (claim.isAllowBuild() ? "&a&lENABLED" : "&c&lDISABLED") + "&r for all players."));
                PermissionGUI.openMainMenu(player, claim);
            }
            case 14 -> {

                claim.setAllowPickup(!claim.isAllowPickup());
                plugin.getClaimDataManager().saveClaim(claim);
                player.sendMessage(ClaimsPlugin.color("&8[&6Claims&8] &rPickup is now "
                        + (claim.isAllowPickup() ? "&a&lENABLED" : "&c&lDISABLED") + "&r for all players."));
                PermissionGUI.openMainMenu(player, claim);
            }
            case 16 -> {

                PermissionGUI.openPlayerListMenu(player, claim);
            }
        }
    }

    private void handlePlayerListMenu(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        ClaimData claim = plugin.getClaimDataManager().getClaimByOwner(player.getUniqueId());
        if (claim == null) {
            player.closeInventory();
            return;
        }

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        if (clicked.getType() == Material.ARROW) {
            PermissionGUI.openMainMenu(player, claim);
            return;
        }

        if (clicked.getType() == Material.PLAYER_HEAD && clicked.getItemMeta() instanceof SkullMeta skullMeta) {
            if (skullMeta.getOwningPlayer() != null) {
                UUID targetUUID = skullMeta.getOwningPlayer().getUniqueId();
                String targetName = skullMeta.getOwningPlayer().getName();
                if (targetName == null) targetName = targetUUID.toString().substring(0, 8);
                PermissionGUI.openPlayerPermMenu(player, claim, targetUUID, targetName);
            }
        }
    }

    private void handlePlayerPermMenu(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        ClaimData claim = plugin.getClaimDataManager().getClaimByOwner(player.getUniqueId());
        if (claim == null) {
            player.closeInventory();
            return;
        }

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        if (clicked.getType() == Material.ARROW) {
            PermissionGUI.openPlayerListMenu(player, claim);
            return;
        }

        String title = event.getView().getTitle();
        String targetName = ChatColor.stripColor(title).replace("⚙ Perms: ", "").trim();

        UUID targetUUID = null;
        for (UUID uuid : getAllKnownPlayers(claim)) {
            String name = Bukkit.getOfflinePlayer(uuid).getName();
            if (name != null && name.equals(targetName)) {
                targetUUID = uuid;
                break;
            }
        }

        if (targetUUID == null) {

            Player target = Bukkit.getPlayerExact(targetName);
            if (target != null) {
                targetUUID = target.getUniqueId();
            } else {
                player.sendMessage(plugin.msg("player-not-found").replace("%player%", targetName));
                return;
            }
        }

        int slot = event.getRawSlot();
        switch (slot) {
            case 10 -> {
                claim.togglePlayerEntry(targetUUID);
                plugin.getClaimDataManager().saveClaim(claim);
                boolean allowed = claim.getEntryWhitelist().contains(targetUUID);
                player.sendMessage(ClaimsPlugin.color("&8[&6Claims&8] &rEntry for &f" + targetName
                        + " &ris now " + (allowed ? "&a&lALLOWED" : "&c&lDENIED") + "&r."));
                PermissionGUI.openPlayerPermMenu(player, claim, targetUUID, targetName);
            }
            case 12 -> {
                claim.togglePlayerBuild(targetUUID);
                plugin.getClaimDataManager().saveClaim(claim);
                boolean allowed = claim.getBuildWhitelist().contains(targetUUID);
                player.sendMessage(ClaimsPlugin.color("&8[&6Claims&8] &rBuild for &f" + targetName
                        + " &ris now " + (allowed ? "&a&lALLOWED" : "&c&lDENIED") + "&r."));
                PermissionGUI.openPlayerPermMenu(player, claim, targetUUID, targetName);
            }
            case 14 -> {
                claim.togglePlayerPickup(targetUUID);
                plugin.getClaimDataManager().saveClaim(claim);
                boolean allowed = claim.getPickupWhitelist().contains(targetUUID);
                player.sendMessage(ClaimsPlugin.color("&8[&6Claims&8] &rPickup for &f" + targetName
                        + " &ris now " + (allowed ? "&a&lALLOWED" : "&c&lDENIED") + "&r."));
                PermissionGUI.openPlayerPermMenu(player, claim, targetUUID, targetName);
            }
        }
    }

    private java.util.Set<UUID> getAllKnownPlayers(ClaimData claim) {
        java.util.Set<UUID> all = new java.util.HashSet<>();
        all.addAll(claim.getEntryWhitelist());
        all.addAll(claim.getBuildWhitelist());
        all.addAll(claim.getPickupWhitelist());
        return all;
    }
}
