package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockComponentPlayerPlaceBeforeEventWrapper {

    public BedrockBlockComponentPlayerPlaceBeforeEventWrapper() {}

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("BlockComponentPlayerPlaceBeforeEvent.cancel not implemented");
    }

    @HostAccess.Export
    public Object face() {
        throw new UnsupportedOperationException("BlockComponentPlayerPlaceBeforeEvent.face not implemented");
    }

    @HostAccess.Export
    public Object permutationToPlace() {
        throw new UnsupportedOperationException("BlockComponentPlayerPlaceBeforeEvent.permutationToPlace not implemented");
    }
}
