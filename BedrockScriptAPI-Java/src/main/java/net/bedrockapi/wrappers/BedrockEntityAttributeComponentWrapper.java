package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityAttributeComponentWrapper {

    private final net.minecraft.world.entity.Entity entity;
    private final String attributeId;

    public BedrockEntityAttributeComponentWrapper(net.minecraft.world.entity.Entity entity, String attributeId) {
        this.entity = entity;
        this.attributeId = attributeId;
    }

    @HostAccess.Export
    public double currentValue() {
        throw new UnsupportedOperationException("EntityAttributeComponent.currentValue not implemented");
    }

    @HostAccess.Export
    public double defaultValue() {
        throw new UnsupportedOperationException("EntityAttributeComponent.defaultValue not implemented");
    }

    @HostAccess.Export
    public double effectiveMax() {
        throw new UnsupportedOperationException("EntityAttributeComponent.effectiveMax not implemented");
    }

    @HostAccess.Export
    public double effectiveMin() {
        throw new UnsupportedOperationException("EntityAttributeComponent.effectiveMin not implemented");
    }

    @HostAccess.Export
    public void resetToDefaultValue() {
        throw new UnsupportedOperationException("EntityAttributeComponent.resetToDefaultValue not implemented");
    }

    @HostAccess.Export
    public void resetToMaxValue() {
        throw new UnsupportedOperationException("EntityAttributeComponent.resetToMaxValue not implemented");
    }

    @HostAccess.Export
    public void resetToMinValue() {
        throw new UnsupportedOperationException("EntityAttributeComponent.resetToMinValue not implemented");
    }

    @HostAccess.Export
    public boolean setCurrentValue(double value) {
        if (this.entity instanceof net.minecraft.world.entity.LivingEntity le) {
            net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr = null;
            if (this.attributeId.equals("minecraft:health")) {
                attr = net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH;
            } else if (this.attributeId.equals("minecraft:movement")) {
                attr = net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED;
            } else {
                System.err.println("[BedrockJS] Warning: Unknown or unsupported attribute: " + this.attributeId);
            }
            if (attr != null) {
                net.minecraft.world.entity.ai.attributes.AttributeInstance instance = le.getAttribute(attr);
                if (instance != null) {
                    instance.setBaseValue(value);
                    if (this.attributeId.equals("minecraft:health")) {
                        le.setHealth((float)Math.min(le.getHealth(), value));
                    }
                    return true;
                } else {
                    System.err.println("[BedrockJS] Warning: Entity missing attribute: " + this.attributeId);
                }
            }
        } else {
            System.err.println("[BedrockJS] Warning: Attempted to set attribute " + this.attributeId + " on non-living entity.");
        }
        return false;
    }
}
