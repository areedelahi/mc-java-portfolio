package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockAimAssistRegistryWrapper {

    public BedrockAimAssistRegistryWrapper() {}

    @HostAccess.Export
    public Object addCategory(Object category) {
        throw new UnsupportedOperationException("AimAssistRegistry.addCategory not implemented");
    }

    @HostAccess.Export
    public Object addPreset(Object preset) {
        throw new UnsupportedOperationException("AimAssistRegistry.addPreset not implemented");
    }

    @HostAccess.Export
    public Object getCategories() {
        throw new UnsupportedOperationException("AimAssistRegistry.getCategories not implemented");
    }

    @HostAccess.Export
    public Object getCategory(String categoryId) {
        throw new UnsupportedOperationException("AimAssistRegistry.getCategory not implemented");
    }

    @HostAccess.Export
    public Object getPreset(String presetId) {
        throw new UnsupportedOperationException("AimAssistRegistry.getPreset not implemented");
    }

    @HostAccess.Export
    public Object getPresets() {
        throw new UnsupportedOperationException("AimAssistRegistry.getPresets not implemented");
    }
}
