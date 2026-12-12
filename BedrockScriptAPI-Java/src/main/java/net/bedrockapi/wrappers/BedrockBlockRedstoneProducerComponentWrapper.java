package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockRedstoneProducerComponentWrapper {

    public BedrockBlockRedstoneProducerComponentWrapper() {}

    @HostAccess.Export
    public double power() {
        throw new UnsupportedOperationException("BlockRedstoneProducerComponent.power not implemented");
    }

    @HostAccess.Export
    public Object getConnectedFaces() {
        throw new UnsupportedOperationException("BlockRedstoneProducerComponent.getConnectedFaces not implemented");
    }

    @HostAccess.Export
    public Object getStronglyPoweredFace() {
        throw new UnsupportedOperationException("BlockRedstoneProducerComponent.getStronglyPoweredFace not implemented");
    }
}
