package com.areed.xbridge.config;

import com.areed.xbridge.XBridgeConstants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class XBridgeConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private String clientId = "98f7077a-f648-4861-8174-f86986364037";

    private String usernamePrefix = XBridgeConstants.DEFAULT_PREFIX;

    private boolean enableSkins = true;

    private boolean autoFetchBedrockSkin = true;

    private int authTimeoutSeconds = XBridgeConstants.DEFAULT_AUTH_TIMEOUT_SECONDS;

    private boolean whitelistEnabled = false;

    private List<String> whitelist = new ArrayList<>();

    private List<String> blacklist = new ArrayList<>();

    private List<String> bypassedUsernames = new ArrayList<>();

    private String noModMessage = "§c§lXBridge Required\\n\\n§7This server requires the XBridge mod to join.\\n§7Download it at: §bhttps://example.com/xbridge";

    private boolean debugLogging = false;

    public String getClientId() { return clientId; }
    public String getUsernamePrefix() { return usernamePrefix; }
    public boolean isEnableSkins() { return enableSkins; }
    public boolean isAutoFetchBedrockSkin() { return autoFetchBedrockSkin; }
    public int getAuthTimeoutSeconds() { return authTimeoutSeconds; }
    public boolean isWhitelistEnabled() { return whitelistEnabled; }
    public List<String> getWhitelist() { return whitelist; }
    public List<String> getBlacklist() { return blacklist; }
    public List<String> getBypassedUsernames() { return bypassedUsernames; }
    public String getNoModMessage() { return noModMessage; }
    public boolean isDebugLogging() { return debugLogging; }

    public void setClientId(String clientId) { this.clientId = clientId; }

    public boolean isBlacklisted(String xuid) {
        return blacklist.contains(xuid);
    }

    public boolean isAllowed(String xuid) {
        if (isBlacklisted(xuid)) return false;
        if (whitelistEnabled) return whitelist.contains(xuid);
        return true;
    }

    public static XBridgeConfig load(Path path) throws IOException {
        if (Files.exists(path)) {
            String json = Files.readString(path);
            XBridgeConfig config = GSON.fromJson(json, XBridgeConfig.class);

            config.save(path);
            return config;
        } else {
            XBridgeConfig config = new XBridgeConfig();
            config.save(path);
            return config;
        }
    }

    public void save(Path path) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, GSON.toJson(this));
    }
}
