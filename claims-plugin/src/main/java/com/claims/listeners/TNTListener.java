package com.claims.listeners;

import com.claims.ClaimsPlugin;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;

public class TNTListener implements Listener {

    private final ClaimsPlugin plugin;

    public TNTListener(ClaimsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        if (!plugin.getConfig().getBoolean("tnt.disable-crafting", true)) return;
        ItemStack result = event.getRecipe() != null ? event.getRecipe().getResult() : null;
        if (result != null && result.getType() == Material.TNT) {
            event.getInventory().setResult(new ItemStack(Material.AIR));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCraftItem(CraftItemEvent event) {
        if (!plugin.getConfig().getBoolean("tnt.disable-crafting", true)) return;
        if (event.getRecipe().getResult().getType() == Material.TNT) {
            event.setCancelled(true);
            if (event.getWhoClicked() != null) {
                event.getWhoClicked().sendMessage(plugin.msg("tnt-disabled"));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!plugin.getConfig().getBoolean("tnt.disable-crafting", true)) return;
        if (event.getBlock().getType() == Material.TNT) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(plugin.msg("tnt-disabled"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (event.getEntity() == null) return;
        EntityType type = event.getEntityType();

        if (type == EntityType.TNT && plugin.getConfig().getBoolean("tnt.disable-block-damage", true)) {
            event.blockList().clear();
            event.setCancelled(true);
            return;
        }
        if (type == EntityType.TNT_MINECART && plugin.getConfig().getBoolean("tnt.disable-minecart-tnt", true)) {
            event.blockList().clear();
            event.setCancelled(true);
            return;
        }
        if (type == EntityType.END_CRYSTAL && plugin.getConfig().getBoolean("tnt.disable-end-crystals", true)) {
            event.blockList().clear();
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockExplode(BlockExplodeEvent event) {
        Material blockType = event.getBlock().getType();
        if (blockType == Material.RESPAWN_ANCHOR
                && plugin.getConfig().getBoolean("tnt.disable-respawn-anchor-explosions", true)) {
            event.blockList().clear();
            event.setCancelled(true);
            return;
        }
        if (blockType.name().endsWith("_BED")
                && plugin.getConfig().getBoolean("tnt.disable-bed-explosions", true)) {
            event.blockList().clear();
            event.setCancelled(true);
            return;
        }
        if (plugin.getConfig().getBoolean("tnt.disable-block-damage", true)) {
            event.blockList().clear();
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onExplosionPrime(ExplosionPrimeEvent event) {
        if (event.getEntity() == null) return;
        EntityType type = event.getEntityType();
        if (type == EntityType.TNT && plugin.getConfig().getBoolean("tnt.disable-block-damage", true)) {
            event.setCancelled(true);
            return;
        }
        if (type == EntityType.TNT_MINECART && plugin.getConfig().getBoolean("tnt.disable-minecart-tnt", true)) {
            event.setCancelled(true);
            return;
        }
        if (type == EntityType.END_CRYSTAL && plugin.getConfig().getBoolean("tnt.disable-end-crystals", true)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!plugin.getConfig().getBoolean("tnt.disable-entity-damage", true)) return;
        EntityDamageEvent.DamageCause cause = event.getCause();
        if (cause == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION
                || cause == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntitySpawn(EntitySpawnEvent event) {
        EntityType type = event.getEntityType();
        if (type == EntityType.TNT && plugin.getConfig().getBoolean("tnt.disable-block-damage", true)) {
            event.setCancelled(true);
            return;
        }
        if (type == EntityType.TNT_MINECART && plugin.getConfig().getBoolean("tnt.disable-minecart-tnt", true)) {
            event.setCancelled(true);
        }
    }
}
