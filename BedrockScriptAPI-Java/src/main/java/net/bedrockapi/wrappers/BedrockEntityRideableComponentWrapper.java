package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityRideableComponentWrapper {

    public BedrockEntityRideableComponentWrapper() {}

    @HostAccess.Export
    public double controllingSeat() {
        throw new UnsupportedOperationException("EntityRideableComponent.controllingSeat not implemented");
    }

    @HostAccess.Export
    public boolean crouchingSkipInteract() {
        throw new UnsupportedOperationException("EntityRideableComponent.crouchingSkipInteract not implemented");
    }

    @HostAccess.Export
    public String interactText() {
        throw new UnsupportedOperationException("EntityRideableComponent.interactText not implemented");
    }

    @HostAccess.Export
    public double passengerMaxWidth() {
        throw new UnsupportedOperationException("EntityRideableComponent.passengerMaxWidth not implemented");
    }

    @HostAccess.Export
    public boolean pullInEntities() {
        throw new UnsupportedOperationException("EntityRideableComponent.pullInEntities not implemented");
    }

    @HostAccess.Export
    public boolean riderCanInteract() {
        throw new UnsupportedOperationException("EntityRideableComponent.riderCanInteract not implemented");
    }

    @HostAccess.Export
    public double seatCount() {
        throw new UnsupportedOperationException("EntityRideableComponent.seatCount not implemented");
    }

    @HostAccess.Export
    public boolean addRider(Object rider) {
        throw new UnsupportedOperationException("EntityRideableComponent.addRider not implemented");
    }

    @HostAccess.Export
    public void ejectRider(Object rider) {
        throw new UnsupportedOperationException("EntityRideableComponent.ejectRider not implemented");
    }

    @HostAccess.Export
    public void ejectRiders() {
        throw new UnsupportedOperationException("EntityRideableComponent.ejectRiders not implemented");
    }

    @HostAccess.Export
    public Object getFamilyTypes() {
        throw new UnsupportedOperationException("EntityRideableComponent.getFamilyTypes not implemented");
    }

    @HostAccess.Export
    public Object getRiders() {
        throw new UnsupportedOperationException("EntityRideableComponent.getRiders not implemented");
    }

    @HostAccess.Export
    public Object getSeats() {
        throw new UnsupportedOperationException("EntityRideableComponent.getSeats not implemented");
    }
}
