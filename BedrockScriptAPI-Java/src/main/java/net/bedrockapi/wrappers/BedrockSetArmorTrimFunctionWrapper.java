package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSetArmorTrimFunctionWrapper {

    public BedrockSetArmorTrimFunctionWrapper() {}

    @HostAccess.Export
    public String material() {
        throw new UnsupportedOperationException("SetArmorTrimFunction.material not implemented");
    }

    @HostAccess.Export
    public String pattern() {
        throw new UnsupportedOperationException("SetArmorTrimFunction.pattern not implemented");
    }
}
