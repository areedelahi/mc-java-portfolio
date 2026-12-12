package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemUseBeforeEventWrapper {

    public BedrockItemUseBeforeEventWrapper() {}

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("ItemUseBeforeEvent.cancel not implemented");
    }
}
