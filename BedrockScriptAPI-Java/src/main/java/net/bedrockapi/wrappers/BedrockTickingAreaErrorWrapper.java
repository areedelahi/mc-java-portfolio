package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockTickingAreaErrorWrapper {

    public BedrockTickingAreaErrorWrapper() {}

    @HostAccess.Export
    public Object reason() {
        throw new UnsupportedOperationException("TickingAreaError.reason not implemented");
    }
}
