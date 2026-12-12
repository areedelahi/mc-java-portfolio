package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBookErrorWrapper {

    public BedrockBookErrorWrapper() {}

    @HostAccess.Export
    public Object reason() {
        throw new UnsupportedOperationException("BookError.reason not implemented");
    }
}
