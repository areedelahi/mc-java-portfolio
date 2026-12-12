package com.areed.xbridge.auth;

import com.areed.xbridge.XBridgeConstants;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class TokenValidator {

    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    public static CompletableFuture<ValidationResult> validateAsync(String xstsToken, String userHash) {

        String authHeader = "XBL3.0 x=" + userHash + ";" + xstsToken;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://profile.xboxlive.com/users/me/profile/settings?settings=Gamertag"))
                .header("Authorization", authHeader)
                .header("x-xbl-contract-version", "2")
                .header("Accept", "application/json")
                .GET()
                .build();

        return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            JsonObject json = GSON.fromJson(response.body(), JsonObject.class);
                            JsonObject profileUser = json.getAsJsonArray("profileUsers").get(0).getAsJsonObject();

                            long trueXuid = Long.parseUnsignedLong(profileUser.get("id").getAsString());
                            String trueGamertag = profileUser.getAsJsonArray("settings")
                                    .get(0).getAsJsonObject()
                                    .get("value").getAsString();

                            return new ValidationResult(true, XBridgeConstants.AUTH_SUCCESS,
                                    "Token validated securely", trueXuid, trueGamertag);

                        } catch (Exception e) {
                            return new ValidationResult(false, XBridgeConstants.AUTH_SERVER_ERROR,
                                    "Failed to parse Xbox Live profile: " + e.getMessage(), 0, null);
                        }
                    } else if (response.statusCode() == 401 || response.statusCode() == 403) {
                        return new ValidationResult(false, XBridgeConstants.AUTH_INVALID_TOKEN,
                                "Invalid or expired XSTS token", 0, null);
                    } else {
                        return new ValidationResult(false, XBridgeConstants.AUTH_SERVER_ERROR,
                                "Xbox Live returned HTTP " + response.statusCode(), 0, null);
                    }
                })
                .exceptionally(ex -> new ValidationResult(false, XBridgeConstants.AUTH_SERVER_ERROR,
                        "Validation request failed: " + ex.getMessage(), 0, null));
    }

    public record ValidationResult(boolean valid, byte code, String message, long xuid, String gamertag) {}
}
