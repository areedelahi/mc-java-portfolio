package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHurtAfterEventSignalWrapper {

    private final java.util.List<org.graalvm.polyglot.Value> callbacks = new java.util.concurrent.CopyOnWriteArrayList<>();

    public BedrockEntityHurtAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(org.graalvm.polyglot.Value callback) {
        if (callback.canExecute()) {
            callbacks.add(callback);
            return callback;
        }
        return null;
    }

    public void fire(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.damagesource.DamageSource source, float damage) {
        if (callbacks.isEmpty()) return;
        BedrockEntityHurtAfterEventWrapper event = new BedrockEntityHurtAfterEventWrapper(entity, source, damage);
        for (org.graalvm.polyglot.Value v : callbacks) {
            try { v.execute(event); } catch (Exception e) { System.err.println("[BedrockJS] Error in entityHurt: " + e.getMessage()); }
        }
    }

    @HostAccess.Export
    public void unsubscribe(org.graalvm.polyglot.Value callback) {
        callbacks.removeIf(c -> c.equals(callback));
    }
}
