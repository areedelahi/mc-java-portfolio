package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockSignComponentWrapper {

    public BedrockBlockSignComponentWrapper() {}

    @HostAccess.Export
    public boolean isWaxed() {
        throw new UnsupportedOperationException("BlockSignComponent.isWaxed not implemented");
    }

    @HostAccess.Export
    public Object getRawText(Object side) {
        throw new UnsupportedOperationException("BlockSignComponent.getRawText not implemented");
    }

    @HostAccess.Export
    public String getText(Object side) {
        throw new UnsupportedOperationException("BlockSignComponent.getText not implemented");
    }

    @HostAccess.Export
    public Object getTextDyeColor(Object side) {
        throw new UnsupportedOperationException("BlockSignComponent.getTextDyeColor not implemented");
    }

    @HostAccess.Export
    public void setText(String message, Object side) {
        throw new UnsupportedOperationException("BlockSignComponent.setText not implemented");
    }

    @HostAccess.Export
    public void setTextDyeColor(Object color, Object side) {
        throw new UnsupportedOperationException("BlockSignComponent.setTextDyeColor not implemented");
    }

    @HostAccess.Export
    public void setWaxed(boolean waxed) {
        throw new UnsupportedOperationException("BlockSignComponent.setWaxed not implemented");
    }
}
