package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHealthComponentWrapper {

    public final net.minecraft.world.entity.LivingEntity minecraftEntity;

    public BedrockEntityHealthComponentWrapper(net.minecraft.world.entity.LivingEntity minecraftEntity) {
        this.minecraftEntity = minecraftEntity;
    }
}
