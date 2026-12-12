package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityInventoryComponentWrapper extends BedrockProxyObject {

    public final net.minecraft.world.entity.Entity minecraftEntity;

    public BedrockEntityInventoryComponentWrapper(net.minecraft.world.entity.Entity minecraftEntity) {
        this.minecraftEntity = minecraftEntity;
    }

    @HostAccess.Export
    public double getAdditionalSlotsPerStrength() {
        throw new UnsupportedOperationException("EntityInventoryComponent.additionalSlotsPerStrength not implemented");
    }

    @HostAccess.Export
    public boolean getCanBeSiphonedFrom() {
        throw new UnsupportedOperationException("EntityInventoryComponent.canBeSiphonedFrom not implemented");
    }

    @HostAccess.Export
    public Object getContainer() {
        if (this.minecraftEntity instanceof net.minecraft.world.entity.player.Player p) {
            return new BedrockContainerWrapper(p.getInventory());
        }
        return null;
    }

    @HostAccess.Export
    public String getContainerType() {
        throw new UnsupportedOperationException("EntityInventoryComponent.containerType not implemented");
    }

    @HostAccess.Export
    public double getInventorySize() {
        throw new UnsupportedOperationException("EntityInventoryComponent.inventorySize not implemented");
    }

    @HostAccess.Export
    public boolean getRestrictToOwner() {
        throw new UnsupportedOperationException("EntityInventoryComponent.restrictToOwner not implemented");
    }
}
