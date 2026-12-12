package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityTypeFamilyComponentWrapper {

    public BedrockEntityTypeFamilyComponentWrapper() {}

    @HostAccess.Export
    public Object getTypeFamilies() {
        throw new UnsupportedOperationException("EntityTypeFamilyComponent.getTypeFamilies not implemented");
    }

    @HostAccess.Export
    public boolean hasTypeFamily(String typeFamily) {
        throw new UnsupportedOperationException("EntityTypeFamilyComponent.hasTypeFamily not implemented");
    }
}
