package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSystemInfoWrapper {

    public BedrockSystemInfoWrapper() {}

    @HostAccess.Export
    public Object memoryTier() {
        throw new UnsupportedOperationException("SystemInfo.memoryTier not implemented");
    }
}
