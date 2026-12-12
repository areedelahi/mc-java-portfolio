package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPistonActivateAfterEventWrapper {

    public BedrockPistonActivateAfterEventWrapper() {}

    @HostAccess.Export
    public boolean isExpanding() {
        throw new UnsupportedOperationException("PistonActivateAfterEvent.isExpanding not implemented");
    }

    @HostAccess.Export
    public Object piston() {
        throw new UnsupportedOperationException("PistonActivateAfterEvent.piston not implemented");
    }
}
