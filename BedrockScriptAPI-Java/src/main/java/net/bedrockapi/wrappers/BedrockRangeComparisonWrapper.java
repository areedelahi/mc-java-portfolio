package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockRangeComparisonWrapper {

    public BedrockRangeComparisonWrapper() {}

    @HostAccess.Export
    public double lowerBound() {
        throw new UnsupportedOperationException("RangeComparison.lowerBound not implemented");
    }

    @HostAccess.Export
    public double upperBound() {
        throw new UnsupportedOperationException("RangeComparison.upperBound not implemented");
    }
}
