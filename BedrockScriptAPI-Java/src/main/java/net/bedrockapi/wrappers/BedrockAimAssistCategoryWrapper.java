package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockAimAssistCategoryWrapper {

    public BedrockAimAssistCategoryWrapper() {}

    @HostAccess.Export
    public double defaultBlockPriority() {
        throw new UnsupportedOperationException("AimAssistCategory.defaultBlockPriority not implemented");
    }

    @HostAccess.Export
    public double defaultEntityPriority() {
        throw new UnsupportedOperationException("AimAssistCategory.defaultEntityPriority not implemented");
    }

    @HostAccess.Export
    public String identifier() {
        throw new UnsupportedOperationException("AimAssistCategory.identifier not implemented");
    }

    @HostAccess.Export
    public Object getBlockPriorities() {
        throw new UnsupportedOperationException("AimAssistCategory.getBlockPriorities not implemented");
    }

    @HostAccess.Export
    public Object getBlockTagPriorities() {
        throw new UnsupportedOperationException("AimAssistCategory.getBlockTagPriorities not implemented");
    }

    @HostAccess.Export
    public Object getEntityPriorities() {
        throw new UnsupportedOperationException("AimAssistCategory.getEntityPriorities not implemented");
    }

    @HostAccess.Export
    public Object getEntityTypeFamilyPriorities() {
        throw new UnsupportedOperationException("AimAssistCategory.getEntityTypeFamilyPriorities not implemented");
    }
}
