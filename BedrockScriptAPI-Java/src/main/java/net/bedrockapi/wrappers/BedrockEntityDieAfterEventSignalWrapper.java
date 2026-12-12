package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityDieAfterEventSignalWrapper {

    private final java.util.List<org.graalvm.polyglot.Value> callbacks = new java.util.concurrent.CopyOnWriteArrayList<>();

    public BedrockEntityDieAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(org.graalvm.polyglot.Value callback) {
        System.out.println("[BedrockJS] entityDie.subscribe called!");
        if (callback.canExecute()) {
            callbacks.add(callback);
            System.out.println("[BedrockJS] Callback registered successfully! Total callbacks: " + callbacks.size());
            return callback;
        }
        System.out.println("[BedrockJS] Failed to register callback. Can Execute? " + callback.canExecute());
        return null;
    }

    public void fire(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.damagesource.DamageSource source) {
        if (callbacks.isEmpty()) return;
        BedrockEntityDieAfterEventWrapper event = new BedrockEntityDieAfterEventWrapper(entity, source);
        for (org.graalvm.polyglot.Value v : callbacks) {
            try { v.execute(event); } catch (Exception e) { System.err.println("[BedrockJS] Error in entityDie: " + e.getMessage()); }
        }
    }

    @HostAccess.Export
    public void unsubscribe(org.graalvm.polyglot.Value callback) {
        callbacks.removeIf(c -> c.equals(callback));
    }
}
