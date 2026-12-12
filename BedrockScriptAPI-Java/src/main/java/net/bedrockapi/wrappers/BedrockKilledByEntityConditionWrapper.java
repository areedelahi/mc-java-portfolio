package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockKilledByEntityConditionWrapper {

    public BedrockKilledByEntityConditionWrapper() {}

    @HostAccess.Export
    public String entityType() {
        throw new UnsupportedOperationException("KilledByEntityCondition.entityType not implemented");
    }
}
