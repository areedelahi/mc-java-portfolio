package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockScoreboardScoreInfoWrapper {

    public BedrockScoreboardScoreInfoWrapper() {}

    @HostAccess.Export
    public Object participant() {
        throw new UnsupportedOperationException("ScoreboardScoreInfo.participant not implemented");
    }

    @HostAccess.Export
    public double score() {
        throw new UnsupportedOperationException("ScoreboardScoreInfo.score not implemented");
    }
}
