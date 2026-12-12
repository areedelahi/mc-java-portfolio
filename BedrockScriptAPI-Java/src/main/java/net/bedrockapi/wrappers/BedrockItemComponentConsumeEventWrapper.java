package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemComponentConsumeEventWrapper {

    public BedrockItemComponentConsumeEventWrapper() {}

    @HostAccess.Export
    public Object itemStack() {
        throw new UnsupportedOperationException("ItemComponentConsumeEvent.itemStack not implemented");
    }

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemComponentConsumeEvent.source not implemented");
    }
}
