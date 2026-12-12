package com.dregora.keepinventory;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Map;

public class DeathEventHandler {

    private static final String KEEP_INV_TAG = "DregoraLocketKeepInv";

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;
        if (event.getEntityLiving().world.isRemote) return;

        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        
        boolean foundLocket = false;
        boolean foundScroll = false;

        // Scan inventory for keep-inventory tokens
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stack.isEmpty()) continue;

            ResourceLocation regName = stack.getItem().getRegistryName();
            if (regName != null) {
                String id = regName.toString();
                if (id.equals("variedcommodities:locket")) {
                    foundLocket = true;
                    stack.setCount(stack.getCount() - 1); // Consume one locket
                    break;
                } else if (id.equals("variedcommodities:ancient_scroll")) {
                    foundScroll = true;
                    stack.setCount(stack.getCount() - 1); // Consume one scroll
                    break;
                }
            }
        }

        if (foundLocket || foundScroll) {
            baubles.api.cap.IBaublesItemHandler baublesHandler = null;
            if (net.minecraftforge.fml.common.Loader.isModLoaded("baubles")) {
                baublesHandler = baubles.api.BaublesApi.getBaublesHandler(player);
            }

            // Remove all items with curse of possession ONLY if a locket was used
            if (foundLocket) {
                // Check main inventory
                for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
                    ItemStack stack = player.inventory.getStackInSlot(i);
                    if (stack.isEmpty()) continue;

                    Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(stack);
                    boolean hasPossession = false;
                    for (Enchantment ench : enchantments.keySet()) {
                        if (ench == null) continue;
                        ResourceLocation enchReg = ench.getRegistryName();
                        if (enchReg != null && enchReg.getResourcePath().toLowerCase().contains("possession")) {
                            hasPossession = true;
                            break;
                        }
                    }

                    if (hasPossession) {
                        player.inventory.setInventorySlotContents(i, ItemStack.EMPTY);
                    }
                }
                
                // Check baubles
                if (baublesHandler != null) {
                    for (int i = 0; i < baublesHandler.getSlots(); i++) {
                        ItemStack stack = baublesHandler.getStackInSlot(i);
                        if (stack.isEmpty()) continue;

                        Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(stack);
                        boolean hasPossession = false;
                        for (Enchantment ench : enchantments.keySet()) {
                            if (ench == null) continue;
                            ResourceLocation enchReg = ench.getRegistryName();
                            if (enchReg != null && enchReg.getResourcePath().toLowerCase().contains("possession")) {
                                hasPossession = true;
                                break;
                            }
                        }

                        if (hasPossession) {
                            baublesHandler.setStackInSlot(i, ItemStack.EMPTY);
                        }
                    }
                }
            }

            // Save inventory to persistent NBT
            NBTTagList inventoryNBT = new NBTTagList();
            player.inventory.writeToNBT(inventoryNBT);

            NBTTagCompound persistedNBT = getPersistedNBT(player);
            persistedNBT.setTag(KEEP_INV_TAG, inventoryNBT);

            if (baublesHandler != null) {
                NBTTagList baublesList = new NBTTagList();
                for (int i = 0; i < baublesHandler.getSlots(); i++) {
                    ItemStack stack = baublesHandler.getStackInSlot(i);
                    if (!stack.isEmpty()) {
                        NBTTagCompound itemTag = new NBTTagCompound();
                        itemTag.setByte("Slot", (byte) i);
                        stack.writeToNBT(itemTag);
                        baublesList.appendTag(itemTag);
                    }
                    baublesHandler.setStackInSlot(i, ItemStack.EMPTY); // Clear corpse
                }
                persistedNBT.setTag(KEEP_INV_TAG + "_Baubles", baublesList);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPlayerDrops(PlayerDropsEvent event) {
        if (event.getEntityPlayer().world.isRemote) return;

        EntityPlayer player = event.getEntityPlayer();
        NBTTagCompound persistedNBT = getPersistedNBT(player);
        if (persistedNBT.hasKey(KEEP_INV_TAG)) {
            // We are keeping inventory; clear drops
            event.getDrops().clear();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;

        EntityPlayer original = event.getOriginal();
        EntityPlayer newPlayer = event.getEntityPlayer();

        if (newPlayer.world.isRemote) return;

        NBTTagCompound originalNBT = getPersistedNBT(original);
        NBTTagCompound newPlayerNBT = getPersistedNBT(newPlayer);
        
        if (originalNBT.hasKey(KEEP_INV_TAG)) {
            NBTTagList inventoryNBT = originalNBT.getTagList(KEEP_INV_TAG, 10); // 10 is NBTTagCompound
            newPlayer.inventory.readFromNBT(inventoryNBT);
            
            if (originalNBT.hasKey(KEEP_INV_TAG + "_Baubles") && net.minecraftforge.fml.common.Loader.isModLoaded("baubles")) {
                baubles.api.cap.IBaublesItemHandler baublesHandler = baubles.api.BaublesApi.getBaublesHandler(newPlayer);
                if (baublesHandler != null) {
                    NBTTagList baublesList = originalNBT.getTagList(KEEP_INV_TAG + "_Baubles", 10);
                    for (int i = 0; i < baublesList.tagCount(); i++) {
                        NBTTagCompound itemTag = baublesList.getCompoundTagAt(i);
                        int slot = itemTag.getByte("Slot") & 255;
                        if (slot >= 0 && slot < baublesHandler.getSlots()) {
                            baublesHandler.setStackInSlot(slot, new ItemStack(itemTag));
                        }
                    }
                }
            }
            
            // It's possible the new player inherited the persisted NBT, so clear it from both
            originalNBT.removeTag(KEEP_INV_TAG);
            originalNBT.removeTag(KEEP_INV_TAG + "_Baubles");
            newPlayerNBT.removeTag(KEEP_INV_TAG);
            newPlayerNBT.removeTag(KEEP_INV_TAG + "_Baubles");
        }
    }

    private NBTTagCompound getPersistedNBT(EntityPlayer player) {
        NBTTagCompound entityData = player.getEntityData();
        if (!entityData.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
            entityData.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        }
        return entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }
}
