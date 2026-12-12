package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHurtAfterEventWrapper {

    @HostAccess.Export
    public final double damage;

    @HostAccess.Export
    public final Object damageSource;

    @HostAccess.Export
    public final Object hurtEntity;

    public BedrockEntityHurtAfterEventWrapper(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.damagesource.DamageSource source, float damageAmount) {
        this.damage = damageAmount;
        this.damageSource = new BedrockEntityDamageSourceWrapper(source);
        this.hurtEntity = new BedrockEntityWrapper(entity);
    }
}
