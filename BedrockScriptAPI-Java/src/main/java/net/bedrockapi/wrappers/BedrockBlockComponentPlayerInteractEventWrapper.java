package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockComponentPlayerInteractEventWrapper {

    public BedrockBlockComponentPlayerInteractEventWrapper() {}

    @HostAccess.Export
    public Object face() {
        throw new UnsupportedOperationException("BlockComponentPlayerInteractEvent.face not implemented");
    }
}
