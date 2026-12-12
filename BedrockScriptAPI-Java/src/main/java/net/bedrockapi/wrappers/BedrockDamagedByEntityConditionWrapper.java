package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockDamagedByEntityConditionWrapper {

    public BedrockDamagedByEntityConditionWrapper() {}

    @HostAccess.Export
    public String entityType() {
        throw new UnsupportedOperationException("DamagedByEntityCondition.entityType not implemented");
    }
}
