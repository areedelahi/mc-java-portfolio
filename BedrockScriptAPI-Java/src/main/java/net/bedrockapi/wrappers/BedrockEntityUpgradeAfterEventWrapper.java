package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityUpgradeAfterEventWrapper {

    public BedrockEntityUpgradeAfterEventWrapper() {}

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntityUpgradeAfterEvent.entity not implemented");
    }

    @HostAccess.Export
    public String upgradeId() {
        throw new UnsupportedOperationException("EntityUpgradeAfterEvent.upgradeId not implemented");
    }

    @HostAccess.Export
    public Object getModifiers() {
        throw new UnsupportedOperationException("EntityUpgradeAfterEvent.getModifiers not implemented");
    }
}
