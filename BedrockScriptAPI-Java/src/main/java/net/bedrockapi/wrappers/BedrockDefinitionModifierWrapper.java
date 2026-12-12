package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockDefinitionModifierWrapper {

    public BedrockDefinitionModifierWrapper() {}

    @HostAccess.Export
    public Object addedComponentGroups() {
        throw new UnsupportedOperationException("DefinitionModifier.addedComponentGroups not implemented");
    }

    @HostAccess.Export
    public Object removedComponentGroups() {
        throw new UnsupportedOperationException("DefinitionModifier.removedComponentGroups not implemented");
    }
}
