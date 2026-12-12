package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCustomCommandErrorWrapper {

    public BedrockCustomCommandErrorWrapper() {}

    @HostAccess.Export
    public Object reason() {
        throw new UnsupportedOperationException("CustomCommandError.reason not implemented");
    }
}
