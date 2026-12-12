package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockVectorXZWrapper {

    public BedrockVectorXZWrapper() {}

    @HostAccess.Export
    public double x() {
        throw new UnsupportedOperationException("VectorXZ.x not implemented");
    }

    @HostAccess.Export
    public double z() {
        throw new UnsupportedOperationException("VectorXZ.z not implemented");
    }
}
