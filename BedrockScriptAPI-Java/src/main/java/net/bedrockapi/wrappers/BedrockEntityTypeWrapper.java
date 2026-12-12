package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityTypeWrapper {

    public final net.minecraft.world.entity.EntityType entityType;

    public BedrockEntityTypeWrapper(net.minecraft.world.entity.EntityType entityType) {
        this.entityType = entityType;
    }

    @HostAccess.Export
    public String id() {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.entityType).toString();
    }

    @HostAccess.Export
    public String localizationKey() {
        throw new UnsupportedOperationException("EntityType.localizationKey not implemented");
    }
}
