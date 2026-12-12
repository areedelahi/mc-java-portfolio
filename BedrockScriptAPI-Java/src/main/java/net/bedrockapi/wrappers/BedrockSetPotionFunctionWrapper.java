package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSetPotionFunctionWrapper {

    public BedrockSetPotionFunctionWrapper() {}

    @HostAccess.Export
    public String id() {
        throw new UnsupportedOperationException("SetPotionFunction.id not implemented");
    }
}
