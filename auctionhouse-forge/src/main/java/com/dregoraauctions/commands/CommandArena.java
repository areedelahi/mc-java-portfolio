package com.dregoraauctions.commands;

import com.dregoraauctions.duel.DuelData;
import com.dregoraauctions.duel.DuelInventoryHelper;
import static com.dregoraauctions.duel.DuelInventoryHelper.msg;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Admin command for managing arenas and kit snapshots.
 *
 * Arena subcommands (require OP level 2):
 *   /arena set <1-10> <x1> <y1> <z1> <x2> <y2> <z2>  — define spawn points for a slot
 *   /arena sethere <1-10>                               — convenience: use current position as spawn1/spawn2
 *   /arena delete <1-10>                               — remove an arena slot
 *   /arena list                                        — show all slots and status
 *   /arena restore <player>                            — recover a player's lost inventory
 *
 * Kit subcommands (require OP level 2):
 *   /arena kit save <name>    — snapshot current inventory+armor+offhand as a named kit
 *   /arena kit delete <name>  — remove a saved kit
 *   /arena kit list           — list all saved kits
 */
public class CommandArena extends CommandBase {

    // Temporary storage for /arena sethere (first call → spawn1, second call → spawn2)
    private static final java.util.concurrent.ConcurrentHashMap<String, double[]> pendingSpawn1 =
            new java.util.concurrent.ConcurrentHashMap<>();

    @Override
    public String getName() { return "arena"; }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/arena <set|sethere|delete|list|kit|restore> ...";
    }

    @Override
    public int getRequiredPermissionLevel() { return 2; }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return sender instanceof EntityPlayerMP && sender.canUseCommand(getRequiredPermissionLevel(), getName());
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args)
            throws CommandException {

        EntityPlayerMP player = (EntityPlayerMP) sender;
        DuelData data = DuelData.get(server.getWorld(0));

        if (args.length == 0) {
            sendHelp(player);
            return;
        }

        switch (args[0].toLowerCase()) {

            // ── /arena set <slot> <x1> <y1> <z1> <x2> <y2> <z2> ────────────────
            case "set": {
                if (args.length < 8) {
                    msg(player, TextFormatting.RED,
                            "Usage: /arena set <1-10> <x1> <y1> <z1> <x2> <y2> <z2>");
                    return;
                }
                int slot = parseInt(args[1]);
                if (slot < 1 || slot > 10) {
                    msg(player, TextFormatting.RED, "Slot must be between 1 and 10.");
                    return;
                }
                double x1 = parseDouble(args[2]), y1 = parseDouble(args[3]), z1 = parseDouble(args[4]);
                double x2 = parseDouble(args[5]), y2 = parseDouble(args[6]), z2 = parseDouble(args[7]);

                String dim = dimensionName(player.dimension);
                data.setArena(slot, new DuelData.ArenaEntry(x1, y1, z1, x2, y2, z2, dim));
                msg(player, TextFormatting.GREEN,
                        "Arena #" + slot + " set! Spawn1: (" + fmt(x1) + ", " + fmt(y1) + ", " + fmt(z1) + ")"
                        + " Spawn2: (" + fmt(x2) + ", " + fmt(y2) + ", " + fmt(z2) + ")"
                        + " [" + dim + "]");
                break;
            }

            // ── /arena sethere <slot> ─────────────────────────────────────────────
            // First call sets spawn1, second call (same slot) sets spawn2 and saves.
            case "sethere": {
                if (args.length < 2) {
                    msg(player, TextFormatting.RED, "Usage: /arena sethere <1-10>");
                    return;
                }
                int slot = parseInt(args[1]);
                if (slot < 1 || slot > 10) {
                    msg(player, TextFormatting.RED, "Slot must be between 1 and 10.");
                    return;
                }
                String pKey = player.getName() + ":" + slot;
                double px = player.posX, py = player.posY, pz = player.posZ;

                if (pendingSpawn1.containsKey(pKey)) {
                    double[] s1 = pendingSpawn1.remove(pKey);
                    String dim = dimensionName(player.dimension);
                    data.setArena(slot, new DuelData.ArenaEntry(s1[0], s1[1], s1[2], px, py, pz, dim));
                    msg(player, TextFormatting.GREEN,
                            "Arena #" + slot + " saved! Spawn2 = (" + fmt(px) + ", " + fmt(py) + ", " + fmt(pz) + ")");
                } else {
                    pendingSpawn1.put(pKey, new double[]{px, py, pz});
                    msg(player, TextFormatting.YELLOW,
                            "Spawn1 for arena #" + slot + " set at (" + fmt(px) + ", " + fmt(py) + ", " + fmt(pz) + ").");
                    msg(player, TextFormatting.YELLOW,
                            "Move to the second spawn point and run /arena sethere " + slot + " again.");
                }
                break;
            }

            // ── /arena delete <slot> ─────────────────────────────────────────────
            case "delete": {
                if (args.length < 2) {
                    msg(player, TextFormatting.RED, "Usage: /arena delete <1-10>");
                    return;
                }
                int slot = parseInt(args[1]);
                if (slot < 1 || slot > 10) {
                    msg(player, TextFormatting.RED, "Slot must be between 1 and 10.");
                    return;
                }
                if (data.getArena(slot) == null) {
                    msg(player, TextFormatting.RED, "Arena #" + slot + " is not configured.");
                    return;
                }
                data.deleteArena(slot);
                msg(player, TextFormatting.RED, "Arena #" + slot + " deleted.");
                break;
            }

            // ── /arena restore <player> ──────────────────────────────────────────
            case "restore": {
                if (args.length < 2) {
                    msg(player, TextFormatting.RED, "Usage: /arena restore <player>");
                    return;
                }
                String targetName = args[1];
                DuelData.PlayerSaveState state = data.getPlayerState(targetName);
                if (state == null) {
                    msg(player, TextFormatting.RED, "No saved inventory found for " + targetName + ".");
                    return;
                }
                EntityPlayerMP targetPlayer = server.getPlayerList().getPlayerByUsername(targetName);
                if (targetPlayer == null) {
                    msg(player, TextFormatting.RED, targetName + " must be online to restore their inventory.");
                    return;
                }
                DuelInventoryHelper.restoreInventory(targetPlayer, state);
                data.clearPlayerState(targetName);
                msg(player, TextFormatting.GREEN, "Successfully restored inventory for " + targetName + ".");
                msg(targetPlayer, TextFormatting.GREEN, "Your original inventory was restored by an admin.");
                break;
            }

            // ── /arena list ──────────────────────────────────────────────────────
            case "list": {
                Map<Integer, DuelData.ArenaEntry> allArenas = data.getAllArenas();
                if (allArenas.isEmpty()) {
                    msg(player, TextFormatting.GRAY, "No arenas configured yet.");
                    msg(player, TextFormatting.GRAY, "Use /arena set <1-10> <x1> <y1> <z1> <x2> <y2> <z2>");
                    return;
                }
                player.sendMessage(new TextComponentString(
                        TextFormatting.AQUA + "--- Arena List (" + allArenas.size() + "/10) ---"));
                for (int i = 1; i <= 10; i++) {
                    DuelData.ArenaEntry a = allArenas.get(i);
                    if (a == null) continue;
                    boolean inUse = data.isArenaInUse(i);
                    String[] occupants = data.getArenaPlayers(i);
                    String status = inUse
                            ? TextFormatting.RED + "[IN USE: " + (occupants != null
                                ? occupants[0] + " vs " + occupants[1] : "?") + "]"
                            : TextFormatting.GREEN + "[FREE]";
                    player.sendMessage(new TextComponentString(
                            TextFormatting.YELLOW + "#" + i + " " + status
                            + TextFormatting.GRAY + " S1:(" + fmt(a.x1) + "," + fmt(a.y1) + "," + fmt(a.z1) + ")"
                            + " S2:(" + fmt(a.x2) + "," + fmt(a.y2) + "," + fmt(a.z2) + ")"
                            + " [" + a.dimension + "]"));
                }
                break;
            }

            // ── /arena kit ... ───────────────────────────────────────────────────
            case "kit": {
                if (args.length < 2) {
                    msg(player, TextFormatting.RED, "Usage: /arena kit <save|delete|list> [name]");
                    return;
                }
                handleKitSubcommand(player, server, data, args);
                break;
            }

            default: {
                sendHelp(player);
                break;
            }
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // Kit subcommands
    // ────────────────────────────────────────────────────────────────────────

    private static void handleKitSubcommand(EntityPlayerMP player, MinecraftServer server,
                                             DuelData data, String[] args) {
        // args[0] = "kit", args[1] = subcommand, args[2] = name (optional)
        String sub = args.length >= 2 ? args[1].toLowerCase() : "";

        switch (sub) {

            case "save": {
                if (args.length < 3) {
                    msg(player, TextFormatting.RED, "Usage: /arena kit save <name>");
                    return;
                }
                String name = args[2].toLowerCase();
                if (!name.matches("[a-z0-9_]+")) {
                    msg(player, TextFormatting.RED,
                            "Kit name must be lowercase letters, numbers, and underscores only.");
                    return;
                }

                // Delegate snapshot to shared helper — same logic as DuelManager.savePlayerState
                DuelData.SavedKit kit = DuelInventoryHelper.snapshotKit(player, args[2]);

                boolean overwrite = data.hasKit(name);
                data.saveKit(name, kit);
                msg(player, TextFormatting.GREEN,
                        (overwrite ? "Updated" : "Saved") + " kit §e" + args[2]
                        + "§a from your current inventory.");
                msg(player, TextFormatting.GRAY,
                        "Players can now select it via /duel <player> → " + args[2]);
                break;
            }

            case "delete": {
                if (args.length < 3) {
                    msg(player, TextFormatting.RED, "Usage: /arena kit delete <name>");
                    return;
                }
                String name = args[2].toLowerCase();
                if (!data.hasKit(name)) {
                    msg(player, TextFormatting.RED, "Kit '" + args[2] + "' not found.");
                    return;
                }
                data.deleteKit(name);
                msg(player, TextFormatting.RED, "Deleted kit '" + args[2] + "'.");
                break;
            }

            case "list": {
                List<String> names = data.getKitNames();
                if (names.isEmpty()) {
                    msg(player, TextFormatting.GRAY,
                            "No kits saved yet. Use /arena kit save <name> while holding the desired items.");
                    return;
                }
                player.sendMessage(new TextComponentString(
                        TextFormatting.AQUA + "--- Saved Kits (" + names.size() + ") ---"));
                for (String name : names) {
                    DuelData.SavedKit kit = data.getKit(name);
                    String display = kit != null && kit.displayName != null ? kit.displayName : name;
                    player.sendMessage(new TextComponentString(
                            TextFormatting.YELLOW + "• " + display
                            + TextFormatting.GRAY + " (id: " + name + ")"));
                }
                break;
            }

            default: {
                msg(player, TextFormatting.RED, "Usage: /arena kit <save|delete|list> [name]");
                break;
            }
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // Helpers
    // ────────────────────────────────────────────────────────────────────────

    private static String dimensionName(int dim) {
        switch (dim) {
            case -1: return "nether";
            case  1: return "end";
            default: return "overworld";
        }
    }

    private static String fmt(double v) {
        return String.valueOf((int) v);
    }

    private static void sendHelp(EntityPlayerMP player) {
        player.sendMessage(new TextComponentString(TextFormatting.AQUA + "--- Arena Admin Commands ---"));
        player.sendMessage(new TextComponentString(
                TextFormatting.YELLOW + "/arena set <1-10> <x1> <y1> <z1> <x2> <y2> <z2>"
                + TextFormatting.GRAY + " - Set arena spawn points"));
        player.sendMessage(new TextComponentString(
                TextFormatting.YELLOW + "/arena sethere <1-10>"
                + TextFormatting.GRAY + " - Set spawns from current position (run twice)"));
        player.sendMessage(new TextComponentString(
                TextFormatting.YELLOW + "/arena delete <1-10>"
                + TextFormatting.GRAY + " - Remove an arena slot"));
        player.sendMessage(new TextComponentString(
                TextFormatting.YELLOW + "/arena list"
                + TextFormatting.GRAY + " - Show all arenas and status"));
        player.sendMessage(new TextComponentString(
                TextFormatting.YELLOW + "/arena kit save <name>"
                + TextFormatting.GRAY + " - Save your inventory as a kit"));
        player.sendMessage(new TextComponentString(
                TextFormatting.YELLOW + "/arena kit delete <name>"
                + TextFormatting.GRAY + " - Delete a kit"));
        player.sendMessage(new TextComponentString(
                TextFormatting.YELLOW + "/arena kit list"
                + TextFormatting.GRAY + " - List all saved kits"));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender,
                                           String[] args, BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "set", "sethere", "delete", "list", "kit");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("kit")) {
            return getListOfStringsMatchingLastWord(args, "save", "delete", "list");
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("kit")
                && (args[1].equalsIgnoreCase("delete"))) {
            if (sender instanceof EntityPlayerMP) {
                DuelData data = DuelData.get(server.getWorld(0));
                return getListOfStringsMatchingLastWord(args, data.getKitNames());
            }
        }
        return Collections.emptyList();
    }
}
