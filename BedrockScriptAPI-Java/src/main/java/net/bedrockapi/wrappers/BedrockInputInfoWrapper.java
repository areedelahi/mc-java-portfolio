package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockInputInfoWrapper {

    public BedrockInputInfoWrapper() {}

    @HostAccess.Export
    public Object lastInputModeUsed() {
        throw new UnsupportedOperationException("InputInfo.lastInputModeUsed not implemented");
    }

    @HostAccess.Export
    public boolean touchOnlyAffectsHotbar() {
        throw new UnsupportedOperationException("InputInfo.touchOnlyAffectsHotbar not implemented");
    }

    @HostAccess.Export
    public Object getButtonState(Object button) {
        throw new UnsupportedOperationException("InputInfo.getButtonState not implemented");
    }

    @HostAccess.Export
    public Object getMovementVector() {
        throw new UnsupportedOperationException("InputInfo.getMovementVector not implemented");
    }
}
