package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import java.util.List;
import java.util.ArrayList;

public class BedrockComponentHelper {

    public static Object getComponent(Entity entity, String componentId) {
        if (componentId == null) return null;
        String id = componentId.toLowerCase();

        if (id.equals("minecraft:health") || id.equals("health")) {
            if (entity instanceof LivingEntity le) {
                return new HealthComponent(le);
            }
        }

        if (id.equals("minecraft:movement") || id.equals("movement")) {
            if (entity instanceof LivingEntity le) {
                return new MovementComponent(le);
            }
        }

        if (id.equals("minecraft:inventory") || id.equals("inventory")) {
            if (entity instanceof Player p) {
                return new InventoryComponent(p.getInventory());
            } else if (entity instanceof Container c) {
                return new InventoryComponent(c);
            }
        }

        if (id.equals("minecraft:type_family") || id.equals("type_family")) {
            return new TypeFamilyComponent(entity);
        }

        if (id.equals("minecraft:equippable") || id.equals("equippable")) {
            if (entity instanceof LivingEntity le) {
                return new EquippableComponent(le);
            }
        }

        if (id.equals("minecraft:tameable") || id.equals("tameable")) {
            if (entity instanceof TamableAnimal ta) {
                return new TameableComponent(ta);
            }
        }

        if (id.equals("minecraft:is_baby") || id.equals("is_baby")) {
            if (entity instanceof AgeableMob am) {
                return new IsBabyComponent(am);
            }
        }

        return null;
    }

    public static Object[] getComponents(Entity entity) {
        List<Object> list = new ArrayList<>();
        String[] ids = {
            "minecraft:health", "minecraft:movement", "minecraft:inventory",
            "minecraft:type_family", "minecraft:equippable", "minecraft:tameable", "minecraft:is_baby"
        };
        for (String id : ids) {
            Object comp = getComponent(entity, id);
            if (comp != null) list.add(comp);
        }
        return list.toArray();
    }


    public static class HealthComponent {
        private final LivingEntity entity;
        public HealthComponent(LivingEntity entity) { this.entity = entity; }

        @HostAccess.Export public String typeId = "minecraft:health";
        @HostAccess.Export public double currentValue() { return this.entity.getHealth(); }
        @HostAccess.Export public double value() { return currentValue(); }
        @HostAccess.Export public double effectiveMax() { return this.entity.getMaxHealth(); }
        @HostAccess.Export public double defaultValue() { return effectiveMax(); }
        
        @HostAccess.Export
        public boolean setCurrentValue(double val) {
            this.entity.setHealth((float) val);
            return true;
        }

        @HostAccess.Export
        public void resetToDefaultValue() {
            this.entity.setHealth(this.entity.getMaxHealth());
        }

        @HostAccess.Export
        public void resetToMaxValue() {
            this.entity.setHealth(this.entity.getMaxHealth());
        }
    }

    public static class MovementComponent {
        private final LivingEntity entity;
        public MovementComponent(LivingEntity entity) { this.entity = entity; }

        @HostAccess.Export public String typeId = "minecraft:movement";
        @HostAccess.Export public double currentValue() { return this.entity.getSpeed(); }
        @HostAccess.Export public double defaultValue() { return 0.25; }
    }

    public static class InventoryComponent {
        private final BedrockContainerWrapper container;
        public InventoryComponent(Container container) {
            this.container = new BedrockContainerWrapper(container);
        }

        @HostAccess.Export public String typeId = "minecraft:inventory";
        @HostAccess.Export public Object container() { return this.container; }
    }

    public static class TypeFamilyComponent {
        private final Entity entity;
        public TypeFamilyComponent(Entity entity) { this.entity = entity; }

        @HostAccess.Export public String typeId = "minecraft:type_family";

        @HostAccess.Export
        public String[] getTypeFamilies() {
            String type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.entity.getType()).getPath();
            return new String[]{ type, "mob", "entity" };
        }

        @HostAccess.Export
        public boolean hasTypeFamily(String family) {
            for (String f : getTypeFamilies()) {
                if (f.equalsIgnoreCase(family)) return true;
            }
            return false;
        }
    }

    public static class EquippableComponent {
        private final LivingEntity entity;
        public EquippableComponent(LivingEntity entity) { this.entity = entity; }

        @HostAccess.Export public String typeId = "minecraft:equippable";

        @HostAccess.Export
        public Object getEquipment(String slot) {
            net.minecraft.world.entity.EquipmentSlot eqSlot = parseSlot(slot);
            if (eqSlot != null) {
                net.minecraft.world.item.ItemStack stack = this.entity.getItemBySlot(eqSlot);
                return stack.isEmpty() ? null : new BedrockItemStackWrapper(stack);
            }
            return null;
        }

        @HostAccess.Export
        public boolean setEquipment(String slot, Object itemStack) {
            net.minecraft.world.entity.EquipmentSlot eqSlot = parseSlot(slot);
            if (eqSlot != null) {
                if (itemStack instanceof BedrockItemStackWrapper wrapper) {
                    this.entity.setItemSlot(eqSlot, wrapper.minecraftStack.copy());
                    return true;
                } else if (itemStack == null) {
                    this.entity.setItemSlot(eqSlot, net.minecraft.world.item.ItemStack.EMPTY);
                    return true;
                }
            }
            return false;
        }

        private net.minecraft.world.entity.EquipmentSlot parseSlot(String slot) {
            if (slot == null) return net.minecraft.world.entity.EquipmentSlot.MAINHAND;
            String s = slot.toLowerCase();
            if (s.contains("head") || s.contains("helmet")) return net.minecraft.world.entity.EquipmentSlot.HEAD;
            if (s.contains("chest") || s.contains("chestplate")) return net.minecraft.world.entity.EquipmentSlot.CHEST;
            if (s.contains("legs") || s.contains("leggings")) return net.minecraft.world.entity.EquipmentSlot.LEGS;
            if (s.contains("feet") || s.contains("boots")) return net.minecraft.world.entity.EquipmentSlot.FEET;
            if (s.contains("offhand")) return net.minecraft.world.entity.EquipmentSlot.OFFHAND;
            return net.minecraft.world.entity.EquipmentSlot.MAINHAND;
        }
    }

    public static class TameableComponent {
        private final TamableAnimal animal;
        public TameableComponent(TamableAnimal animal) { this.animal = animal; }

        @HostAccess.Export public String typeId = "minecraft:tameable";
        @HostAccess.Export public boolean isTamed() { return this.animal.isTame(); }
        @HostAccess.Export public boolean tame() {
            this.animal.setTame(true, true);
            return true;
        }
    }

    public static class IsBabyComponent {
        private final AgeableMob mob;
        public IsBabyComponent(AgeableMob mob) { this.mob = mob; }

        @HostAccess.Export public String typeId = "minecraft:is_baby";
        @HostAccess.Export public boolean value() { return this.mob.isBaby(); }
    }
}
