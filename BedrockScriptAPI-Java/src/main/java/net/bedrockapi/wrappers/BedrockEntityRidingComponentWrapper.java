package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityRidingComponentWrapper {

    public BedrockEntityRidingComponentWrapper() {}

    @HostAccess.Export
    public Object entityRidingOn() {
        throw new UnsupportedOperationException("EntityRidingComponent.entityRidingOn not implemented");
    }
}
