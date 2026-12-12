package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemFoodComponentWrapper {

    public BedrockItemFoodComponentWrapper() {}

    @HostAccess.Export
    public boolean canAlwaysEat() {
        throw new UnsupportedOperationException("ItemFoodComponent.canAlwaysEat not implemented");
    }

    @HostAccess.Export
    public double nutrition() {
        throw new UnsupportedOperationException("ItemFoodComponent.nutrition not implemented");
    }

    @HostAccess.Export
    public double saturationModifier() {
        throw new UnsupportedOperationException("ItemFoodComponent.saturationModifier not implemented");
    }

    @HostAccess.Export
    public String usingConvertsTo() {
        throw new UnsupportedOperationException("ItemFoodComponent.usingConvertsTo not implemented");
    }
}
