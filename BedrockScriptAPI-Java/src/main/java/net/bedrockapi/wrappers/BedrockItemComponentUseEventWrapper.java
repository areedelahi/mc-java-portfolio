package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemComponentUseEventWrapper {

    public BedrockItemComponentUseEventWrapper() {}

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemComponentUseEvent.source not implemented");
    }
}
