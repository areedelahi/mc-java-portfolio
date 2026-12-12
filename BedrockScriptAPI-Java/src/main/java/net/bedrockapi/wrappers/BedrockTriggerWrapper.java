package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockTriggerWrapper {

    public BedrockTriggerWrapper() {}

    @HostAccess.Export
    public String eventName() {
        throw new UnsupportedOperationException("Trigger.eventName not implemented");
    }
}
