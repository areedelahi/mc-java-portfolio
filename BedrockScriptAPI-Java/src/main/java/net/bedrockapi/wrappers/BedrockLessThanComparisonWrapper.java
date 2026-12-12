package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLessThanComparisonWrapper {

    public BedrockLessThanComparisonWrapper() {}

    @HostAccess.Export
    public double lessThan() {
        throw new UnsupportedOperationException("LessThanComparison.lessThan not implemented");
    }
}
