package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockContainerRulesWrapper {

    public BedrockContainerRulesWrapper() {}

    @HostAccess.Export
    public Object allowedItems() {
        throw new UnsupportedOperationException("ContainerRules.allowedItems not implemented");
    }

    @HostAccess.Export
    public boolean allowNestedStorageItems() {
        throw new UnsupportedOperationException("ContainerRules.allowNestedStorageItems not implemented");
    }

    @HostAccess.Export
    public Object bannedItems() {
        throw new UnsupportedOperationException("ContainerRules.bannedItems not implemented");
    }
}
