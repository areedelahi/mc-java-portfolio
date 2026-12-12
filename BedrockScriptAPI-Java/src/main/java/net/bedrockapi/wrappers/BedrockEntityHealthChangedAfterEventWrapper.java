package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHealthChangedAfterEventWrapper {

    public BedrockEntityHealthChangedAfterEventWrapper() {}

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntityHealthChangedAfterEvent.entity not implemented");
    }

    @HostAccess.Export
    public double newValue() {
        throw new UnsupportedOperationException("EntityHealthChangedAfterEvent.newValue not implemented");
    }

    @HostAccess.Export
    public double oldValue() {
        throw new UnsupportedOperationException("EntityHealthChangedAfterEvent.oldValue not implemented");
    }
}
