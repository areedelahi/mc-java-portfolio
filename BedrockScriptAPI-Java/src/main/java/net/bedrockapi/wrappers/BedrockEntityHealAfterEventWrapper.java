package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHealAfterEventWrapper {

    public BedrockEntityHealAfterEventWrapper() {}

    @HostAccess.Export
    public Object healedEntity() {
        throw new UnsupportedOperationException("EntityHealAfterEvent.healedEntity not implemented");
    }

    @HostAccess.Export
    public double healing() {
        throw new UnsupportedOperationException("EntityHealAfterEvent.healing not implemented");
    }

    @HostAccess.Export
    public Object healSource() {
        throw new UnsupportedOperationException("EntityHealAfterEvent.healSource not implemented");
    }
}
