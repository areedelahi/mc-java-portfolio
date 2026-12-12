package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemReleaseUseAfterEventWrapper {

    public BedrockItemReleaseUseAfterEventWrapper() {}

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemReleaseUseAfterEvent.source not implemented");
    }

    @HostAccess.Export
    public double useDuration() {
        throw new UnsupportedOperationException("ItemReleaseUseAfterEvent.useDuration not implemented");
    }
}
