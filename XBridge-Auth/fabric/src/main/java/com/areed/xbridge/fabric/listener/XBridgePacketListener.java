package com.areed.xbridge.fabric.listener;

import com.areed.xbridge.XBridgeConstants;
import com.areed.xbridge.auth.TokenValidator;
import com.areed.xbridge.config.XBridgeConfig;
import com.areed.xbridge.identity.XBridgeIdentity;
import com.areed.xbridge.identity.XuidUtils;
import com.areed.xbridge.protocol.*;
import com.areed.xbridge.skin.SkinData;
import com.areed.xbridge.skin.SkinHandler;
import com.areed.xbridge.fabric.XBridgeFabricServer;
import com.areed.xbridge.fabric.XBridgeFabricMod;
import com.github.retrooper.packetevents.event.*;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.configuration.server.WrapperConfigServerPluginMessage;
import com.github.retrooper.packetevents.wrapper.configuration.server.WrapperConfigServerKeepAlive;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class XBridgePacketListener extends PacketListenerAbstract {

    private final XBridgeFabricServer server;
    private final XBridgeConfig config;
    private final SkinHandler skinHandler;
    private final Map<Object, byte[]> pendingNonces;
    private final Map<UUID, XBridgeIdentity> verifiedPlayers;
    private final java.security.KeyPair rsaKeyPair;

    private final Set<Object> xbridgeClients = ConcurrentHashMap.newKeySet();

    private int tickCounter = 0;

    public XBridgePacketListener(
            XBridgeFabricServer server,
            XBridgeConfig config,
            SkinHandler skinHandler,
            Map<Object, byte[]> pendingNonces,
            Map<UUID, XBridgeIdentity> verifiedPlayers,
            java.security.KeyPair rsaKeyPair) {
        super(PacketListenerPriority.HIGH);
        this.server = server;
        this.config = config;
        this.skinHandler = skinHandler;
        this.pendingNonces = pendingNonces;
        this.verifiedPlayers = verifiedPlayers;
        this.rsaKeyPair = rsaKeyPair;

        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(mcServer -> {
            tickCounter++;
            if (tickCounter >= 100) { 
                tickCounter = 0;
                for (Object channelObj : xbridgeClients) {
                    try {
                        io.netty.channel.Channel channel = (io.netty.channel.Channel) channelObj;
                        Object connection = channel.pipeline().get("packet_handler");
                        if (connection != null) {
                            java.lang.reflect.Field listenerField = null;
                            Class<?> w = connection.getClass();
                            while(w != null && listenerField == null) {
                                try { listenerField = w.getDeclaredField("packetListener"); } catch(Exception ignored) { w = w.getSuperclass(); }
                            }
                            if (listenerField != null) {
                                listenerField.setAccessible(true);
                                Object loginListener = listenerField.get(connection);
                                if (loginListener != null) {
                                    java.lang.reflect.Field tickField = null;
                                    Class<?> walk = loginListener.getClass();
                                    while (walk != null && tickField == null) {
                                        try { tickField = walk.getDeclaredField("tick"); break; } catch (NoSuchFieldException ignored) { walk = walk.getSuperclass(); }
                                    }
                                    if (tickField != null) {
                                        tickField.setAccessible(true);
                                        tickField.setInt(loginListener, 0);
                                    }
                                }
                            }
                        }
                    } catch (Exception ignored) { }
                }
            }
        });
    }

    @Override
        // intercept auth requests
    public void onPacketReceive(PacketReceiveEvent event) {

        if (event.getPacketType() == PacketType.Handshaking.Client.HANDSHAKE) {
            var handshake = new com.github.retrooper.packetevents.wrapper.handshaking.client.WrapperHandshakingClientHandshake(event);
            String serverAddress = handshake.getServerAddress();
            if (serverAddress != null && serverAddress.contains("\0XBRIDGE\0")) {
                xbridgeClients.add(event.getChannel());
                handshake.setServerAddress(serverAddress.replace("\0XBRIDGE\0", ""));
            }
            return;
        }
        if (event.getPacketType() == PacketType.Login.Client.LOGIN_START) {
            if (xbridgeClients.contains(event.getChannel())) {
                try {
                    com.github.retrooper.packetevents.wrapper.login.client.WrapperLoginClientLoginStart loginStart = 
                        new com.github.retrooper.packetevents.wrapper.login.client.WrapperLoginClientLoginStart(event);
                    
                    if (config.getBypassedUsernames().contains(loginStart.getUsername())) {
                        return; // Let vanilla handle this offline player
                    }

                    io.netty.channel.Channel channel = (io.netty.channel.Channel) event.getUser().getChannel();
                    Object connection = channel.pipeline().get("packet_handler");

                    if (connection != null) {
                        java.lang.reflect.Field packetListenerField = null;
                        Class<?> walk = connection.getClass();
                        while (walk != null && packetListenerField == null) {
                            try {
                                packetListenerField = walk.getDeclaredField("packetListener");
                            } catch (NoSuchFieldException ignored) {
                                walk = walk.getSuperclass();
                            }
                        }
                        if (packetListenerField == null) return;
                        
                        packetListenerField.setAccessible(true);
                        Object loginListener = packetListenerField.get(connection);

                        if (loginListener == null) return;

                        Class<?> listenerClass = loginListener.getClass();
                        java.lang.reflect.Field stateField = null;
                        walk = listenerClass;
                        while (walk != null && walk != Object.class) {
                            try {
                                stateField = walk.getDeclaredField("state");
                                break;
                            } catch (NoSuchFieldException ignored) {
                                walk = walk.getSuperclass();
                            }
                        }

                        if (stateField != null) {
                            stateField.setAccessible(true);
                            Class<?> stateEnumClass = stateField.getType();
                            Object negotiatingState = null;
                            for (Object enumConstant : stateEnumClass.getEnumConstants()) {
                                if (enumConstant.toString().equals("NEGOTIATING")) {
                                    negotiatingState = enumConstant;
                                    break;
                                }
                            }

                            if (negotiatingState != null) {
                                stateField.set(loginListener, negotiatingState);
                                event.setCancelled(true);

                                try {
                                    com.areed.xbridge.protocol.AuthRequestPacket request = com.areed.xbridge.protocol.AuthRequestPacket.create(rsaKeyPair.getPublic().getEncoded());
                                    pendingNonces.put(event.getChannel(), request.nonce());
                                    byte[] data = request.serialize();

                                    com.github.retrooper.packetevents.wrapper.login.server.WrapperLoginServerPluginRequest pluginMessage = 
                                        new com.github.retrooper.packetevents.wrapper.login.server.WrapperLoginServerPluginRequest(
                                            100000, com.areed.xbridge.XBridgeConstants.CHANNEL, data);

                                    event.getUser().sendPacket(pluginMessage);

                                    if (config.isDebugLogging()) {
                                        XBridgeFabricMod.LOGGER.info("[XBridge] Sent Login phase auth challenge to " + event.getUser().getAddress());
                                    }
                                } catch (Exception e) {
                                    XBridgeFabricMod.LOGGER.error("Failed to send login auth request: " + e.getMessage());
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    XBridgeFabricMod.LOGGER.error("[XBridge] Failed to intercept LOGIN_START: " + e.getMessage());
                }
            }
            return;
        }

        if (event.getPacketType() == PacketType.Login.Client.LOGIN_PLUGIN_RESPONSE) {
            com.github.retrooper.packetevents.wrapper.login.client.WrapperLoginClientPluginResponse responsePacket = 
                new com.github.retrooper.packetevents.wrapper.login.client.WrapperLoginClientPluginResponse(event);

            if (responsePacket.isSuccessful()) {
                byte[] data = responsePacket.getData();
                if (data == null || data.length == 0) return;

                byte packetId = com.areed.xbridge.protocol.XBridgeProtocol.identifyPacket(data);
                if (packetId == com.areed.xbridge.XBridgeConstants.PACKET_AUTH_RESPONSE && pendingNonces.containsKey(event.getChannel())) {
                    event.setCancelled(true); 

                    try {
                        com.areed.xbridge.protocol.AuthResponsePacket response = com.areed.xbridge.protocol.AuthResponsePacket.deserialize(data);
                        byte[] expectedNonce = pendingNonces.remove(event.getChannel());
                        if (expectedNonce == null) {
                            event.getUser().closeConnection();
                            return;
                        }

                        byte[] decryptedPayload = com.areed.xbridge.auth.CryptoUtils.decrypt(
                                response.encryptedPayload(), rsaKeyPair.getPrivate());
                        com.areed.xbridge.protocol.ClientAuthPayload authPayload = com.areed.xbridge.protocol.ClientAuthPayload.deserialize(decryptedPayload);

                        com.areed.xbridge.auth.TokenValidator.validateAsync(authPayload.xstsToken(), authPayload.userHash())
                            .thenCompose(result -> {
                                if (!result.valid()) return java.util.concurrent.CompletableFuture.completedFuture(result);
                                String uuidStr = com.areed.xbridge.identity.XuidUtils.fromXuid(result.xuid()).toString();
                                if (skinHandler.hasCachedSkin(uuidStr)) {
                                    return java.util.concurrent.CompletableFuture.completedFuture(result);
                                }
                                return skinHandler.fetchBedrockSkin(uuidStr, result.xuid())
                                        .exceptionally(ex -> null)
                                        .thenApply(skinData -> result); 
                            })
                            .thenAccept(result -> {
                                if (result == null || !result.valid()) {
                                    event.getUser().closeConnection();
                                    return;
                                }
                                try {
                                    String xuidStr = String.valueOf(result.xuid());
                                    if (!config.isAllowed(xuidStr)) {
                                        event.getUser().closeConnection();
                                        return;
                                    }

                                    var authResult = new com.areed.xbridge.auth.XboxAuthResult(
                                            authPayload.xstsToken(), authPayload.userHash(),
                                            result.xuid(), result.gamertag()
                                    );
                                    com.areed.xbridge.identity.XBridgeIdentity identity = com.areed.xbridge.identity.XBridgeIdentity.fromAuthResult(authResult, config.getUsernamePrefix());

                                    io.netty.channel.Channel channel = (io.netty.channel.Channel) event.getUser().getChannel();
                                    Object connection = channel.pipeline().get("packet_handler");
                                    
                                    java.lang.reflect.Field listenerField = null;
                                    Class<?> w = connection.getClass();
                                    while(w != null && listenerField == null) {
                                        try { listenerField = w.getDeclaredField("packetListener"); } catch(Exception ignored) { w = w.getSuperclass(); }
                                    }
                                    if(listenerField == null) return;
                                    listenerField.setAccessible(true);
                                    Object loginListener = listenerField.get(connection);

                                    Class<?> gameProfileClass = Class.forName("com.mojang.authlib.GameProfile");
                                    Object realProfile = null;
                                    boolean isRecord = false;
                                    try {
                                        gameProfileClass.getMethod("properties");
                                        isRecord = true;
                                    } catch (NoSuchMethodException e) {
                                        isRecord = false;
                                    }

                                    try {
                                        com.areed.xbridge.skin.SkinData cachedSkin = skinHandler.getCachedSkin(identity.floodgateUuid().toString());
                                        
                                        if (isRecord) {
                                            // 1.20+ immutable records
                                            Class<?> multimapClass = Class.forName("com.google.common.collect.LinkedHashMultimap");
                                            Object multimap = multimapClass.getMethod("create").invoke(null);
                                            
                                            if (cachedSkin != null && cachedSkin.isSigned()) {
                                                Class<?> propertyClass = Class.forName("com.mojang.authlib.properties.Property");
                                                Object textureProperty = propertyClass.getConstructor(String.class, String.class, String.class)
                                                        .newInstance("textures", cachedSkin.value(), cachedSkin.signature());
                                                        
                                                java.lang.reflect.Method putMethod = null;
                                                for (java.lang.reflect.Method m : multimap.getClass().getMethods()) {
                                                    if (m.getName().equals("put") && m.getParameterCount() == 2) {
                                                        putMethod = m;
                                                        break;
                                                    }
                                                }
                                                if (putMethod != null) {
                                                    putMethod.invoke(multimap, "textures", textureProperty);
                                                }
                                            }
                                            
                                            Class<?> propertyMapClass = Class.forName("com.mojang.authlib.properties.PropertyMap");
                                            Class<?> multimapIface = Class.forName("com.google.common.collect.Multimap");
                                            Object propertyMap = propertyMapClass.getConstructor(multimapIface).newInstance(multimap);
                                            
                                            realProfile = gameProfileClass.getConstructor(java.util.UUID.class, String.class, propertyMapClass)
                                                    .newInstance(identity.floodgateUuid(), identity.prefixedName(), propertyMap);
                                        } else {
                                            // Pre-1.20 mutable classes
                                            realProfile = gameProfileClass.getConstructor(java.util.UUID.class, String.class)
                                                    .newInstance(identity.floodgateUuid(), identity.prefixedName());
                                                    
                                            if (cachedSkin != null && cachedSkin.isSigned()) {
                                                Object propertyMap = gameProfileClass.getMethod("getProperties").invoke(realProfile);
                                                Class<?> propertyClass = Class.forName("com.mojang.authlib.properties.Property");
                                                Object textureProperty = propertyClass.getConstructor(String.class, String.class, String.class)
                                                        .newInstance("textures", cachedSkin.value(), cachedSkin.signature());
                                                        
                                                java.lang.reflect.Method putMethod = null;
                                                for (java.lang.reflect.Method m : propertyMap.getClass().getMethods()) {
                                                    if (m.getName().equals("put") && m.getParameterCount() == 2) {
                                                        putMethod = m;
                                                        break;
                                                    }
                                                }
                                                if (putMethod != null) {
                                                    putMethod.invoke(propertyMap, "textures", textureProperty);
                                                }
                                            }
                                        }
                                    } catch (Exception skinEx) {
                                        XBridgeFabricMod.LOGGER.error("Failed to inject Bedrock skin", skinEx);
                                        if (realProfile == null) {
                                            realProfile = gameProfileClass.getConstructor(java.util.UUID.class, String.class)
                                                    .newInstance(identity.floodgateUuid(), identity.prefixedName());
                                        }
                                    }
                                    
                                    verifiedPlayers.put(identity.floodgateUuid(), identity);

                                    java.lang.reflect.Field profileField = null;
                                    Class<?> walk = loginListener.getClass();
                                    while (walk != null && profileField == null) {
                                        for(String fn : new String[]{"gameProfile", "authenticatedProfile"}) {
                                            try { profileField = walk.getDeclaredField(fn); break; } catch (NoSuchFieldException ignored) { }
                                        }
                                        if(profileField == null) walk = walk.getSuperclass();
                                    }
                                    if (profileField != null) {
                                        profileField.setAccessible(true);
                                        profileField.set(loginListener, realProfile);
                                    }

                                    java.lang.reflect.Field stateField = null;
                                    walk = loginListener.getClass();
                                    while (walk != null && stateField == null) {
                                        try { stateField = walk.getDeclaredField("state"); break; } catch (NoSuchFieldException ignored) { walk = walk.getSuperclass(); }
                                    }
                                    if (stateField != null) {
                                        stateField.setAccessible(true);
                                        for (Object enumConstant : stateField.getType().getEnumConstants()) {
                                            if (enumConstant.toString().equals("READY_TO_ACCEPT") || enumConstant.toString().equals("VERIFYING")) {
                                                stateField.set(loginListener, enumConstant);
                                                break;
                                            }
                                        }
                                    }

                                    try {
                                        loginListener.getClass().getMethod("tick").invoke(loginListener);
                                    } catch (Exception e) { }

                                    XBridgeFabricMod.LOGGER.info("[XBridge] Login Phase Auth Success for " + identity.prefixedName());

                                } catch (Exception e) {
                                    XBridgeFabricMod.LOGGER.error("Failed to inject real profile: " + e.getMessage());
                                }
                            });
                    } catch (Exception e) {
                        event.getUser().closeConnection();
                    }
                }
            }
        }
    }

    public boolean isXbridgeClient(io.netty.channel.Channel channel) {
        return xbridgeClients.contains(channel);
    }

    @Override
    public void onUserDisconnect(UserDisconnectEvent event) {
        Object channel = event.getUser() != null ? event.getUser().getChannel() : null;
        if (channel != null) {
            pendingNonces.remove(channel);
            xbridgeClients.remove(channel);
        }
    }
}
