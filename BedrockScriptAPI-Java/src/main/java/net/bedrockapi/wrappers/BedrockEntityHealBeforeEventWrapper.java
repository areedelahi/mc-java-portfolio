package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHealBeforeEventWrapper {

    public BedrockEntityHealBeforeEventWrapper() {}

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("EntityHealBeforeEvent.cancel not implemented");
    }

    @HostAccess.Export
    public Object healedEntity() {
        throw new UnsupportedOperationException("EntityHealBeforeEvent.healedEntity not implemented");
    }

    @HostAccess.Export
    public double healing() {
        throw new UnsupportedOperationException("EntityHealBeforeEvent.healing not implemented");
    }

    @HostAccess.Export
    public Object healSource() {
        throw new UnsupportedOperationException("EntityHealBeforeEvent.healSource not implemented");
    }
}
