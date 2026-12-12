package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockAimAssistPresetWrapper {

    public BedrockAimAssistPresetWrapper() {}

    @HostAccess.Export
    public String identifier() {
        throw new UnsupportedOperationException("AimAssistPreset.identifier not implemented");
    }

    @HostAccess.Export
    public Object getExcludedBlockTagTargets() {
        throw new UnsupportedOperationException("AimAssistPreset.getExcludedBlockTagTargets not implemented");
    }

    @HostAccess.Export
    public Object getExcludedBlockTargets() {
        throw new UnsupportedOperationException("AimAssistPreset.getExcludedBlockTargets not implemented");
    }

    @HostAccess.Export
    public Object getExcludedEntityTargets() {
        throw new UnsupportedOperationException("AimAssistPreset.getExcludedEntityTargets not implemented");
    }

    @HostAccess.Export
    public Object getExcludedEntityTypeFamilyTargets() {
        throw new UnsupportedOperationException("AimAssistPreset.getExcludedEntityTypeFamilyTargets not implemented");
    }

    @HostAccess.Export
    public Object getItemSettings() {
        throw new UnsupportedOperationException("AimAssistPreset.getItemSettings not implemented");
    }

    @HostAccess.Export
    public Object getLiquidTargetingItems() {
        throw new UnsupportedOperationException("AimAssistPreset.getLiquidTargetingItems not implemented");
    }
}
