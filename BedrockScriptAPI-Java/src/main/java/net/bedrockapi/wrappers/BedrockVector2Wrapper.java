package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockVector2Wrapper {

    public final net.minecraft.world.phys.Vec3 vec;
    public final double x;
    public final double y;
    public final double z;

    public BedrockVector2Wrapper(net.minecraft.world.phys.Vec3 vec, double x, double y, double z) {
        this.vec = vec;
        
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @HostAccess.Export
    public double x() {
        throw new UnsupportedOperationException("Vector2.x not implemented");
    }

    @HostAccess.Export
    public double y() {
        throw new UnsupportedOperationException("Vector2.y not implemented");
    }
}
