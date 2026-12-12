package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCustomComponentNameErrorWrapper {

    public BedrockCustomComponentNameErrorWrapper() {}

    @HostAccess.Export
    public Object reason() {
        throw new UnsupportedOperationException("CustomComponentNameError.reason not implemented");
    }
}
