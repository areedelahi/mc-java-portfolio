package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockTextPrimitiveWrapper {

    public BedrockTextPrimitiveWrapper() {}

    @HostAccess.Export
    public boolean backfaceVisible() {
        throw new UnsupportedOperationException("TextPrimitive.backfaceVisible not implemented");
    }

    @HostAccess.Export
    public boolean depthTest() {
        throw new UnsupportedOperationException("TextPrimitive.depthTest not implemented");
    }

    @HostAccess.Export
    public String text() {
        throw new UnsupportedOperationException("TextPrimitive.text not implemented");
    }

    @HostAccess.Export
    public boolean textBackfaceVisible() {
        throw new UnsupportedOperationException("TextPrimitive.textBackfaceVisible not implemented");
    }

    @HostAccess.Export
    public boolean useRotation() {
        throw new UnsupportedOperationException("TextPrimitive.useRotation not implemented");
    }

    @HostAccess.Export
    public void setText(String text) {
        throw new UnsupportedOperationException("TextPrimitive.setText not implemented");
    }
}
