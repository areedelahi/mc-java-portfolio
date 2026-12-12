package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockContainerRulesErrorWrapper {

    public BedrockContainerRulesErrorWrapper() {}

    @HostAccess.Export
    public Object reason() {
        throw new UnsupportedOperationException("ContainerRulesError.reason not implemented");
    }
}
