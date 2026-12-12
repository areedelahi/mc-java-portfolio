package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityDamageSourceWrapper {

    private final net.minecraft.world.damagesource.DamageSource source;

    public BedrockEntityDamageSourceWrapper(net.minecraft.world.damagesource.DamageSource source) {
        this.source = source;
    }

    @HostAccess.Export
    public Object cause() {
        return this.source.getMsgId();
    }
    
    @HostAccess.Export
    public Object damagingEntity() {
        if (this.source.getEntity() != null) {
            return new BedrockEntityWrapper(this.source.getEntity());
        }
        return null;
    }
}
