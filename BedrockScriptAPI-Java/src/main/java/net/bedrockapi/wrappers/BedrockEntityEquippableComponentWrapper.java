package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityEquippableComponentWrapper extends BedrockProxyObject {

    public final net.minecraft.world.entity.Entity minecraftEntity;

    public BedrockEntityEquippableComponentWrapper(net.minecraft.world.entity.Entity minecraftEntity) {
        this.minecraftEntity = minecraftEntity;
    }

    @HostAccess.Export
    public double getTotalArmor() {
        throw new UnsupportedOperationException("EntityEquippableComponent.totalArmor not implemented");
    }

    @HostAccess.Export
    public double getTotalToughness() {
        throw new UnsupportedOperationException("EntityEquippableComponent.totalToughness not implemented");
    }

    @HostAccess.Export
    public Object getEquipment(Object equipmentSlot) {
        if (this.minecraftEntity instanceof net.minecraft.world.entity.LivingEntity le) {
            net.minecraft.world.entity.EquipmentSlot slot = getSlot(equipmentSlot.toString());
            if (slot != null) {
                net.minecraft.world.item.ItemStack stack = le.getItemBySlot(slot);
                if (stack != null && !stack.isEmpty()) {
                    return new BedrockItemStackWrapper(stack);
                }
            } else {
                System.err.println("[BedrockJS] Warning: Unknown equipment slot: " + equipmentSlot);
            }
        } else {
            System.err.println("[BedrockJS] Warning: Attempted to get equipment on non-living entity.");
        }
        return null;
    }

    @HostAccess.Export
    public Object getEquipmentSlot(Object equipmentSlot) {
        throw new UnsupportedOperationException("EntityEquippableComponent.getEquipmentSlot not implemented");
    }

    @HostAccess.Export
    public boolean setEquipment(Object equipmentSlot, Object itemStack) {
        if (this.minecraftEntity instanceof net.minecraft.world.entity.LivingEntity le) {
            net.minecraft.world.entity.EquipmentSlot slot = getSlot(equipmentSlot.toString());
            if (slot != null) {
                if (itemStack instanceof BedrockItemStackWrapper w) {
                    le.setItemSlot(slot, w.minecraftStack.copy());
                    return true;
                } else if (itemStack == null) {
                    le.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
                    return true;
                }
            } else {
                System.err.println("[BedrockJS] Warning: Unknown equipment slot: " + equipmentSlot);
            }
        } else {
            System.err.println("[BedrockJS] Warning: Attempted to set equipment on non-living entity.");
        }
        return false;
    }

    private net.minecraft.world.entity.EquipmentSlot getSlot(String slot) {
        return switch (slot.toLowerCase()) {
            case "head" -> net.minecraft.world.entity.EquipmentSlot.HEAD;
            case "chest" -> net.minecraft.world.entity.EquipmentSlot.CHEST;
            case "legs" -> net.minecraft.world.entity.EquipmentSlot.LEGS;
            case "feet", "feet_equipment" -> net.minecraft.world.entity.EquipmentSlot.FEET;
            case "mainhand" -> net.minecraft.world.entity.EquipmentSlot.MAINHAND;
            case "offhand" -> net.minecraft.world.entity.EquipmentSlot.OFFHAND;
            default -> null;
        };
    }
}
