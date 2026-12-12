package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockCustomComponentInstanceWrapper {

    public BedrockBlockCustomComponentInstanceWrapper() {}

    @HostAccess.Export
    public Object customComponentParameters() {
        throw new UnsupportedOperationException("BlockCustomComponentInstance.customComponentParameters not implemented");
    }
}
