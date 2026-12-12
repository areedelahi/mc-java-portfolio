package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockListBlockVolumeWrapper {

    public BedrockListBlockVolumeWrapper() {}

    @HostAccess.Export
    public void add(Object locations) {
        throw new UnsupportedOperationException("ListBlockVolume.add not implemented");
    }

    @HostAccess.Export
    public void remove(Object locations) {
        throw new UnsupportedOperationException("ListBlockVolume.remove not implemented");
    }
}
