package com.areedelahi.modwhitelist;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public class CommandWhitelist extends CommandBase {

    @Override
    public String getName() {
        return "modwhitelist";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/modwhitelist reload";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2; // OP level 2 required
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            WhitelistConfig.load();
            sender.sendMessage(new TextComponentString("§aModWhitelist configuration reloaded!"));
            ModWhitelist.getLogger().info("Whitelist reloaded by " + sender.getName());
        } else {
            sender.sendMessage(new TextComponentString("§cUsage: " + getUsage(sender)));
        }
    }
}
