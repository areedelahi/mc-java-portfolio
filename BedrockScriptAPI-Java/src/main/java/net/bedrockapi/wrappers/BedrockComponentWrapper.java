package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockComponentWrapper {

    public BedrockComponentWrapper() {}

    @HostAccess.Export
    public boolean isValid() {
        throw new UnsupportedOperationException("Component.isValid not implemented");
    }

    @HostAccess.Export
    public String typeId() {
        return "Component";
    }
}
