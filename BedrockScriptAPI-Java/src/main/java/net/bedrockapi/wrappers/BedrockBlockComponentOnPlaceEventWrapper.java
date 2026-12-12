package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockComponentOnPlaceEventWrapper {

    public BedrockBlockComponentOnPlaceEventWrapper() {}

    @HostAccess.Export
    public Object previousBlock() {
        throw new UnsupportedOperationException("BlockComponentOnPlaceEvent.previousBlock not implemented");
    }
}
