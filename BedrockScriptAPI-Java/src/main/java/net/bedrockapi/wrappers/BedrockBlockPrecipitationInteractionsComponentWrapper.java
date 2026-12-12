package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockPrecipitationInteractionsComponentWrapper {

    public BedrockBlockPrecipitationInteractionsComponentWrapper() {}

    @HostAccess.Export
    public boolean accumulatesSnow() {
        throw new UnsupportedOperationException("BlockPrecipitationInteractionsComponent.accumulatesSnow not implemented");
    }

    @HostAccess.Export
    public boolean isSnowLoggable() {
        throw new UnsupportedOperationException("BlockPrecipitationInteractionsComponent.isSnowLoggable not implemented");
    }

    @HostAccess.Export
    public boolean obstructsRain() {
        throw new UnsupportedOperationException("BlockPrecipitationInteractionsComponent.obstructsRain not implemented");
    }
}
