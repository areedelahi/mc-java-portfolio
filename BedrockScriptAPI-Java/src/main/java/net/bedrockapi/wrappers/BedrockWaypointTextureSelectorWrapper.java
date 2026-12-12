package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockWaypointTextureSelectorWrapper {

    public BedrockWaypointTextureSelectorWrapper() {}

    @HostAccess.Export
    public Object textureBoundsList() {
        throw new UnsupportedOperationException("WaypointTextureSelector.textureBoundsList not implemented");
    }
}
