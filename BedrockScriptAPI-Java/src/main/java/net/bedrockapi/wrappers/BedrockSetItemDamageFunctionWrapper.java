package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSetItemDamageFunctionWrapper {

    public BedrockSetItemDamageFunctionWrapper() {}

    @HostAccess.Export
    public Object damage() {
        throw new UnsupportedOperationException("SetItemDamageFunction.damage not implemented");
    }
}
