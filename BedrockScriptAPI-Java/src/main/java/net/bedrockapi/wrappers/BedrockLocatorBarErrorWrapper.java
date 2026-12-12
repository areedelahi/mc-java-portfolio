package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLocatorBarErrorWrapper {

    public BedrockLocatorBarErrorWrapper() {}

    @HostAccess.Export
    public Object reason() {
        throw new UnsupportedOperationException("LocatorBarError.reason not implemented");
    }
}
