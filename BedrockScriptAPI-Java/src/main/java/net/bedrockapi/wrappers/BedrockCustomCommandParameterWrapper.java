package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCustomCommandParameterWrapper {

    public BedrockCustomCommandParameterWrapper() {}

    @HostAccess.Export
    public String name() {
        throw new UnsupportedOperationException("CustomCommandParameter.name not implemented");
    }

    @HostAccess.Export
    public Object type() {
        throw new UnsupportedOperationException("CustomCommandParameter.type not implemented");
    }
}
