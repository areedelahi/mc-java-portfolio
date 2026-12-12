package com.areed.xbridge.auth;

public record XboxAuthResult(
        String xstsToken,
        String userHash,
        long xuid,
        String gamertag
) {

    public String toIdentityToken() {
        return "XBL3.0 x=" + userHash + ";" + xstsToken;
    }
}
