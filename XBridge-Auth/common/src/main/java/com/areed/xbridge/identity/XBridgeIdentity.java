package com.areed.xbridge.identity;

import com.areed.xbridge.auth.XboxAuthResult;
import java.util.UUID;

public record XBridgeIdentity(
        UUID floodgateUuid,
        long xuid,
        String gamertag,
        String prefixedName,
        String xstsToken,
        String userHash
) {

    public static XBridgeIdentity fromAuthResult(XboxAuthResult result, String prefix) {
        UUID uuid = XuidUtils.fromXuid(result.xuid());

        String sanitizedGamertag = result.gamertag().replace(" ", "_");
        String prefixed = prefix + sanitizedGamertag;
        return new XBridgeIdentity(
                uuid,
                result.xuid(),
                result.gamertag(),
                prefixed,
                result.xstsToken(),
                result.userHash()
        );
    }
}
