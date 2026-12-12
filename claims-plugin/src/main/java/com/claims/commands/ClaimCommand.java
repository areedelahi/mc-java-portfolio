package com.claims.commands;

import com.claims.ClaimsPlugin;
import com.claims.data.ClaimData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.geysermc.floodgate.api.FloodgateApi;
import org.geysermc.floodgate.api.player.FloodgatePlayer;
import org.geysermc.cumulus.form.CustomForm;

import java.util.List;

public class ClaimCommand implements CommandExecutor {

    private final ClaimsPlugin plugin;

    public ClaimCommand(ClaimsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        String worldName = player.getWorld().getName();
        List<String> disabledWorlds = plugin.getConfig().getStringList("claims.disabled-worlds");
        if (disabledWorlds.contains(worldName)) {
            player.sendMessage(plugin.msg("claim-world-disabled"));
            return true;
        }

        try {
            Class.forName("org.geysermc.floodgate.api.FloodgateApi");
            FloodgatePlayer fPlayer = FloodgateApi.getInstance().getPlayer(player.getUniqueId());
            if (fPlayer != null) {
                if (args.length > 0) {
                    player.sendMessage("§cUsage: /claim (Opens menu)");
                    return true;
                }
                openBedrockForm(fPlayer, player);
                return true;
            }
        } catch (ClassNotFoundException ignored) {

        }

        if (args.length != 6) {
            player.sendMessage("§cUsage: /claim <x1> <y1> <z1> <x2> <y2> <z2>");
            return true;
        }

        try {
            int x1 = Integer.parseInt(args[0]);
            int y1 = Integer.parseInt(args[1]);
            int z1 = Integer.parseInt(args[2]);
            int x2 = Integer.parseInt(args[3]);
            int y2 = Integer.parseInt(args[4]);
            int z2 = Integer.parseInt(args[5]);

            processClaim(player, x1, y1, z1, x2, y2, z2);
        } catch (NumberFormatException e) {
            player.sendMessage("§cCoordinates must be valid numbers.");
        }

        return true;
    }

    private void openBedrockForm(FloodgatePlayer fPlayer, Player bukkitPlayer) {
        CustomForm form = CustomForm.builder()
                .title("Create Claim")
                .input("First Corner X", "-100")
                .input("First Corner Y", "0")
                .input("First Corner Z", "-100")
                .input("Second Corner X", "100")
                .input("Second Corner Y", "255")
                .input("Second Corner Z", "100")
                .closedOrInvalidResultHandler(response -> {
                    bukkitPlayer.sendMessage("§cClaim creation cancelled.");
                })
                .validResultHandler(response -> {
                    try {
                        int x1 = Integer.parseInt(response.asInput(0));
                        int y1 = Integer.parseInt(response.asInput(1));
                        int z1 = Integer.parseInt(response.asInput(2));
                        int x2 = Integer.parseInt(response.asInput(3));
                        int y2 = Integer.parseInt(response.asInput(4));
                        int z2 = Integer.parseInt(response.asInput(5));

                        plugin.getServer().getScheduler().runTask(plugin, () -> {
                            processClaim(bukkitPlayer, x1, y1, z1, x2, y2, z2);
                        });
                    } catch (NumberFormatException e) {
                        bukkitPlayer.sendMessage("§cInvalid coordinates entered.");
                    }
                })
                .build();

        fPlayer.sendForm(form);
    }

    private void processClaim(Player player, int x1, int y1, int z1, int x2, int y2, int z2) {
        int minX = Math.min(x1, x2);
        int minY = Math.min(y1, y2);
        int minZ = Math.min(z1, z2);
        int maxX = Math.max(x1, x2);
        int maxY = Math.max(y1, y2);
        int maxZ = Math.max(z1, z2);

        int maxVolume = plugin.getConfig().getInt("claims.max-claim-volume", 125000); 
        long volume = (long)(maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);

        if (volume > maxVolume) {
            player.sendMessage("§cClaim is too large! Maximum allowed volume is " + maxVolume + " blocks.");
            return;
        }

        ClaimData claim = plugin.getClaimDataManager().createClaim(
                player.getWorld().getName(), minX, minY, minZ, maxX, maxY, maxZ,
                player.getUniqueId(), player.getName()
        );

        if (claim != null) {
            player.sendMessage(plugin.msg("chunk-claimed"));
        } else {
            player.sendMessage("§cYou have reached your maximum claim limit.");
        }
    }
}
