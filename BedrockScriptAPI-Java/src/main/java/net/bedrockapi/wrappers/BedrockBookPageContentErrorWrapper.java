package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBookPageContentErrorWrapper {

    public BedrockBookPageContentErrorWrapper() {}

    @HostAccess.Export
    public double pageIndex() {
        throw new UnsupportedOperationException("BookPageContentError.pageIndex not implemented");
    }

    @HostAccess.Export
    public Object reason() {
        throw new UnsupportedOperationException("BookPageContentError.reason not implemented");
    }
}
