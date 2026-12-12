package com.areed.xbridge.skin;

import com.areed.xbridge.XBridgeConstants;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class SkinHandler {

    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private final ConcurrentHashMap<String, SkinData> skinCache = new ConcurrentHashMap<>();

    private final Path skinCacheDir;

    public SkinHandler(Path skinCacheDir) {
        this.skinCacheDir = skinCacheDir;
    }

    public void initialize() throws IOException {
        Files.createDirectories(skinCacheDir);

        try (var stream = Files.list(skinCacheDir)) {
            stream.filter(p -> p.toString().endsWith(".json"))
                    .forEach(path -> {
                        try {
                            String json = Files.readString(path);
                            SkinData data = GSON.fromJson(json, SkinData.class);
                            String uuid = path.getFileName().toString().replace(".json", "");
                                        // cache textures to prevent ratelimits
            skinCache.put(uuid, data);
                        } catch (Exception e) {
                            System.err.println("[XBridge] Failed to load cached skin: " + path);
                        }
                    });
        }
    }

        // grab bedrock skin via geyser
    public SkinData getCachedSkin(String uuid) {
        return skinCache.get(uuid);
    }

    public CompletableFuture<SkinData> fetchSkinFromUrl(String uuid, String skinUrl) {
        JsonObject body = new JsonObject();
        body.addProperty("url", skinUrl);
        body.addProperty("visibility", 0); 

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(XBridgeConstants.MINESKIN_API_URL))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new RuntimeException(
                                "MineSkin API returned HTTP " + response.statusCode()
                                        + ": " + response.body());
                    }

                    JsonObject json = GSON.fromJson(response.body(), JsonObject.class);
                    JsonObject texture = json.getAsJsonObject("data")
                            .getAsJsonObject("texture");

                    String value = texture.get("value").getAsString();
                    String signature = texture.get("signature").getAsString();
                    String textureUrl = texture.has("url")
                            ? texture.get("url").getAsString() : skinUrl;

                    SkinData skinData = new SkinData(value, signature, textureUrl);

                    skinCache.put(uuid, skinData);
                    persistSkin(uuid, skinData);

                    return skinData;
                });
    }

    public CompletableFuture<SkinData> fetchBedrockSkin(String uuid, long xuid) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.geysermc.org/v2/skin/" + xuid))
                .header("Accept", "application/json")
                .GET()
                .build();

        return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        return null; 
                    }

                    JsonObject json = GSON.fromJson(response.body(), JsonObject.class);
                    if (!json.has("value") || !json.has("signature")) {
                        return null;
                    }

                    String value = json.get("value").getAsString();
                    String signature = json.get("signature").getAsString();
                    String textureId = json.has("texture_id") ? json.get("texture_id").getAsString() : "";
                    String textureUrl = textureId.isEmpty() ? "" : "http://textures.minecraft.net/texture/" + textureId;

                    SkinData skinData = new SkinData(value, signature, textureUrl);

                    skinCache.put(uuid, skinData);
                    persistSkin(uuid, skinData);

                    return skinData;
                });
    }

    public void clearSkin(String uuid) {
        skinCache.remove(uuid);
        try {
            Files.deleteIfExists(skinCacheDir.resolve(uuid + ".json"));
        } catch (IOException e) {
            System.err.println("[XBridge] Failed to delete cached skin for " + uuid);
        }
    }

    public boolean hasCachedSkin(String uuid) {
        return skinCache.containsKey(uuid);
    }

    private void persistSkin(String uuid, SkinData data) {
        try {
            Files.createDirectories(skinCacheDir);
            Path file = skinCacheDir.resolve(uuid + ".json");
            Files.writeString(file, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[XBridge] Failed to persist skin for " + uuid + ": " + e.getMessage());
        }
    }
}
