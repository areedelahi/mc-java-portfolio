package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityDieAfterEventWrapper {

    @HostAccess.Export
    public final Object deadEntity;
    
    @HostAccess.Export
    public final Object damageSource;

    public BedrockEntityDieAfterEventWrapper(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.damagesource.DamageSource source) {
        this.deadEntity = new BedrockEntityWrapper(entity);
        this.damageSource = new BedrockEntityDamageSourceWrapper(source);
    }
}
