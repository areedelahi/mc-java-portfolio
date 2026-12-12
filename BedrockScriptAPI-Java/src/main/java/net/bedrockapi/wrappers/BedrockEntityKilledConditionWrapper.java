package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityKilledConditionWrapper {

    public BedrockEntityKilledConditionWrapper() {}

    @HostAccess.Export
    public String entityType() {
        throw new UnsupportedOperationException("EntityKilledCondition.entityType not implemented");
    }
}
