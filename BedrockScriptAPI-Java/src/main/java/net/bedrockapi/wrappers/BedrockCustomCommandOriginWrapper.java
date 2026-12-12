package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCustomCommandOriginWrapper {

    public BedrockCustomCommandOriginWrapper() {}

    @HostAccess.Export
    public Object sourceType() {
        throw new UnsupportedOperationException("CustomCommandOrigin.sourceType not implemented");
    }
}
