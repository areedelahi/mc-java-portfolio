package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockGreaterThanComparisonWrapper {

    public BedrockGreaterThanComparisonWrapper() {}

    @HostAccess.Export
    public double greaterThan() {
        throw new UnsupportedOperationException("GreaterThanComparison.greaterThan not implemented");
    }
}
