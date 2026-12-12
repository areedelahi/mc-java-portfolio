package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemCustomComponentInstanceWrapper {

    public BedrockItemCustomComponentInstanceWrapper() {}

    @HostAccess.Export
    public Object customComponentParameters() {
        throw new UnsupportedOperationException("ItemCustomComponentInstance.customComponentParameters not implemented");
    }
}
