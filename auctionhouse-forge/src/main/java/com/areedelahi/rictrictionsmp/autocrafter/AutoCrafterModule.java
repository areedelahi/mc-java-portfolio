package com.areedelahi.rictrictionsmp.autocrafter;

import com.areedelahi.rictrictionsmp.util.ItemUtil;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Iterator;
import java.util.Set;

public class AutoCrafterModule {

    public static final AutoCrafterModule INSTANCE = new AutoCrafterModule();

    private AutoCrafterModule() {}

    public static void preInit() {}
    public static void init(FMLInitializationEvent event) {}
    public static void postInit() {}

    public static void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandAutoCrafterLock());
    }

    @SubscribeEvent
    public void onBlockPlace(BlockEvent.PlaceEvent event) {
        if (event.getWorld().isRemote) return;
        IBlockState state = event.getPlacedBlock();
        if (state.getBlock() == Blocks.DROPPER) {
            TileEntity te = event.getWorld().getTileEntity(event.getPos());
            if (te instanceof TileEntityDispenser) {
                TileEntityDispenser dispenser = (TileEntityDispenser) te;
                if (dispenser.hasCustomName()) {
                    String name = dispenser.getName();
                    if (name.startsWith("AutoCrafter")) {
                        AutoCrafterManager manager = AutoCrafterManager.get(event.getWorld());
                        if (manager != null) {
                            manager.addCrafter(event.getPos());
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getWorld().isRemote) return;
        if (event.getState().getBlock() == Blocks.DROPPER) {
            AutoCrafterManager manager = AutoCrafterManager.get(event.getWorld());
            if (manager != null) {
                manager.removeCrafter(event.getPos());
            }
        }
    }

    @SubscribeEvent
    public void onPlayerRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld().isRemote) return;
        if (event.getHand() != net.minecraft.util.EnumHand.MAIN_HAND) return;
        
        EntityPlayer player = event.getEntityPlayer();
        if (!player.isSneaking()) return;

        BlockPos pos = event.getPos();
        IBlockState state = event.getWorld().getBlockState(pos);
        if (state.getBlock() == Blocks.DROPPER) {
            TileEntity te = event.getWorld().getTileEntity(pos);
            if (te instanceof TileEntityDispenser) {
                TileEntityDispenser dispenser = (TileEntityDispenser) te;
                if (dispenser.hasCustomName()) {
                    String name = dispenser.getName();
                    if (name.startsWith("AutoCrafter")) {
                        event.setCanceled(true);
                        
                        ItemStack held = player.getHeldItem(event.getHand());
                        if (held.isEmpty()) {
                            dispenser.setCustomName("AutoCrafter");
                            player.sendMessage(new TextComponentString("\u00a7aAutoCrafter recipe lock cleared."));
                        } else {
                            String id = ItemUtil.getItemId(held) + ":" + held.getMetadata();
                            dispenser.setCustomName("AutoCrafter \u00bb " + id);
                            player.sendMessage(new TextComponentString("\u00a7aAutoCrafter locked to: \u00a7f" + id));
                        }
                        dispenser.markDirty();
                        event.getWorld().notifyBlockUpdate(pos, state, state, 3);
                        
                        AutoCrafterManager manager = AutoCrafterManager.get(event.getWorld());
                        if (manager != null) {
                            manager.addCrafter(pos);
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
        if (event.world.getTotalWorldTime() % 10 != 0) return;

        AutoCrafterManager manager = AutoCrafterManager.get(event.world);
        if (manager == null) return;

        Set<BlockPos> crafters = manager.getCrafters();
        Iterator<BlockPos> it = crafters.iterator();
        while (it.hasNext()) {
            BlockPos pos = it.next();
            if (!event.world.isBlockLoaded(pos)) continue;

            TileEntity te = event.world.getTileEntity(pos);
            if (event.world.getBlockState(pos).getBlock() != Blocks.DROPPER || !(te instanceof TileEntityDispenser)) {
                it.remove();
                manager.markDirty();
                continue;
            }

            TileEntityDispenser dispenser = (TileEntityDispenser) te;
            if (!dispenser.hasCustomName()) {
                continue;
            }

            String name = dispenser.getName();
            if (!name.startsWith("AutoCrafter")) {
                continue;
            }

            String lockedId = "";
            if (name.startsWith("AutoCrafter \u00bb ")) {
                lockedId = name.substring(14).trim();
            }

            AutoCrafterLogic.process(event.world, pos, dispenser, lockedId);
        }
    }
}
