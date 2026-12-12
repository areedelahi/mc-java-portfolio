package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockNamespaceNameErrorWrapper {

    public BedrockNamespaceNameErrorWrapper() {}

    @HostAccess.Export
    public Object reason() {
        throw new UnsupportedOperationException("NamespaceNameError.reason not implemented");
    }
}
