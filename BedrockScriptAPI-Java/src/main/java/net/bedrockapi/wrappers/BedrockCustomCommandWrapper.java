package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCustomCommandWrapper {

    public BedrockCustomCommandWrapper() {}

    @HostAccess.Export
    public String description() {
        throw new UnsupportedOperationException("CustomCommand.description not implemented");
    }

    @HostAccess.Export
    public String name() {
        throw new UnsupportedOperationException("CustomCommand.name not implemented");
    }

    @HostAccess.Export
    public Object permissionLevel() {
        throw new UnsupportedOperationException("CustomCommand.permissionLevel not implemented");
    }
}
