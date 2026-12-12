package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHealSourceWrapper {

    public BedrockEntityHealSourceWrapper() {}

    @HostAccess.Export
    public Object cause() {
        throw new UnsupportedOperationException("EntityHealSource.cause not implemented");
    }
}
