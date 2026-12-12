package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHurtBeforeEventWrapper {

    public BedrockEntityHurtBeforeEventWrapper() {}

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("EntityHurtBeforeEvent.cancel not implemented");
    }

    @HostAccess.Export
    public double damage() {
        throw new UnsupportedOperationException("EntityHurtBeforeEvent.damage not implemented");
    }

    @HostAccess.Export
    public Object damageSource() {
        throw new UnsupportedOperationException("EntityHurtBeforeEvent.damageSource not implemented");
    }

    @HostAccess.Export
    public Object hurtEntity() {
        throw new UnsupportedOperationException("EntityHurtBeforeEvent.hurtEntity not implemented");
    }
}
