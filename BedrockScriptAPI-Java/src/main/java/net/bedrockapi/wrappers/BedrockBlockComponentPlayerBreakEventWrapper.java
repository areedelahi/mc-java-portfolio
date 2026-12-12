package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockComponentPlayerBreakEventWrapper {

    public BedrockBlockComponentPlayerBreakEventWrapper() {}

    @HostAccess.Export
    public Object brokenBlockPermutation() {
        throw new UnsupportedOperationException("BlockComponentPlayerBreakEvent.brokenBlockPermutation not implemented");
    }
}
