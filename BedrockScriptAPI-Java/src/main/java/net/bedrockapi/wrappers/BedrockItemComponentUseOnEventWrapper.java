package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemComponentUseOnEventWrapper {

    public BedrockItemComponentUseOnEventWrapper() {}

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemComponentUseOnEvent.source not implemented");
    }

    @HostAccess.Export
    public Object usedOnBlockPermutation() {
        throw new UnsupportedOperationException("ItemComponentUseOnEvent.usedOnBlockPermutation not implemented");
    }
}
