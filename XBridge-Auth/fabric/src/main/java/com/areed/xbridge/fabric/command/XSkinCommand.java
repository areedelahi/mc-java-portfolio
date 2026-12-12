package com.areed.xbridge.fabric.command;

import com.areed.xbridge.identity.XBridgeIdentity;
import com.areed.xbridge.skin.SkinData;
import com.areed.xbridge.skin.SkinHandler;
import com.areed.xbridge.fabric.XBridgeFabricServer;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class XSkinCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher,
                                XBridgeFabricServer server,
                                SkinHandler skinHandler,
                                Map<UUID, XBridgeIdentity> verifiedPlayers) {
        
        dispatcher.register(Commands.literal("xskin")
            .requires(source -> source.isPlayer())
            .executes(context -> {
                sendHelp(context.getSource());
                return 1;
            })
            .then(Commands.literal("reset").executes(context -> {
                ServerPlayer player = context.getSource().getPlayerOrException();
                if (!checkAuth(player, verifiedPlayers)) return 1;
                
                skinHandler.clearSkin(player.getUUID().toString());
                context.getSource().sendSuccess(() -> Component.literal("§a[XBridge] §7Skin cleared. You'll appear as Steve/Alex."), false);
                refreshPlayerForAll(player, context.getSource().getServer());
                return 1;
            }))
            .then(Commands.literal("reload").executes(context -> {
                ServerPlayer player = context.getSource().getPlayerOrException();
                if (!checkAuth(player, verifiedPlayers)) return 1;
                
                SkinData existing = skinHandler.getCachedSkin(player.getUUID().toString());
                if (existing == null || existing.url() == null || existing.url().isEmpty()) {
                    context.getSource().sendFailure(Component.literal("§c[XBridge] §7No skin URL to reload. Use /xskin <url> first."));
                    return 1;
                }
                handleSetSkin(player, existing.url(), skinHandler, context.getSource().getServer());
                return 1;
            }))
            .then(Commands.argument("url", StringArgumentType.string())
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    if (!checkAuth(player, verifiedPlayers)) return 1;
                    
                    String url = StringArgumentType.getString(context, "url");
                    handleSetSkin(player, url, skinHandler, context.getSource().getServer());
                    return 1;
                })
            )
        );
    }

    private static boolean checkAuth(ServerPlayer player, Map<UUID, XBridgeIdentity> verifiedPlayers) {
        if (!verifiedPlayers.containsKey(player.getUUID())) {
            player.sendSystemMessage(Component.literal("§c[XBridge] §7You must be authenticated via XBridge to use this command."));
            return false;
        }
        return true;
    }

    private static void handleSetSkin(ServerPlayer player, String url, SkinHandler skinHandler, net.minecraft.server.MinecraftServer server) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            player.sendSystemMessage(Component.literal("§c[XBridge] §7Invalid URL. Must start with http:// or https://"));
            return;
        }

        player.sendSystemMessage(Component.literal("§6[XBridge] §7Loading skin... This may take a moment."));

        skinHandler.fetchSkinFromUrl(player.getUUID().toString(), url)
                .thenAccept(skinData -> {
                    server.execute(() -> {
                        if (skinData != null && skinData.isSigned()) {
                            refreshPlayerForAll(player, server);
                            player.sendSystemMessage(Component.literal("§a[XBridge] §7Skin loaded and saved successfully!"));
                        }
                    });
                })
                .exceptionally(ex -> {
                    server.execute(() -> {
                        player.sendSystemMessage(Component.literal("§c[XBridge] §7Failed to load skin: " + ex.getMessage()));
                    });
                    return null;
                });
    }

    private static void refreshPlayerForAll(ServerPlayer target, net.minecraft.server.MinecraftServer server) {
        // Fabric lacks hidePlayer
        server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE, target));
        server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY, target));
    }

    private static void sendHelp(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("§6§l[XBridge] §eSkin Commands:\n§7  /xskin <url> §8— §fLoad skin from PNG URL\n§7  /xskin reset §8— §fClear your skin\n§7  /xskin reload §8— §fRe-fetch current skin"), false);
    }
}
