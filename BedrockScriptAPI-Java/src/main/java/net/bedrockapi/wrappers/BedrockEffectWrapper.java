package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEffectWrapper {

    public final net.minecraft.world.effect.MobEffectInstance minecraftEffect;

    public BedrockEffectWrapper(net.minecraft.world.effect.MobEffectInstance minecraftEffect) {
        this.minecraftEffect = minecraftEffect;
    }

    @HostAccess.Export
    public double amplifier() {
        return this.minecraftEffect.getAmplifier();
    }

    @HostAccess.Export
    public String displayName() {
        throw new UnsupportedOperationException("Effect.displayName not implemented");
    }

    @HostAccess.Export
    public double duration() {
        return this.minecraftEffect.getDuration();
    }

    @HostAccess.Export
    public boolean isValid() {
        throw new UnsupportedOperationException("Effect.isValid not implemented");
    }

    @HostAccess.Export
    public String typeId() {
        throw new UnsupportedOperationException("Effect.typeId not implemented");
    }
}
