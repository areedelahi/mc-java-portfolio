package com.areed.xbridge.identity;

import java.util.UUID;

public final class XuidUtils {

    private XuidUtils() {}

    public static UUID fromXuid(long xuid) {

        return new UUID(0L, xuid);
    }

    public static UUID fromXuid(String xuid) {
        return fromXuid(Long.parseUnsignedLong(xuid));
    }

    public static long toXuid(UUID uuid) {
        if (!isFloodgateUuid(uuid)) {
            throw new IllegalArgumentException(
                    "Not a Floodgate UUID: most significant bits are not zero. Got: " + uuid);
        }
        return uuid.getLeastSignificantBits();
    }

    public static boolean isFloodgateUuid(UUID uuid) {
        return uuid.getMostSignificantBits() == 0L;
    }

    public static String toHex(long xuid) {
        return String.format("%016x", xuid);
    }
}
