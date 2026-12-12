package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockDataDrivenEntityTriggerAfterEventWrapper {

    public BedrockDataDrivenEntityTriggerAfterEventWrapper() {}

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("DataDrivenEntityTriggerAfterEvent.entity not implemented");
    }

    @HostAccess.Export
    public String eventId() {
        throw new UnsupportedOperationException("DataDrivenEntityTriggerAfterEvent.eventId not implemented");
    }

    @HostAccess.Export
    public Object getModifiers() {
        throw new UnsupportedOperationException("DataDrivenEntityTriggerAfterEvent.getModifiers not implemented");
    }
}
