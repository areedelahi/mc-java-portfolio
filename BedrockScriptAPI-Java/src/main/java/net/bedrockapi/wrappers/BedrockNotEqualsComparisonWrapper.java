package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockNotEqualsComparisonWrapper {

    public BedrockNotEqualsComparisonWrapper() {}

    @HostAccess.Export
    public String notEquals() {
        throw new UnsupportedOperationException("NotEqualsComparison.notEquals not implemented");
    }
}
