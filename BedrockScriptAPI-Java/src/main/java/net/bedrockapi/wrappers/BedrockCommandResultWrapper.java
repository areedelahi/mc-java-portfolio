package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCommandResultWrapper {

    public BedrockCommandResultWrapper() {}

    @HostAccess.Export
    public double successCount() {
        throw new UnsupportedOperationException("CommandResult.successCount not implemented");
    }
}
