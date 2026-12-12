package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockVector3Wrapper extends BedrockProxyObject {

    @HostAccess.Export
    public final double x;
    @HostAccess.Export
    public final double y;
    @HostAccess.Export
    public final double z;

    public BedrockVector3Wrapper(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
}
