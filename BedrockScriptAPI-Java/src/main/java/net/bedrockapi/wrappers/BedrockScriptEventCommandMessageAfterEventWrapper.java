package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockScriptEventCommandMessageAfterEventWrapper {

    public BedrockScriptEventCommandMessageAfterEventWrapper() {}

    @HostAccess.Export
    public String id() {
        throw new UnsupportedOperationException("ScriptEventCommandMessageAfterEvent.id not implemented");
    }

    @HostAccess.Export
    public String message() {
        throw new UnsupportedOperationException("ScriptEventCommandMessageAfterEvent.message not implemented");
    }

    @HostAccess.Export
    public Object sourceType() {
        throw new UnsupportedOperationException("ScriptEventCommandMessageAfterEvent.sourceType not implemented");
    }
}
