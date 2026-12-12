package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLootTableReferenceWrapper {

    public BedrockLootTableReferenceWrapper() {}

    @HostAccess.Export
    public String path() {
        throw new UnsupportedOperationException("LootTableReference.path not implemented");
    }
}
