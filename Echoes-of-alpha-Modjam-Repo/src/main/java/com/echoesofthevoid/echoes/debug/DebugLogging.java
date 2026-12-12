package com.echoesofthevoid.echoes.debug;

import com.echoesofthevoid.echoes.EchoesOfTheVoid;

public final class DebugLogging {
    private static volatile boolean enabled;

    private DebugLogging() {}

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        EchoesOfTheVoid.LOGGER.info("Detailed horror logging {}.", value ? "enabled" : "disabled");
    }

    public static void info(String message, Object... arguments) {
        EchoesOfTheVoid.LOGGER.info("[Echoes] " + message, arguments);
    }

    public static void debug(String message, Object... arguments) {
        if (enabled) {
            EchoesOfTheVoid.LOGGER.info("[Echoes DEBUG] " + message, arguments);
        }
    }
}