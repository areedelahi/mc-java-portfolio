package com.dregoraauctions.commands;

import com.dregoraauctions.data.CombatData;
import com.dregoraauctions.data.CurrencyData;
import com.mojang.authlib.GameProfile;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.FMLCommonHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CommandBalTop extends CommandBase {

    @Override
    public String getName() {
        return "baltop";
    }

    @Override
    public List<String> getAliases() {
        return java.util.Collections.singletonList("balancetop");
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/baltop [page]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0; // Any player can use
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        int page = 1;
        if (args.length > 0) {
            try {
                page = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                sender.sendMessage(new TextComponentString(TextFormatting.RED + "Invalid page number."));
                return;
            }
        }
        if (page < 1) page = 1;

        CurrencyData cd = CurrencyData.get(server.getWorld(0));
        CombatData combat = CombatData.get(server.getWorld(0));

        // Get all known UUIDs from CurrencyData using reflection or we need an accessor?
        // Wait, we need to add an accessor to CurrencyData to get all balances!
        // I will use reflection or add a method to CurrencyData. 
        // Let's add Map<UUID, Long> getAllCoins() to CurrencyData.
        Map<UUID, Long> allCoins = cd.getAllCoins();

        List<Map.Entry<UUID, Long>> sorted = new ArrayList<>(allCoins.entrySet());
        sorted.sort((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()));

        int perPage = 10;
        int maxPages = (int) Math.ceil((double) sorted.size() / perPage);
        if (maxPages == 0) maxPages = 1;

        if (page > maxPages) page = maxPages;

        sender.sendMessage(new TextComponentString(""));
        sender.sendMessage(new TextComponentString(TextFormatting.GOLD + "" + TextFormatting.BOLD + "  ═══ Richest Players (Page " + page + "/" + maxPages + ") ═══"));
        
        int start = (page - 1) * perPage;
        int end = Math.min(start + perPage, sorted.size());

        for (int i = start; i < end; i++) {
            Map.Entry<UUID, Long> entry = sorted.get(i);
            UUID uuid = entry.getKey();
            long coins = entry.getValue();
            long gems = cd.getGems(uuid);
            int kills = combat.getKills(uuid);
            int deaths = combat.getDeaths(uuid);

            String name = "Unknown";
            GameProfile profile = server.getPlayerProfileCache().getProfileByUUID(uuid);
            if (profile != null && profile.getName() != null) {
                name = profile.getName();
            }

            String line = TextFormatting.YELLOW + "" + (i + 1) + ". " + TextFormatting.AQUA + name + TextFormatting.GRAY + " - " 
                          + TextFormatting.GOLD + formatNumber(coins) + " Coins " 
                          + TextFormatting.DARK_AQUA + formatNumber(gems) + " Gems " 
                          + TextFormatting.RED + kills + "K" + TextFormatting.GRAY + "/" + deaths + "D";
            sender.sendMessage(new TextComponentString(line));
        }
        sender.sendMessage(new TextComponentString(""));
    }

    private String formatNumber(long number) {
        return String.format("%,d", number);
    }
}
