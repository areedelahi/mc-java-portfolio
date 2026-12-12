package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockScreenDisplayWrapper {

    public BedrockScreenDisplayWrapper() {}

    @HostAccess.Export
    public boolean isValid() {
        throw new UnsupportedOperationException("ScreenDisplay.isValid not implemented");
    }

    @HostAccess.Export
    public Object getHiddenHudElements() {
        throw new UnsupportedOperationException("ScreenDisplay.getHiddenHudElements not implemented");
    }

    @HostAccess.Export
    public void hideAllExcept(Object hudElements) {
        throw new UnsupportedOperationException("ScreenDisplay.hideAllExcept not implemented");
    }

    @HostAccess.Export
    public boolean isForcedHidden(Object hudElement) {
        throw new UnsupportedOperationException("ScreenDisplay.isForcedHidden not implemented");
    }

    @HostAccess.Export
    public void resetHudElementsVisibility() {
        throw new UnsupportedOperationException("ScreenDisplay.resetHudElementsVisibility not implemented");
    }

    @HostAccess.Export
    public void setActionBar(String text) {
        throw new UnsupportedOperationException("ScreenDisplay.setActionBar not implemented");
    }

    @HostAccess.Export
    public void setHudVisibility(Object visible, Object hudElements) {
        throw new UnsupportedOperationException("ScreenDisplay.setHudVisibility not implemented");
    }

    @HostAccess.Export
    public void setTitle(String title, Object options) {
        throw new UnsupportedOperationException("ScreenDisplay.setTitle not implemented");
    }

    @HostAccess.Export
    public void updateSubtitle(String subtitle) {
        throw new UnsupportedOperationException("ScreenDisplay.updateSubtitle not implemented");
    }
}
