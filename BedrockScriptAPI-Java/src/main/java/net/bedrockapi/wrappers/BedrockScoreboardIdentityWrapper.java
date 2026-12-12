package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockScoreboardIdentityWrapper {

    public BedrockScoreboardIdentityWrapper() {}

    @HostAccess.Export
    public String displayName() {
        throw new UnsupportedOperationException("ScoreboardIdentity.displayName not implemented");
    }

    @HostAccess.Export
    public double id() {
        throw new UnsupportedOperationException("ScoreboardIdentity.id not implemented");
    }

    @HostAccess.Export
    public boolean isValid() {
        throw new UnsupportedOperationException("ScoreboardIdentity.isValid not implemented");
    }

    @HostAccess.Export
    public Object getEntity() {
        throw new UnsupportedOperationException("ScoreboardIdentity.getEntity not implemented");
    }
}
