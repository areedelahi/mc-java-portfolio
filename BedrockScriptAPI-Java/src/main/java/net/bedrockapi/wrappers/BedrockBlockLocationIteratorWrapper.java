package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockLocationIteratorWrapper {

    public BedrockBlockLocationIteratorWrapper() {}

    @HostAccess.Export
    public Object next() {
        throw new UnsupportedOperationException("BlockLocationIterator.next not implemented");
    }
}
