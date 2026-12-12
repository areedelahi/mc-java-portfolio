package com.areedelahi.rictrictionsmp.autocrafter;

import com.areedelahi.rictrictionsmp.util.ItemUtil;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentString;

public class CommandAutoCrafterLock extends CommandBase {

    @Override
    public String getName() {
        return "autocrafter";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/autocrafter lock <itemId>  OR  /autocrafter clear";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!(sender instanceof EntityPlayerMP)) {
            sender.sendMessage(new TextComponentString("\u00a7cOnly players can use this command."));
            return;
        }

        if (args.length < 1) {
            sender.sendMessage(new TextComponentString("\u00a7cUsage: " + getUsage(sender)));
            return;
        }

        EntityPlayerMP player = (EntityPlayerMP) sender;
        net.minecraft.util.math.Vec3d eyePos = player.getPositionEyes(1.0F);
        net.minecraft.util.math.Vec3d look = player.getLook(1.0F);
        net.minecraft.util.math.Vec3d end = eyePos.addVector(look.x * 5.0, look.y * 5.0, look.z * 5.0);
        RayTraceResult trace = player.world.rayTraceBlocks(eyePos, end);
        
        if (trace == null || trace.typeOfHit != RayTraceResult.Type.BLOCK) {
            player.sendMessage(new TextComponentString("\u00a7cYou must be looking at an AutoCrafter."));
            return;
        }

        BlockPos pos = trace.getBlockPos();
        if (player.world.getBlockState(pos).getBlock() != Blocks.DROPPER) {
            player.sendMessage(new TextComponentString("\u00a7cYou must be looking at an AutoCrafter."));
            return;
        }

        TileEntity te = player.world.getTileEntity(pos);
        if (!(te instanceof TileEntityDispenser)) {
            player.sendMessage(new TextComponentString("\u00a7cYou must be looking at an AutoCrafter."));
            return;
        }

        TileEntityDispenser dispenser = (TileEntityDispenser) te;
        if (!dispenser.hasCustomName()) {
            player.sendMessage(new TextComponentString("\u00a7cThis dropper is not an AutoCrafter."));
            return;
        }

        String name = dispenser.getName();
        if (!name.startsWith("AutoCrafter")) {
            player.sendMessage(new TextComponentString("\u00a7cThis dropper is not an AutoCrafter."));
            return;
        }

        if (args[0].equalsIgnoreCase("clear")) {
            dispenser.setCustomName("AutoCrafter");
            player.sendMessage(new TextComponentString("\u00a7aAutoCrafter lock cleared."));
        } else if (args[0].equalsIgnoreCase("lock")) {
            if (args.length < 2) {
                player.sendMessage(new TextComponentString("\u00a7cUsage: /autocrafter lock <itemId>"));
                return;
            }
            String itemId = args[1].toLowerCase();
            dispenser.setCustomName("AutoCrafter \u00bb " + itemId);
            player.sendMessage(new TextComponentString("\u00a7aAutoCrafter locked to: \u00a7f" + itemId));
        } else {
            player.sendMessage(new TextComponentString("\u00a7cUsage: " + getUsage(sender)));
        }

        dispenser.markDirty();
        player.world.notifyBlockUpdate(pos, player.world.getBlockState(pos), player.world.getBlockState(pos), 3);
        
        AutoCrafterManager manager = AutoCrafterManager.get(player.world);
        if (manager != null) {
            manager.addCrafter(pos);
        }
    }
}
