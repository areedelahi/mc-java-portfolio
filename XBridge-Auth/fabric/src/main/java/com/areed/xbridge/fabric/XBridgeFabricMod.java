package com.areed.xbridge.fabric;

import com.areed.xbridge.XBridgeConstants;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class XBridgeFabricMod implements ModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("XBridge");

    @Override
    public void onInitialize() {
        LOGGER.info("[XBridge] XBridge Fabric mod loaded (protocol v{})",
                XBridgeConstants.PROTOCOL_VERSION);
    }
}
