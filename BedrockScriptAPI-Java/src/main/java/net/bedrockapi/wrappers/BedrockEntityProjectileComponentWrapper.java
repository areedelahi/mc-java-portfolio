package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityProjectileComponentWrapper {

    public BedrockEntityProjectileComponentWrapper() {}

    @HostAccess.Export
    public double airInertia() {
        throw new UnsupportedOperationException("EntityProjectileComponent.airInertia not implemented");
    }

    @HostAccess.Export
    public boolean catchFireOnHurt() {
        throw new UnsupportedOperationException("EntityProjectileComponent.catchFireOnHurt not implemented");
    }

    @HostAccess.Export
    public boolean critParticlesOnProjectileHurt() {
        throw new UnsupportedOperationException("EntityProjectileComponent.critParticlesOnProjectileHurt not implemented");
    }

    @HostAccess.Export
    public boolean destroyOnProjectileHurt() {
        throw new UnsupportedOperationException("EntityProjectileComponent.destroyOnProjectileHurt not implemented");
    }

    @HostAccess.Export
    public double gravity() {
        throw new UnsupportedOperationException("EntityProjectileComponent.gravity not implemented");
    }

    @HostAccess.Export
    public boolean lightningStrikeOnHit() {
        throw new UnsupportedOperationException("EntityProjectileComponent.lightningStrikeOnHit not implemented");
    }

    @HostAccess.Export
    public double liquidInertia() {
        throw new UnsupportedOperationException("EntityProjectileComponent.liquidInertia not implemented");
    }

    @HostAccess.Export
    public double onFireTime() {
        throw new UnsupportedOperationException("EntityProjectileComponent.onFireTime not implemented");
    }

    @HostAccess.Export
    public boolean shouldBounceOnHit() {
        throw new UnsupportedOperationException("EntityProjectileComponent.shouldBounceOnHit not implemented");
    }

    @HostAccess.Export
    public boolean stopOnHit() {
        throw new UnsupportedOperationException("EntityProjectileComponent.stopOnHit not implemented");
    }

    @HostAccess.Export
    public void shoot(Object velocity, Object options) {
        throw new UnsupportedOperationException("EntityProjectileComponent.shoot not implemented");
    }
}
