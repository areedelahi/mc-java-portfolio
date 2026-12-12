package com.areed.xbridge.skin;

public record SkinData(String value, String signature, String url) {

    public boolean isSigned() {
        return signature != null && !signature.isEmpty();
    }
}
