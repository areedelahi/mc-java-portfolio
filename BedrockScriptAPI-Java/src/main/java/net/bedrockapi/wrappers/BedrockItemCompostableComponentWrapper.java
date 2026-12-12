package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemCompostableComponentWrapper {

    public BedrockItemCompostableComponentWrapper() {}

    @HostAccess.Export
    public double compostingChance() {
        throw new UnsupportedOperationException("ItemCompostableComponent.compostingChance not implemented");
    }
}
