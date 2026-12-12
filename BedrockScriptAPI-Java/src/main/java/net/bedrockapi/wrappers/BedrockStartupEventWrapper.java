package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockStartupEventWrapper {

    public BedrockStartupEventWrapper() {}

    @HostAccess.Export
    public Object blockComponentRegistry() {
        throw new UnsupportedOperationException("StartupEvent.blockComponentRegistry not implemented");
    }

    @HostAccess.Export
    public Object customCommandRegistry() {
        throw new UnsupportedOperationException("StartupEvent.customCommandRegistry not implemented");
    }

    @HostAccess.Export
    public Object dimensionRegistry() {
        throw new UnsupportedOperationException("StartupEvent.dimensionRegistry not implemented");
    }

    @HostAccess.Export
    public Object itemComponentRegistry() {
        throw new UnsupportedOperationException("StartupEvent.itemComponentRegistry not implemented");
    }
}
