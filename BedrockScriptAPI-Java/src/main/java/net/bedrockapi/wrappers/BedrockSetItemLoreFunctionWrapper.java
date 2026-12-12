package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSetItemLoreFunctionWrapper {

    public BedrockSetItemLoreFunctionWrapper() {}

    @HostAccess.Export
    public Object lore() {
        throw new UnsupportedOperationException("SetItemLoreFunction.lore not implemented");
    }
}
