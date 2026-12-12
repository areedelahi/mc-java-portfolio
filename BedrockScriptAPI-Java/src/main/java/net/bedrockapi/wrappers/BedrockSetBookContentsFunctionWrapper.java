package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSetBookContentsFunctionWrapper {

    public BedrockSetBookContentsFunctionWrapper() {}

    @HostAccess.Export
    public String author() {
        throw new UnsupportedOperationException("SetBookContentsFunction.author not implemented");
    }

    @HostAccess.Export
    public Object pages() {
        throw new UnsupportedOperationException("SetBookContentsFunction.pages not implemented");
    }

    @HostAccess.Export
    public String title() {
        throw new UnsupportedOperationException("SetBookContentsFunction.title not implemented");
    }
}
