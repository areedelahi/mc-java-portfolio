package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemComponentMineBlockEventWrapper {

    public BedrockItemComponentMineBlockEventWrapper() {}

    @HostAccess.Export
    public Object block() {
        throw new UnsupportedOperationException("ItemComponentMineBlockEvent.block not implemented");
    }

    @HostAccess.Export
    public Object minedBlockPermutation() {
        throw new UnsupportedOperationException("ItemComponentMineBlockEvent.minedBlockPermutation not implemented");
    }

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemComponentMineBlockEvent.source not implemented");
    }
}
