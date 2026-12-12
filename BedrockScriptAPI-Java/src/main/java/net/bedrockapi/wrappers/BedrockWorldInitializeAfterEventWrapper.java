package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockWorldInitializeAfterEventWrapper {

    public BedrockWorldInitializeAfterEventWrapper() {}

    @HostAccess.Export
    public Object itemComponentRegistry() {
        return null;
    }

    @HostAccess.Export
    public Object blockComponentRegistry() {
        return null;
    }
}
