package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockInvalidEntityErrorWrapper {

    public BedrockInvalidEntityErrorWrapper() {}

    @HostAccess.Export
    public String id() {
        throw new UnsupportedOperationException("InvalidEntityError.id not implemented");
    }

    @HostAccess.Export
    public String type() {
        throw new UnsupportedOperationException("InvalidEntityError.type not implemented");
    }
}
