package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockInvalidItemStackErrorWrapper {

    public BedrockInvalidItemStackErrorWrapper() {}

    @HostAccess.Export
    public Object itemType() {
        throw new UnsupportedOperationException("InvalidItemStackError.itemType not implemented");
    }
}
