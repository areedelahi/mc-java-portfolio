package com.areed.xbridge.fabric;

import com.areed.xbridge.XBridgeConstants;
import com.areed.xbridge.auth.CryptoUtils;
import com.areed.xbridge.auth.MicrosoftAuthHandler;
import com.areed.xbridge.auth.XboxAuthResult;
import com.areed.xbridge.config.XBridgeConfig;
import com.areed.xbridge.identity.XBridgeIdentity;
import com.areed.xbridge.protocol.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.Arrays;

public class XBridgeFabricClient implements ClientModInitializer {

    private static final Logger LOGGER = LoggerFactory.getLogger("XBridge");
    private static final Identifier CHANNEL_ID = Identifier.parse(XBridgeConstants.CHANNEL);

    private MicrosoftAuthHandler authHandler;
    private XBridgeConfig config;

    @Override
    public void onInitializeClient() {
        LOGGER.info("[XBridge] Initializing client-side XBridge...");

        Path configDir = FabricLoader.getInstance().getConfigDir().resolve("xbridge");
        Path configFile = configDir.resolve("client.json");
        try {
            config = XBridgeConfig.load(configFile);
        } catch (Exception e) {
            LOGGER.error("[XBridge] Failed to load client config", e);
            config = new XBridgeConfig();
        }

        Path tokenCacheDir = configDir.resolve("tokens");
        authHandler = new MicrosoftAuthHandler(config.getClientId(), tokenCacheDir);
        try {
            authHandler.initialize();
        } catch (Exception e) {
            LOGGER.error("[XBridge] Failed to initialize auth handler", e);
        }

                // register payloads
        PayloadTypeRegistry.clientboundConfiguration().register(
                XBridgePayload.TYPE,
                XBridgePayload.STREAM_CODEC
        );
        PayloadTypeRegistry.serverboundConfiguration().register(
                XBridgePayload.TYPE,
                XBridgePayload.STREAM_CODEC
        );

        net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen) {
                net.fabricmc.fabric.api.client.screen.v1.Screens.getWidgets(screen).add(
                    net.minecraft.client.gui.components.Button.builder(
                        net.minecraft.network.chat.Component.literal("Xbox Login"),
                        button -> triggerManualAuth()
                    ).bounds(5, 5, 80, 20).build()
                );
            }
        });

        ClientLoginNetworking.registerGlobalReceiver(
                CHANNEL_ID,
                (client, handler, buf, listenerAdder) -> {
                    byte[] data = new byte[buf.readableBytes()];
                    buf.readBytes(data);

                    byte packetType = XBridgeProtocol.identifyPacket(data);

                    if (packetType == XBridgeConstants.PACKET_AUTH_REQUEST) {
                        return handleAuthRequestLogin(data);
                    } else if (packetType == XBridgeConstants.PACKET_AUTH_RESULT) {
                        handleAuthResult(data);
                    }

                    return java.util.concurrent.CompletableFuture.completedFuture(null);
                }
        );

        LOGGER.info("[XBridge] Client-side XBridge initialized successfully");
    }

    private void triggerManualAuth() {
        LOGGER.info("[XBridge] Triggering manual Xbox authentication from menu...");
        authHandler.authenticateWithFallbackAsync(

            url -> {
                LOGGER.info("[XBridge] Interactive flow wants to open: {}", url);
                openBrowserSafely(url.toString());
            },

            deviceCode -> {
                Minecraft.getInstance().execute(() -> {
                    Minecraft.getInstance().keyboardHandler.setClipboard(deviceCode.userCode());
                    openBrowserSafely(deviceCode.verificationUri());
                    net.minecraft.client.gui.components.toasts.SystemToast.add(
                            Minecraft.getInstance().gui.toastManager(),
                            net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                            net.minecraft.network.chat.Component.literal("XBridge Auth"),
                            net.minecraft.network.chat.Component.literal("Code copied: " + deviceCode.userCode())
                    );
                });
                LOGGER.info("[XBridge] Device code: {} at {}", deviceCode.userCode(), deviceCode.verificationUri());
            }
        ).thenAccept(result -> {
            Minecraft.getInstance().execute(() -> {
                net.minecraft.client.gui.components.toasts.SystemToast.add(
                        Minecraft.getInstance().gui.toastManager(),
                        net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                        net.minecraft.network.chat.Component.literal("XBridge Auth"),
                        net.minecraft.network.chat.Component.literal("Login successful! " + result.gamertag())
                );
            });
            LOGGER.info("[XBridge] Manual authentication successful for {}", result.gamertag());
        }).exceptionally(ex -> {
            LOGGER.error("[XBridge] Manual authentication failed", ex);
            Minecraft.getInstance().execute(() -> {
                net.minecraft.client.gui.components.toasts.SystemToast.add(
                        Minecraft.getInstance().gui.toastManager(),
                        net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                        net.minecraft.network.chat.Component.literal("XBridge Error"),
                        net.minecraft.network.chat.Component.literal("Auth failed! Check logs.")
                );
            });
            return null;
        });
    }

        // try native browser first, clipboard as backup
    private void openBrowserSafely(String url) {

        try {
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop desktop = java.awt.Desktop.getDesktop();
                if (desktop.isSupported(java.awt.Desktop.Action.BROWSE)) {
                    desktop.browse(new java.net.URI(url));
                    LOGGER.info("[XBridge] Opened browser via java.awt.Desktop.browse()");
                    return;
                }
            }
        } catch (Exception e) {
            LOGGER.warn("[XBridge] Desktop.browse failed: {}", e.getMessage());
        }

        try {
            new ProcessBuilder("/usr/bin/open", url).start();
            LOGGER.info("[XBridge] Opened browser via /usr/bin/open");
            return;
        } catch (Exception e) {
            LOGGER.warn("[XBridge] /usr/bin/open failed: {}", e.getMessage());
        }

        LOGGER.warn("[XBridge] All browser methods failed. Copying URL to clipboard.");
        Minecraft.getInstance().execute(() -> {
            Minecraft.getInstance().keyboardHandler.setClipboard(url);
            net.minecraft.client.gui.components.toasts.SystemToast.add(
                    Minecraft.getInstance().gui.toastManager(),
                    net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                    net.minecraft.network.chat.Component.literal("Browser Blocked"),
                    net.minecraft.network.chat.Component.literal("URL copied to clipboard! Paste in browser.")
            );
        });
    }

    // handle server challenge
    private java.util.concurrent.CompletableFuture<FriendlyByteBuf> handleAuthRequestLogin(byte[] data) {
        java.util.concurrent.CompletableFuture<FriendlyByteBuf> future = new java.util.concurrent.CompletableFuture<>();

        try {
            AuthRequestPacket request = AuthRequestPacket.deserialize(data);
            LOGGER.info("[XBridge] Received auth challenge from server (protocol v{})", request.protocolVersion());

            authHandler.tryRefreshAsync()
                    .thenAccept(result -> {
                        if (result == null) {
                            LOGGER.warn("[XBridge] Not authenticated! Disconnecting.");

                            future.complete(null);
                            Minecraft.getInstance().execute(() -> {
                                if (Minecraft.getInstance().getConnection() != null) {
                                    Minecraft.getInstance().getConnection().getConnection().disconnect(
                                        net.minecraft.network.chat.Component.literal("You must log in to Xbox via the Multiplayer menu button first!")
                                    );
                                }
                            });
                            return;
                        }

                        LOGGER.info("[XBridge] Using cached Xbox credentials for {}", result.gamertag());

                        try {
                            ClientAuthPayload authPayload = new ClientAuthPayload(
                                    result.xstsToken(),
                                    result.userHash(),
                                    "" 
                            );

                            java.security.PublicKey serverKey = CryptoUtils.getPublicKeyFromBytes(request.publicKey());
                            byte[] encryptedData = CryptoUtils.encrypt(authPayload.serialize(), serverKey);

                            AuthResponsePacket response = new AuthResponsePacket(
                                    XBridgeConstants.PROTOCOL_VERSION,
                                    request.nonce(),
                                    encryptedData
                            );

                            FriendlyByteBuf responseBuf = new FriendlyByteBuf(Unpooled.buffer());
                            responseBuf.writeBytes(response.serialize());

                            LOGGER.info("[XBridge] Sent encrypted auth response for {} (XUID: {})", config.getUsernamePrefix() + result.gamertag(), result.xuid());
                            future.complete(responseBuf);
                        } catch (Exception e) {
                            LOGGER.error("[XBridge] Failed to send auth response", e);
                            future.complete(null);
                        }
                    })
                    .exceptionally(ex -> {
                        LOGGER.error("[XBridge] Authentication check failed", ex);
                        future.complete(null);
                        return null;
                    });

        } catch (Exception e) {
            LOGGER.error("[XBridge] Failed to process auth request", e);
            future.complete(null);
        }

        return future;
    }

    private void handleAuthResult(byte[] data) {
        try {
            AuthResultPacket result = AuthResultPacket.deserialize(data);
            if (result.isSuccess()) {
                LOGGER.info("[XBridge] Authentication successful! Assigned UUID: {}",
                        result.assignedUuid());
            } else {
                LOGGER.warn("[XBridge] Authentication failed: {} (code: {})",
                        result.message(), result.statusCode());
            }
        } catch (Exception e) {
            LOGGER.error("[XBridge] Failed to process auth result", e);
        }
    }

    public record XBridgePayload(byte[] data) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<XBridgePayload> TYPE =
                new CustomPacketPayload.Type<>(CHANNEL_ID);

        public static final StreamCodec<FriendlyByteBuf, XBridgePayload> STREAM_CODEC =
                StreamCodec.ofMember(
                        (payload, buf) -> buf.writeBytes(payload.data()),
                        buf -> {
                            byte[] data = new byte[buf.readableBytes()];
                            buf.readBytes(data);
                            return new XBridgePayload(data);
                        }
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
