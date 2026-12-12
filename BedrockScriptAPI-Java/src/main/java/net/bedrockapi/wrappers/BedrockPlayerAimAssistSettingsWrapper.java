package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerAimAssistSettingsWrapper {

    public BedrockPlayerAimAssistSettingsWrapper() {}

    @HostAccess.Export
    public String presetId() {
        throw new UnsupportedOperationException("PlayerAimAssistSettings.presetId not implemented");
    }
}
