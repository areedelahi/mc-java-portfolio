package com.areed.xbridge.auth;

import com.areed.xbridge.XBridgeConstants;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.microsoft.aad.msal4j.*;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class MicrosoftAuthHandler {

    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private final String clientId;
    private final Path tokenCacheDir;
    private PublicClientApplication msalApp;
    private IAccount cachedAccount;

    public MicrosoftAuthHandler(String clientId, Path tokenCacheDir) {
        this.clientId = clientId;
        this.tokenCacheDir = tokenCacheDir;
    }

    public void initialize() throws Exception {
                // init msal app
        msalApp = PublicClientApplication.builder(clientId)
                .authority(XBridgeConstants.MS_AUTHORITY)
                .build();

        Path cacheFile = tokenCacheDir.resolve("msal_cache.json");
        if (Files.exists(cacheFile)) {
            String cacheData = Files.readString(cacheFile);
            msalApp.tokenCache().deserialize(cacheData);
        }

        var accounts = msalApp.getAccounts().join();
        if (accounts != null && !accounts.isEmpty()) {
            cachedAccount = accounts.iterator().next();
        }
    }

    public CompletableFuture<XboxAuthResult> tryRefreshAsync() {
        if (cachedAccount == null) {
            return CompletableFuture.completedFuture(null);
        }

        try {
            SilentParameters params = SilentParameters.builder(
                    Set.of(XBridgeConstants.XBOX_SCOPE, XBridgeConstants.OFFLINE_SCOPE),
                    cachedAccount
            ).build();

            return msalApp.acquireTokenSilently(params)
                    .thenCompose(result -> {
                        persistCache();
                        return exchangeFullChain(result.accessToken());
                    })
                    .exceptionally(ex -> null);
        } catch (Exception e) {
            return CompletableFuture.completedFuture(null);
        }
    }

        // fallback to manual device flow if browser is blocked
    public CompletableFuture<XboxAuthResult> authenticateWithFallbackAsync(
            OpenBrowserAction browserAction, Consumer<DeviceCode> deviceCodeConsumer) {

        try {
            SystemBrowserOptions browserOptions = SystemBrowserOptions.builder()
                    .openBrowserAction(browserAction)
                    .build();

            InteractiveRequestParameters interactiveParams = InteractiveRequestParameters.builder(
                    new java.net.URI("http://localhost"))
                    .scopes(Set.of(XBridgeConstants.XBOX_SCOPE, XBridgeConstants.OFFLINE_SCOPE))
                    .systemBrowserOptions(browserOptions)
                    .prompt(com.microsoft.aad.msal4j.Prompt.SELECT_ACCOUNT)
                    .build();

            return msalApp.acquireToken(interactiveParams)
                    .thenCompose(result -> {
                        cachedAccount = result.account();
                        persistCache();
                        return exchangeFullChain(result.accessToken());
                    })
                    .exceptionallyCompose(ex -> {
                        System.out.println("[XBridge] Interactive flow failed (" + ex.getMessage() + "), falling back to Device Code...");
                        return authenticateDeviceCodeAsync(deviceCodeConsumer);
                    });
        } catch (Throwable t) {
            System.out.println("[XBridge] Interactive flow threw exception (" + t.getMessage() + "), falling back to Device Code...");
            return authenticateDeviceCodeAsync(deviceCodeConsumer);
        }
    }

    private CompletableFuture<XboxAuthResult> authenticateDeviceCodeAsync(Consumer<DeviceCode> deviceCodeConsumer) {
        DeviceCodeFlowParameters params = DeviceCodeFlowParameters.builder(
                Set.of(XBridgeConstants.XBOX_SCOPE, XBridgeConstants.OFFLINE_SCOPE),
                challenge -> deviceCodeConsumer.accept(challenge)
        ).build();

        return msalApp.acquireToken(params)
                .thenCompose(result -> {
                    cachedAccount = result.account();
                    persistCache();
                    return exchangeFullChain(result.accessToken());
                });
    }

    public void clearCache() {
        cachedAccount = null;
        try {
            Path cacheFile = tokenCacheDir.resolve("msal_cache.json");
            Files.deleteIfExists(cacheFile);
        } catch (IOException e) {

        }
    }

    // do the xbox live token dance
    private CompletableFuture<XboxAuthResult> exchangeFullChain(String msAccessToken) {
        return exchangeForXblToken(msAccessToken)
                .thenCompose(this::exchangeForXstsToken);
    }

    private CompletableFuture<XblResponse> exchangeForXblToken(String msAccessToken) {
        JsonObject properties = new JsonObject();
        properties.addProperty("AuthMethod", "RPS");
        properties.addProperty("SiteName", "user.auth.xboxlive.com");
        properties.addProperty("RpsTicket", "d=" + msAccessToken);

        JsonObject body = new JsonObject();
        body.add("Properties", properties);
        body.addProperty("RelyingParty", "http://auth.xboxlive.com");
        body.addProperty("TokenType", "JWT");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(XBridgeConstants.XBOX_AUTH_URL))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new AuthenticationException(
                                "XBRIDGE-004", "XBL auth failed: HTTP " + response.statusCode()
                                        + " - " + response.body());
                    }
                    JsonObject json = GSON.fromJson(response.body(), JsonObject.class);
                    String token = json.get("Token").getAsString();
                    String userHash = json.getAsJsonObject("DisplayClaims")
                            .getAsJsonArray("xui").get(0).getAsJsonObject()
                            .get("uhs").getAsString();
                    return new XblResponse(token, userHash);
                });
    }

    private CompletableFuture<XboxAuthResult> exchangeForXstsToken(XblResponse xblResponse) {
        JsonArray userTokens = new JsonArray();
        userTokens.add(xblResponse.token());

        JsonObject properties = new JsonObject();
        properties.addProperty("SandboxId", "RETAIL");
        properties.add("UserTokens", userTokens);

        JsonObject body = new JsonObject();
        body.add("Properties", properties);
        body.addProperty("RelyingParty", "http://xboxlive.com");
        body.addProperty("TokenType", "JWT");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(XBridgeConstants.XSTS_AUTH_URL))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new AuthenticationException(
                                "XBRIDGE-004", "XSTS auth failed: HTTP " + response.statusCode()
                                        + " - " + response.body());
                    }
                    JsonObject json = GSON.fromJson(response.body(), JsonObject.class);
                    String xstsToken = json.get("Token").getAsString();

                    // parse xuid & gamertag
                    JsonObject xui = json.getAsJsonObject("DisplayClaims")
                            .getAsJsonArray("xui").get(0).getAsJsonObject();

                    String xid = xui.get("xid").getAsString();
                    String gamertag = xui.get("gtg").getAsString();
                    long xuid = Long.parseUnsignedLong(xid);

                    return new XboxAuthResult(xstsToken, xblResponse.userHash(), xuid, gamertag);
                });
    }

    private void persistCache() {
        try {
            Files.createDirectories(tokenCacheDir);
            Path cacheFile = tokenCacheDir.resolve("msal_cache.json");
            Files.writeString(cacheFile, msalApp.tokenCache().serialize());
        } catch (IOException e) {

            System.err.println("[XBridge] Failed to persist token cache: " + e.getMessage());
        }
    }

    private record XblResponse(String token, String userHash) {}
}
