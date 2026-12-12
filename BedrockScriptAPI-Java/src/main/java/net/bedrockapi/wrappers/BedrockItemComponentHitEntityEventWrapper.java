package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemComponentHitEntityEventWrapper {

    public BedrockItemComponentHitEntityEventWrapper() {}

    @HostAccess.Export
    public Object attackingEntity() {
        throw new UnsupportedOperationException("ItemComponentHitEntityEvent.attackingEntity not implemented");
    }

    @HostAccess.Export
    public boolean hadEffect() {
        throw new UnsupportedOperationException("ItemComponentHitEntityEvent.hadEffect not implemented");
    }

    @HostAccess.Export
    public Object hitEntity() {
        throw new UnsupportedOperationException("ItemComponentHitEntityEvent.hitEntity not implemented");
    }
}
