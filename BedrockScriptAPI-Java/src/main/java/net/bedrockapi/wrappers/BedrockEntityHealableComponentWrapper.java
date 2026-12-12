package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHealableComponentWrapper {

    public BedrockEntityHealableComponentWrapper() {}

    @HostAccess.Export
    public boolean forceUse() {
        throw new UnsupportedOperationException("EntityHealableComponent.forceUse not implemented");
    }

    @HostAccess.Export
    public Object getFeedItems() {
        throw new UnsupportedOperationException("EntityHealableComponent.getFeedItems not implemented");
    }
}
