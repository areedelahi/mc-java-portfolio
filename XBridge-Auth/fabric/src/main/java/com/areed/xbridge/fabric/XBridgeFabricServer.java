package com.areed.xbridge.fabric;

import com.areed.xbridge.XBridgeConstants;
import com.areed.xbridge.config.XBridgeConfig;
import com.areed.xbridge.identity.XBridgeIdentity;
import com.areed.xbridge.skin.SkinHandler;
import com.areed.xbridge.fabric.command.XBridgeCommand;
import com.areed.xbridge.fabric.command.XSkinCommand;
import com.areed.xbridge.fabric.listener.PlayerConnectionListener;
import com.areed.xbridge.fabric.listener.XBridgePacketListener;
import com.github.retrooper.packetevents.PacketEvents;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class XBridgeFabricServer implements DedicatedServerModInitializer {

    private static XBridgeFabricServer instance;
    private XBridgeConfig config;
    private SkinHandler skinHandler;
    
    private final Map<Object, byte[]> pendingNonces = new ConcurrentHashMap<>();
    private final Map<UUID, XBridgeIdentity> verifiedPlayers = new ConcurrentHashMap<>();
    private java.security.KeyPair rsaKeyPair;

    @Override
    public void onInitializeServer() {
        instance = this;

        try {
            rsaKeyPair = com.areed.xbridge.auth.CryptoUtils.generateKeyPair();
            XBridgeFabricMod.LOGGER.info("[XBridge] Generated new 2048-bit RSA keypair for this session");
        } catch (Exception e) {
            XBridgeFabricMod.LOGGER.error("[XBridge] Failed to generate RSA keypair! Disabling logic.");
            return;
        }

        Path configDir = FabricLoader.getInstance().getConfigDir().resolve("xbridge");
        configDir.toFile().mkdirs();
        Path configFile = configDir.resolve("config.json");

        try {
            config = XBridgeConfig.load(configFile);
        } catch (Exception e) {
            XBridgeFabricMod.LOGGER.error("[XBridge] Failed to load config: " + e.getMessage());
            config = new XBridgeConfig();
        }

        if (config.getClientId().isEmpty()) {
            XBridgeFabricMod.LOGGER.warn("╔════════════════════════════════════════════════╗");
            XBridgeFabricMod.LOGGER.warn("║  XBridge: No Client ID configured!            ║");
            XBridgeFabricMod.LOGGER.warn("║  Set 'clientId' in config/xbridge/config.json ║");
            XBridgeFabricMod.LOGGER.warn("║  See: https://portal.azure.com                ║");
            XBridgeFabricMod.LOGGER.warn("╚════════════════════════════════════════════════╝");
        }

        Path skinDir = configDir.resolve("skins");
        skinHandler = new SkinHandler(skinDir);
        try {
            skinHandler.initialize();
            String[] skins = skinDir.toFile().list();
            int count = skins != null ? skins.length : 0;
            XBridgeFabricMod.LOGGER.info("[XBridge] Loaded " + count + " cached skins");
        } catch (Exception e) {
            XBridgeFabricMod.LOGGER.error("[XBridge] Failed to initialize skin handler: " + e.getMessage());
        }

        XBridgePacketListener packetListener = new XBridgePacketListener(
                this, config, skinHandler, pendingNonces, verifiedPlayers, rsaKeyPair);
        PacketEvents.getAPI().getEventManager().registerListener(packetListener);
        PacketEvents.getAPI().getSettings().checkForUpdates(false).bStats(false);
        PacketEvents.getAPI().init();

        net.fabricmc.fabric.api.networking.v1.ServerLoginNetworking.registerGlobalReceiver(
                net.minecraft.resources.Identifier.parse(XBridgeConstants.CHANNEL),
                (server, handler, understood, buf, synchronizer, responseSender) -> {}
        );

        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register(new PlayerConnectionListener(this, verifiedPlayers));
        ServerPlayConnectionEvents.DISCONNECT.register(new PlayerConnectionListener(this, verifiedPlayers));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            XBridgeCommand.register(dispatcher, this, config, verifiedPlayers);
            XSkinCommand.register(dispatcher, this, skinHandler, verifiedPlayers);
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (PacketEvents.getAPI() != null) {
                PacketEvents.getAPI().terminate();
            }
        });

        XBridgeFabricMod.LOGGER.info("╔════════════════════════════════════════════════╗");
        XBridgeFabricMod.LOGGER.info("║  XBridge Server enabled!                       ║");
        XBridgeFabricMod.LOGGER.info("║  Protocol version: " + XBridgeConstants.PROTOCOL_VERSION + "                          ║");
        XBridgeFabricMod.LOGGER.info("║  Prefix: \"" + config.getUsernamePrefix() + "\"                                  ║");
        XBridgeFabricMod.LOGGER.info("╚════════════════════════════════════════════════╝");
    }

    public static XBridgeFabricServer getInstance() { return instance; }
    public XBridgeConfig getXBridgeConfig() { return config; }
    public SkinHandler getSkinHandler() { return skinHandler; }
    
    public XBridgeIdentity getIdentity(UUID uuid) {
        return verifiedPlayers.get(uuid);
    }
}
