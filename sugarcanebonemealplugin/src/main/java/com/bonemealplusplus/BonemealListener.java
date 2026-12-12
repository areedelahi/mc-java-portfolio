package com.bonemealplusplus;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class BonemealListener implements Listener {

    private final BonemealPlusPlus plugin;

    private static final Set<Material> VERTICAL_GROWERS = Set.of(
            Material.SUGAR_CANE, Material.CACTUS, Material.BAMBOO
    );

    public BonemealListener(BonemealPlusPlus plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerBonemeal(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() != Material.BONE_MEAL) return;

        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null) return;

        Material blockType = clickedBlock.getType();
        if (!plugin.getBonemealableBlocks().contains(blockType)) return;

        boolean grew = attemptGrowth(clickedBlock, blockType);
        if (grew) {
            if (plugin.shouldConsumeBonemeal() && player.getGameMode() != GameMode.CREATIVE) {
                item.setAmount(item.getAmount() - 1);
            }
            playBonemealEffects(clickedBlock.getLocation());
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDispenserBonemeal(BlockDispenseEvent event) {
        if (event.getItem().getType() != Material.BONE_MEAL) return;

        Block dispenserBlock = event.getBlock();
        org.bukkit.block.data.Directional directional =
                (org.bukkit.block.data.Directional) dispenserBlock.getBlockData();
        BlockFace facing = directional.getFacing();

        Block targetBlock = dispenserBlock.getRelative(facing);
        Material targetType = targetBlock.getType();

        if (targetType == Material.AIR) {
            Block below = targetBlock.getRelative(BlockFace.DOWN);
            if (plugin.getBonemealableBlocks().contains(below.getType())) {
                targetType = below.getType();
                targetBlock = below;
            } else {
                return;
            }
        }

        if (!plugin.getBonemealableBlocks().contains(targetType)) return;

        boolean grew = attemptGrowth(targetBlock, targetType);
        if (grew) {
            event.setCancelled(true);

            org.bukkit.block.Dispenser dispenser =
                    (org.bukkit.block.Dispenser) dispenserBlock.getState();
            org.bukkit.inventory.Inventory inv = dispenser.getInventory();
            for (int i = 0; i < inv.getSize(); i++) {
                ItemStack slot = inv.getItem(i);
                if (slot != null && slot.getType() == Material.BONE_MEAL) {
                    slot.setAmount(slot.getAmount() - 1);
                    inv.setItem(i, slot.getAmount() <= 0 ? null : slot);
                    break;
                }
            }

            playBonemealEffects(targetBlock.getLocation());
        } else {
            event.setCancelled(true);
        }
    }

    private boolean attemptGrowth(Block block, Material blockType) {
        if (VERTICAL_GROWERS.contains(blockType)) {
            return attemptVerticalGrowth(block, blockType);
        }
        return attemptAgeableGrowth(block);
    }

    private boolean attemptVerticalGrowth(Block block, Material blockType) {
        int maxHeight = plugin.getMaxGrowthHeight();

        Block bottom = block;
        while (bottom.getRelative(BlockFace.DOWN).getType() == blockType) {
            bottom = bottom.getRelative(BlockFace.DOWN);
        }

        int height = 0;
        Block current = bottom;
        while (current.getType() == blockType) {
            height++;
            current = current.getRelative(BlockFace.UP);
        }

        if (height >= maxHeight) return false;

        int growAmount = (blockType == Material.SUGAR_CANE) ? 2 : 1;
        int blocksGrown = 0;
        for (int i = 0; i < growAmount; i++) {
            if (height + blocksGrown >= maxHeight) break;
            if (current.getType() != Material.AIR) break;
            current.setType(blockType);
            blocksGrown++;
            current = current.getRelative(BlockFace.UP);
        }

        return blocksGrown > 0;
    }

    private boolean attemptAgeableGrowth(Block block) {
        BlockData data = block.getBlockData();
        if (!(data instanceof Ageable ageable)) return false;

        int currentAge = ageable.getAge();
        int maxAge = ageable.getMaximumAge();
        if (currentAge >= maxAge) return false;

        int increment = ThreadLocalRandom.current().nextInt(1, 4);
        ageable.setAge(Math.min(currentAge + increment, maxAge));
        block.setBlockData(ageable);
        return true;
    }

    private void playBonemealEffects(Location loc) {
        Location center = loc.clone().add(0.5, 0.5, 0.5);
        loc.getWorld().playSound(center, Sound.ITEM_BONE_MEAL_USE, 1.0f, 1.0f);

        if (plugin.shouldShowParticles()) {
            loc.getWorld().spawnParticle(
                    Particle.HAPPY_VILLAGER, center,
                    15, 0.4, 0.4, 0.4, 0.0
            );
        }
    }
}
