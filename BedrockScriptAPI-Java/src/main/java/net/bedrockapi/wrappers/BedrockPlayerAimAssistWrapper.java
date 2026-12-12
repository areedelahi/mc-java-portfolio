package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerAimAssistWrapper {

    public BedrockPlayerAimAssistWrapper() {}

    @HostAccess.Export
    public void set(Object settings) {
        throw new UnsupportedOperationException("PlayerAimAssist.set not implemented");
    }
}
