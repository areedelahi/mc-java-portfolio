package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityItemComponentWrapper {

    public BedrockEntityItemComponentWrapper() {}

    @HostAccess.Export
    public Object itemStack() {
        throw new UnsupportedOperationException("EntityItemComponent.itemStack not implemented");
    }
}
