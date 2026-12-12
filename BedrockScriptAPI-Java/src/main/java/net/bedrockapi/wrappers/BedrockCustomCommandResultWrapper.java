package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCustomCommandResultWrapper {

    public BedrockCustomCommandResultWrapper() {}

    @HostAccess.Export
    public Object status() {
        throw new UnsupportedOperationException("CustomCommandResult.status not implemented");
    }
}
