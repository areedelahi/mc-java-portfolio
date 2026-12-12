package com.dregoraauctions.commands;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

public class CommandDummy extends CommandBase {

    @Override
    public String getName() {
        return "dummy";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/dummy spawn - Spawns a Target Dummy";
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return sender.canUseCommand(2, getName()); // Admin only for spawning
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!(sender instanceof EntityPlayerMP)) {
            sender.sendMessage(new TextComponentString("Only players can use this command."));
            return;
        }

        EntityPlayerMP player = (EntityPlayerMP) sender;

        if (args.length == 1 && args[0].equalsIgnoreCase("spawn")) {
            World world = player.getEntityWorld();
            
            // Spawn a Vindicator (or illager) as the dummy
            EntityLiving dummy = (EntityLiving) EntityList.createEntityByIDFromName(new ResourceLocation("minecraft", "vindication_illager"), world);
            
            if (dummy != null) {
                BlockPos pos = player.getPosition();
                dummy.setLocationAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.rotationYaw, 0.0F);
                
                // Set custom NBT
                NBTTagCompound nbt = new NBTTagCompound();
                dummy.writeToNBT(nbt);
                
                nbt.setBoolean("isTargetDummy", true);
                nbt.setBoolean("NoAI", true);
                nbt.setBoolean("Silent", true);
                nbt.setBoolean("PersistenceRequired", true); // Don't despawn naturally
                
                dummy.readFromNBT(nbt);
                
                // Set name
                dummy.setCustomNameTag(TextFormatting.RED + "" + TextFormatting.BOLD + "Target Dummy");
                dummy.setAlwaysRenderNameTag(true);
                
                world.spawnEntity(dummy);
                
                player.sendMessage(new TextComponentString(TextFormatting.GREEN + "Target Dummy spawned at your location."));
            } else {
                player.sendMessage(new TextComponentString(TextFormatting.RED + "Failed to spawn entity."));
            }
        } else {
            sender.sendMessage(new TextComponentString(getUsage(sender)));
        }
    }
}
