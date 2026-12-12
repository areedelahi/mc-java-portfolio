package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityEnderInventoryComponentWrapper {

    public BedrockEntityEnderInventoryComponentWrapper() {}

    @HostAccess.Export
    public Object container() {
        throw new UnsupportedOperationException("Component property not implemented");
    }
}
