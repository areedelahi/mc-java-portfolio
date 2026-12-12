package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSystemAfterEventsWrapper {

    public BedrockSystemAfterEventsWrapper() {}

    @HostAccess.Export
    public Object scriptEventReceive() {
        throw new UnsupportedOperationException("SystemAfterEvents.scriptEventReceive not implemented");
    }
}
