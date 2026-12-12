package com.claims.gui;

import com.claims.ClaimsPlugin;
import com.claims.data.ClaimData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;

public class PermissionGUI {

    public static final String MAIN_TITLE = ChatColor.DARK_GREEN + "✦ " + ChatColor.GREEN + "Claim Permissions" + ChatColor.DARK_GREEN + " ✦";
    public static final String PLAYER_TITLE_PREFIX = ChatColor.DARK_AQUA + "⚙ " + ChatColor.AQUA + "Perms: " + ChatColor.WHITE;
    public static final String PLAYER_LIST_TITLE = ChatColor.GOLD + "✦ " + ChatColor.YELLOW + "Select Player" + ChatColor.GOLD + " ✦";

    public static void openMainMenu(Player player, ClaimData claim) {
        Inventory inv = Bukkit.createInventory(null, 27, MAIN_TITLE);

        ItemStack border = createItem(Material.BLACK_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, border);
        }

        inv.setItem(10, createToggleItem(
                Material.IRON_DOOR,
                ChatColor.YELLOW + "⛨ Allow Entry",
                claim.isAllowEntry(),
                "Controls whether ALL players",
                "can enter your claimed chunk.",
                "",
                ChatColor.GRAY + "Left-Click: " + ChatColor.WHITE + "Toggle"
        ));

        inv.setItem(12, createToggleItem(
                Material.DIAMOND_PICKAXE,
                ChatColor.YELLOW + "⛏ Allow Building",
                claim.isAllowBuild(),
                "Controls whether ALL players",
                "can break/place blocks.",
                "",
                ChatColor.GRAY + "Left-Click: " + ChatColor.WHITE + "Toggle"
        ));

        inv.setItem(14, createToggleItem(
                Material.EXPERIENCE_BOTTLE,
                ChatColor.YELLOW + "✧ Allow Pickup",
                claim.isAllowPickup(),
                "Controls whether ALL players",
                "can pick up items and XP.",
                "",
                ChatColor.GRAY + "Left-Click: " + ChatColor.WHITE + "Toggle"
        ));

        inv.setItem(16, createItem(
                Material.PLAYER_HEAD,
                ChatColor.AQUA + "☻ Player Permissions",
                ChatColor.GRAY + "Manage permissions for",
                ChatColor.GRAY + "individual players.",
                "",
                ChatColor.GRAY + "Left-Click: " + ChatColor.WHITE + "Open"
        ));

        inv.setItem(22, createItem(
                Material.OAK_SIGN,
                ChatColor.GREEN + "ℹ Claim Info",
                ChatColor.GRAY + "Bounds: " + ChatColor.WHITE + claim.getMinX() + "," + claim.getMinY() + "," + claim.getMinZ() + " to " + claim.getMaxX() + "," + claim.getMaxY() + "," + claim.getMaxZ(),
                ChatColor.GRAY + "World: " + ChatColor.WHITE + claim.getWorldName()
        ));

        player.openInventory(inv);
    }

    public static void openPlayerListMenu(Player owner, ClaimData claim) {

        Set<UUID> knownPlayers = new LinkedHashSet<>();
        knownPlayers.addAll(claim.getEntryWhitelist());
        knownPlayers.addAll(claim.getBuildWhitelist());
        knownPlayers.addAll(claim.getPickupWhitelist());

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!p.getUniqueId().equals(owner.getUniqueId())) {
                knownPlayers.add(p.getUniqueId());
            }
        }

        int size = Math.min(54, Math.max(27, ((knownPlayers.size() + 9) / 9) * 9));
        Inventory inv = Bukkit.createInventory(null, size, PLAYER_LIST_TITLE);

        ItemStack border = createItem(Material.ORANGE_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 9; i++) inv.setItem(i, border);
        for (int i = size - 9; i < size; i++) inv.setItem(i, border);

        inv.setItem(size - 5, createItem(Material.ARROW, ChatColor.RED + "← Back to Main Menu"));

        int slot = 9;
        for (UUID uuid : knownPlayers) {
            if (slot >= size - 9) break;

            String playerName = Bukkit.getOfflinePlayer(uuid).getName();
            if (playerName == null) playerName = uuid.toString().substring(0, 8);

            boolean hasEntry = claim.getEntryWhitelist().contains(uuid);
            boolean hasBuild = claim.getBuildWhitelist().contains(uuid);
            boolean hasPickup = claim.getPickupWhitelist().contains(uuid);

            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(Bukkit.getOfflinePlayer(uuid));
            meta.setDisplayName(ChatColor.AQUA + playerName);
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Entry: " + (hasEntry ? ChatColor.GREEN + "✔" : ChatColor.RED + "✘"),
                    ChatColor.GRAY + "Build: " + (hasBuild ? ChatColor.GREEN + "✔" : ChatColor.RED + "✘"),
                    ChatColor.GRAY + "Pickup: " + (hasPickup ? ChatColor.GREEN + "✔" : ChatColor.RED + "✘"),
                    "",
                    ChatColor.GRAY + "Left-Click: " + ChatColor.WHITE + "Manage"
            ));
            head.setItemMeta(meta);

            inv.setItem(slot, head);
            slot++;
        }

        owner.openInventory(inv);
    }

    public static void openPlayerPermMenu(Player owner, ClaimData claim, UUID targetUUID, String targetName) {
        String title = PLAYER_TITLE_PREFIX + targetName;
        Inventory inv = Bukkit.createInventory(null, 27, title);

        ItemStack border = createItem(Material.CYAN_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 27; i++) inv.setItem(i, border);

        boolean hasEntry = claim.getEntryWhitelist().contains(targetUUID);
        boolean hasBuild = claim.getBuildWhitelist().contains(targetUUID);
        boolean hasPickup = claim.getPickupWhitelist().contains(targetUUID);

        inv.setItem(10, createToggleItem(
                Material.IRON_DOOR,
                ChatColor.YELLOW + "⛨ Entry for " + targetName,
                hasEntry,
                "Allow this player to enter",
                "your claimed chunk.",
                "",
                ChatColor.GRAY + "Left-Click: " + ChatColor.WHITE + "Toggle"
        ));

        inv.setItem(12, createToggleItem(
                Material.DIAMOND_PICKAXE,
                ChatColor.YELLOW + "⛏ Build for " + targetName,
                hasBuild,
                "Allow this player to break",
                "and place blocks.",
                "",
                ChatColor.GRAY + "Left-Click: " + ChatColor.WHITE + "Toggle"
        ));

        inv.setItem(14, createToggleItem(
                Material.EXPERIENCE_BOTTLE,
                ChatColor.YELLOW + "✧ Pickup for " + targetName,
                hasPickup,
                "Allow this player to pick",
                "up items and XP.",
                "",
                ChatColor.GRAY + "Left-Click: " + ChatColor.WHITE + "Toggle"
        ));

        inv.setItem(22, createItem(Material.ARROW, ChatColor.RED + "← Back to Player List"));

        owner.openInventory(inv);
    }

    private static ItemStack createToggleItem(Material material, String name, boolean enabled, String... loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);

        List<String> lore = new ArrayList<>();
        lore.add(enabled ? ChatColor.GREEN + "● ENABLED" : ChatColor.RED + "● DISABLED");
        lore.add("");
        for (String line : loreLines) {
            lore.add(ChatColor.GRAY + line);
        }

        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack createItem(Material material, String name, String... loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);

        if (loreLines.length > 0) {
            List<String> lore = new ArrayList<>();
            for (String line : loreLines) {
                lore.add(line);
            }
            meta.setLore(lore);
        }

        item.setItemMeta(meta);
        return item;
    }
}
