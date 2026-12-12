package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockScriptEventCommandMessageAfterEventSignalWrapper {

    public BedrockScriptEventCommandMessageAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("ScriptEventCommandMessageAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("ScriptEventCommandMessageAfterEventSignal.unsubscribe not implemented");
    }
}
