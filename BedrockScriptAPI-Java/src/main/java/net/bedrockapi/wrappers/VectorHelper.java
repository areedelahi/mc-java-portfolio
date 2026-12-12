package net.bedrockapi.wrappers;

import org.graalvm.polyglot.Value;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class VectorHelper {

    public static BlockPos toBlockPos(Object location) {
        if (location instanceof BedrockVector3Wrapper v) {
            return new BlockPos((int) v.x, (int) v.y, (int) v.z);
        }
        if (location instanceof Value val && val.hasMembers()) {
            double x = val.hasMember("x") ? val.getMember("x").asDouble() : 0;
            double y = val.hasMember("y") ? val.getMember("y").asDouble() : 0;
            double z = val.hasMember("z") ? val.getMember("z").asDouble() : 0;
            return new BlockPos((int) x, (int) y, (int) z);
        }
        return new BlockPos(0, 0, 0);
    }

    public static Vec3 toVec3(Object location) {
        if (location instanceof BedrockVector3Wrapper v) {
            return new Vec3(v.x, v.y, v.z);
        }
        if (location instanceof Value val && val.hasMembers()) {
            double x = val.hasMember("x") ? val.getMember("x").asDouble() : 0;
            double y = val.hasMember("y") ? val.getMember("y").asDouble() : 0;
            double z = val.hasMember("z") ? val.getMember("z").asDouble() : 0;
            return new Vec3(x, y, z);
        }
        return new Vec3(0, 0, 0);
    }
}
