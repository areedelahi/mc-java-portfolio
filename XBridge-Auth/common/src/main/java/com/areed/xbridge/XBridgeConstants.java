package com.areed.xbridge;

public final class XBridgeConstants {

    private XBridgeConstants() {}

    public static final String CHANNEL = "xbridge:auth";

    public static final int PROTOCOL_VERSION = 2;

    public static final int NONCE_LENGTH = 16;

        // packet ids
    public static final byte PACKET_AUTH_REQUEST = 0x01;

    public static final byte PACKET_AUTH_RESPONSE = 0x02;

    public static final byte PACKET_AUTH_RESULT = 0x03;

    public static final byte AUTH_SUCCESS = 0x00;
    public static final byte AUTH_INVALID_TOKEN = 0x01;
    public static final byte AUTH_TOKEN_EXPIRED = 0x02;
    public static final byte AUTH_XUID_MISMATCH = 0x03;
    public static final byte AUTH_SERVER_ERROR = 0x04;
    public static final byte AUTH_NONCE_MISMATCH = 0x05;
    public static final byte AUTH_TIMEOUT = 0x06;
    public static final byte AUTH_BLACKLISTED = 0x07;
    public static final byte AUTH_NOT_WHITELISTED = 0x08;

    public static final String ERROR_PREFIX = "XBRIDGE";

    public static final String XBOX_AUTH_URL = "https://user.auth.xboxlive.com/user/authenticate";
    public static final String XSTS_AUTH_URL = "https://xsts.auth.xboxlive.com/xsts/authorize";
    public static final String MC_AUTH_URL = "https://api.minecraftservices.com/authentication/login_with_xbox";
    public static final String XBOX_PROFILE_URL = "https://profile.xboxlive.com/users/xuid(%s)/profile/settings";

    public static final String MS_AUTHORITY = "https://login.microsoftonline.com/consumers/";
    public static final String XBOX_SCOPE = "XboxLive.signin";
    public static final String OFFLINE_SCOPE = "offline_access";
    public static final String XSTS_RELYING_PARTY = "rp://api.minecraftservices.com/";

    public static final String MINESKIN_API_URL = "https://api.mineskin.org/generate/url";

    public static final String DEFAULT_PREFIX = ".";
    public static final int DEFAULT_AUTH_TIMEOUT_SECONDS = 60;

    public static String getResultMessage(byte code) {
        return switch (code) {
            case AUTH_SUCCESS -> "Authentication successful";
            case AUTH_INVALID_TOKEN -> "Invalid Xbox Live token";
            case AUTH_TOKEN_EXPIRED -> "Xbox Live token has expired";
            case AUTH_XUID_MISMATCH -> "XUID does not match token claims";
            case AUTH_SERVER_ERROR -> "Internal server error during authentication";
            case AUTH_NONCE_MISMATCH -> "Authentication nonce mismatch";
            case AUTH_TIMEOUT -> "Authentication timed out";
            case AUTH_BLACKLISTED -> "Your Xbox account has been blacklisted from this server";
            case AUTH_NOT_WHITELISTED -> "Your Xbox account is not whitelisted on this server";
            default -> "Unknown authentication error (code: " + code + ")";
        };
    }
}
