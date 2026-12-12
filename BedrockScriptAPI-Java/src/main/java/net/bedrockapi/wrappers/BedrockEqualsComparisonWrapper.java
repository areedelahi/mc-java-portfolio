package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEqualsComparisonWrapper {

    public BedrockEqualsComparisonWrapper() {}

    @HostAccess.Export
    public String equals() {
        throw new UnsupportedOperationException("EqualsComparison.equals not implemented");
    }
}
