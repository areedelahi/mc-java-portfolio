package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockScriptEventMessageFilterOptionsWrapper {

    public BedrockScriptEventMessageFilterOptionsWrapper() {}

    @HostAccess.Export
    public Object namespaces() {
        throw new UnsupportedOperationException("ScriptEventMessageFilterOptions.namespaces not implemented");
    }
}
