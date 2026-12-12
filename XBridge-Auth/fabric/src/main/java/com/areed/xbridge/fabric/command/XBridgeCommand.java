package com.areed.xbridge.fabric.command;

import com.areed.xbridge.config.XBridgeConfig;
import com.areed.xbridge.identity.XBridgeIdentity;
import com.areed.xbridge.identity.XuidUtils;
import com.areed.xbridge.fabric.XBridgeFabricServer;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;

public class XBridgeCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher,
                                XBridgeFabricServer server,
                                XBridgeConfig config,
                                Map<UUID, XBridgeIdentity> verifiedPlayers) {
        
        dispatcher.register(Commands.literal("xbridge")
            .executes(context -> {
                sendHelp(context.getSource());
                return 1;
            })
            .then(Commands.literal("reload").executes(context -> {
                try {
                    var configDir = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("xbridge");
                    var configFile = configDir.resolve("config.json");
                    var newConfig = XBridgeConfig.load(configFile);
                    context.getSource().sendSuccess(() -> Component.literal("§a[XBridge] §7Config reloaded successfully."), false);
                } catch (Exception e) {
                    context.getSource().sendFailure(Component.literal("§c[XBridge] §7Failed to reload config: " + e.getMessage()));
                }
                return 1;
            }))
            .then(Commands.literal("list").executes(context -> {
                if (verifiedPlayers.isEmpty()) {
                    context.getSource().sendSuccess(() -> Component.literal("§6[XBridge] §7No XBridge players currently online."), false);
                    return 1;
                }
                context.getSource().sendSuccess(() -> Component.literal("§6§l[XBridge] §eAuthenticated Players (" + verifiedPlayers.size() + "):"), false);
                verifiedPlayers.forEach((uuid, identity) -> {
                    ServerPlayer player = context.getSource().getServer().getPlayerList().getPlayer(uuid);
                    String status = player != null ? "§a●" : "§c●";
                    context.getSource().sendSuccess(() -> Component.literal("  " + status + " §f" + identity.prefixedName() + " §7(XUID: " + identity.xuid() + ")"), false);
                });
                return 1;
            }))
            .then(Commands.literal("info")
                .then(Commands.argument("player", StringArgumentType.word())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(context.getSource().getServer().getPlayerNames(), builder))
                    .executes(context -> {
                        String playerName = StringArgumentType.getString(context, "player");
                        ServerPlayer target = context.getSource().getServer().getPlayerList().getPlayerByName(playerName);
                        
                        if (target == null) {
                            context.getSource().sendFailure(Component.literal("§c[XBridge] §7Player not found: " + playerName));
                            return 1;
                        }
                        
                        XBridgeIdentity identity = verifiedPlayers.get(target.getUUID());
                        if (identity == null) {
                            if (XuidUtils.isFloodgateUuid(target.getUUID())) {
                                context.getSource().sendSuccess(() -> Component.literal("§6[XBridge] §7" + target.getName().getString() + " has a Floodgate UUID but was not authenticated by XBridge.\n§7  They may be a Geyser/Floodgate player.\n§7  UUID: §f" + target.getUUID() + "\n§7  XUID: §f" + XuidUtils.toXuid(target.getUUID())), false);
                            } else {
                                context.getSource().sendFailure(Component.literal("§c[XBridge] §7" + target.getName().getString() + " is not an XBridge player."));
                            }
                            return 1;
                        }
                        
                        context.getSource().sendSuccess(() -> Component.literal("§6§l[XBridge] §ePlayer Info\n§7  Display Name: §f" + identity.prefixedName() + "\n§7  Gamertag: §f" + identity.gamertag() + "\n§7  XUID: §f" + identity.xuid() + "\n§7  UUID: §f" + identity.floodgateUuid() + "\n§7  XUID Hex: §f" + XuidUtils.toHex(identity.xuid()) + "\n§7  Has Skin: §f" + server.getSkinHandler().hasCachedSkin(identity.floodgateUuid().toString())), false);
                        return 1;
                    })
                )
            )
        );
    }

    private static void sendHelp(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("§6§l[XBridge] §eCommands:\n§7  /xbridge reload §8— §fReload config\n§7  /xbridge info <player> §8— §fShow player info\n§7  /xbridge list §8— §fList XBridge players"), false);
    }
}
