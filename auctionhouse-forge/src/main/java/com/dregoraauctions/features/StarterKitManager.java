package com.dregoraauctions.features;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class StarterKitManager {

    private static final String TAG_STARTER_KIT = "dregora_hasReceivedStarterKit";

    @SubscribeEvent
    public void onPlayerLogin(PlayerLoggedInEvent event) {
        if (event.player.getEntityWorld().isRemote) return;
        if (!(event.player instanceof EntityPlayerMP)) return;

        EntityPlayerMP player = (EntityPlayerMP) event.player;
        NBTTagCompound persistentData = player.getEntityData().getCompoundTag(EntityPlayerMP.PERSISTED_NBT_TAG);
        if (!player.getEntityData().hasKey(EntityPlayerMP.PERSISTED_NBT_TAG)) {
            player.getEntityData().setTag(EntityPlayerMP.PERSISTED_NBT_TAG, persistentData);
        }

        if (!persistentData.getBoolean(TAG_STARTER_KIT)) {
            persistentData.setBoolean(TAG_STARTER_KIT, true);
            giveStarterKit(player, "Welcome! Here is your Starter Kit.");
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (event.player.getEntityWorld().isRemote) return;
        if (!(event.player instanceof EntityPlayerMP)) return;

        EntityPlayerMP player = (EntityPlayerMP) event.player;
        
        // If they died without keepInventory, give them a starter kit
        boolean keepInventory = player.getEntityWorld().getGameRules().getBoolean("keepInventory");
        if (!keepInventory) {
            // Delay giving kit slightly to avoid respawn inventory clearing edge cases
            player.getServer().addScheduledTask(() -> {
                giveStarterKit(player, "You lost your items. Here is a Starter Kit to help you recover.");
            });
        }
    }

    private void giveStarterKit(EntityPlayerMP player, String message) {
        ItemStack shulkerBox = new ItemStack(Item.getByNameOrId("minecraft:yellow_shulker_box"), 1);
        
        NBTTagCompound blockEntityTag = new NBTTagCompound();
        NBTTagList itemsList = new NBTTagList();

        // 1. Compass
        ItemStack compass = new ItemStack(Items.COMPASS);
        addShulkerItem(itemsList, compass, 0);

        // 2. Barometer/Clock (Clock since barometer might not exist, but let's try toughasnails:barometer or variedcommodities)
        // I will use a clock for Y coord/time alternative if barometer doesn't exist, but I'll try to find a barometer item.
        // Actually the easiest is just a standard Clock as a fallback.
        Item barometerItem = ForgeRegistries.ITEMS.getValue(new ResourceLocation("toughasnails", "barometer"));
        ItemStack barometer = barometerItem != null ? new ItemStack(barometerItem) : new ItemStack(Items.CLOCK);
        addShulkerItem(itemsList, barometer, 1);

        // 3. Stone Axe
        ItemStack stoneAxe = new ItemStack(Items.STONE_AXE);
        addShulkerItem(itemsList, stoneAxe, 2);

        // 4. No Wand for now as per user request

        blockEntityTag.setTag("Items", itemsList);
        blockEntityTag.setString("id", "minecraft:shulker_box");
        blockEntityTag.setString("CustomName", "Starter Kit");

        NBTTagCompound shulkerNBT = new NBTTagCompound();
        shulkerNBT.setTag("BlockEntityTag", blockEntityTag);
        
        // Setup display name of shulker
        NBTTagCompound display = new NBTTagCompound();
        display.setString("Name", "\u00a7eStarter Kit");
        shulkerNBT.setTag("display", display);

        shulkerBox.setTagCompound(shulkerNBT);

        if (!player.inventory.addItemStackToInventory(shulkerBox)) {
            player.entityDropItem(shulkerBox, 0.5f);
        }
        
        player.sendMessage(new TextComponentString(TextFormatting.GREEN + message));
    }

    private void addShulkerItem(NBTTagList list, ItemStack stack, int slot) {
        if (!stack.isEmpty()) {
            NBTTagCompound itemTag = new NBTTagCompound();
            itemTag.setByte("Slot", (byte) slot);
            stack.writeToNBT(itemTag);
            list.appendTag(itemTag);
        }
    }
}
