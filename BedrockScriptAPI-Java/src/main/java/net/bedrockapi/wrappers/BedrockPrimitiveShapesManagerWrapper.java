package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPrimitiveShapesManagerWrapper {

    public BedrockPrimitiveShapesManagerWrapper() {}

    @HostAccess.Export
    public double maxShapes() {
        throw new UnsupportedOperationException("PrimitiveShapesManager.maxShapes not implemented");
    }

    @HostAccess.Export
    public void addText(Object text, Object dimension) {
        throw new UnsupportedOperationException("PrimitiveShapesManager.addText not implemented");
    }

    @HostAccess.Export
    public void removeAll() {
        throw new UnsupportedOperationException("PrimitiveShapesManager.removeAll not implemented");
    }

    @HostAccess.Export
    public void removeText(Object text) {
        throw new UnsupportedOperationException("PrimitiveShapesManager.removeText not implemented");
    }
}
