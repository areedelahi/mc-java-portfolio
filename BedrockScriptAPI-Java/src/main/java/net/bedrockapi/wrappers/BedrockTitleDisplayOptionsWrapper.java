package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockTitleDisplayOptionsWrapper {

    public BedrockTitleDisplayOptionsWrapper() {}

    @HostAccess.Export
    public double fadeInDuration() {
        throw new UnsupportedOperationException("TitleDisplayOptions.fadeInDuration not implemented");
    }

    @HostAccess.Export
    public double fadeOutDuration() {
        throw new UnsupportedOperationException("TitleDisplayOptions.fadeOutDuration not implemented");
    }

    @HostAccess.Export
    public double stayDuration() {
        throw new UnsupportedOperationException("TitleDisplayOptions.stayDuration not implemented");
    }
}
