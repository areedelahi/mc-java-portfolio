package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityBreathableComponentWrapper {

    public BedrockEntityBreathableComponentWrapper() {}

    @HostAccess.Export
    public boolean breathesAir() {
        throw new UnsupportedOperationException("EntityBreathableComponent.breathesAir not implemented");
    }

    @HostAccess.Export
    public boolean breathesLava() {
        throw new UnsupportedOperationException("EntityBreathableComponent.breathesLava not implemented");
    }

    @HostAccess.Export
    public boolean breathesSolids() {
        throw new UnsupportedOperationException("EntityBreathableComponent.breathesSolids not implemented");
    }

    @HostAccess.Export
    public boolean breathesWater() {
        throw new UnsupportedOperationException("EntityBreathableComponent.breathesWater not implemented");
    }

    @HostAccess.Export
    public boolean generatesBubbles() {
        throw new UnsupportedOperationException("EntityBreathableComponent.generatesBubbles not implemented");
    }

    @HostAccess.Export
    public double inhaleTime() {
        throw new UnsupportedOperationException("EntityBreathableComponent.inhaleTime not implemented");
    }

    @HostAccess.Export
    public double suffocateTime() {
        throw new UnsupportedOperationException("EntityBreathableComponent.suffocateTime not implemented");
    }

    @HostAccess.Export
    public double totalSupply() {
        throw new UnsupportedOperationException("EntityBreathableComponent.totalSupply not implemented");
    }

    @HostAccess.Export
    public Object getBreatheBlocks() {
        throw new UnsupportedOperationException("EntityBreathableComponent.getBreatheBlocks not implemented");
    }

    @HostAccess.Export
    public Object getNonBreatheBlocks() {
        throw new UnsupportedOperationException("EntityBreathableComponent.getNonBreatheBlocks not implemented");
    }
}
