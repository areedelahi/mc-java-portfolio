package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLootItemWrapper {

    public BedrockLootItemWrapper() {}

    @HostAccess.Export
    public Object functions() {
        throw new UnsupportedOperationException("LootItem.functions not implemented");
    }
}
