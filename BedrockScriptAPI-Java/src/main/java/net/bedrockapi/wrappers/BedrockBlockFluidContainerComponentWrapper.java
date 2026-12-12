package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockFluidContainerComponentWrapper {

    public BedrockBlockFluidContainerComponentWrapper() {}

    @HostAccess.Export
    public double fillLevel() {
        throw new UnsupportedOperationException("BlockFluidContainerComponent.fillLevel not implemented");
    }

    @HostAccess.Export
    public Object fluidColor() {
        throw new UnsupportedOperationException("BlockFluidContainerComponent.fluidColor not implemented");
    }

    @HostAccess.Export
    public void addDye(Object dye) {
        throw new UnsupportedOperationException("BlockFluidContainerComponent.addDye not implemented");
    }

    @HostAccess.Export
    public Object getFluidType() {
        throw new UnsupportedOperationException("BlockFluidContainerComponent.getFluidType not implemented");
    }

    @HostAccess.Export
    public void setFluidType(Object fluidType) {
        throw new UnsupportedOperationException("BlockFluidContainerComponent.setFluidType not implemented");
    }

    @HostAccess.Export
    public void setPotion(Object itemStack) {
        throw new UnsupportedOperationException("BlockFluidContainerComponent.setPotion not implemented");
    }
}
