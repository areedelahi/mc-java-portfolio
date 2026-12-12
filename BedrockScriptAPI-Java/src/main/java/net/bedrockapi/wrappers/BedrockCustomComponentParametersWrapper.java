package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCustomComponentParametersWrapper {

    public BedrockCustomComponentParametersWrapper() {}

    @HostAccess.Export
    public Object params() {
        throw new UnsupportedOperationException("CustomComponentParameters.params not implemented");
    }
}
