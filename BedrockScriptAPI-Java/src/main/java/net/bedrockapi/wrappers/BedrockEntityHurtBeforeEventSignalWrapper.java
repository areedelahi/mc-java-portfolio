package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;
import java.util.ArrayList;
import java.util.List;

public class BedrockEntityHurtBeforeEventSignalWrapper {

    public static final List<Value> LISTENERS = new ArrayList<>();

    @HostAccess.Export
    public void subscribe(Value callback) {
        if (callback != null && callback.canExecute()) {
            LISTENERS.add(callback);
        }
    }

    @HostAccess.Export
    public void unsubscribe(Value callback) {
        LISTENERS.remove(callback);
    }

    public static class EntityHurtBeforeEvent {
        @HostAccess.Export public BedrockEntityWrapper hurtEntity;
        @HostAccess.Export public BedrockEntityWrapper entity;
        @HostAccess.Export public DamageSourceWrapper damageSource;
        @HostAccess.Export public float damage;
        @HostAccess.Export public boolean cancel = false;

        public EntityHurtBeforeEvent(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.damagesource.DamageSource source, float damage) {
            this.hurtEntity = new BedrockEntityWrapper(entity);
            this.entity = this.hurtEntity;
            this.damageSource = new DamageSourceWrapper(source);
            this.damage = damage;
        }
    }

    public static class DamageSourceWrapper {
        @HostAccess.Export public BedrockEntityWrapper damagingEntity;
        @HostAccess.Export public String cause;

        public DamageSourceWrapper(net.minecraft.world.damagesource.DamageSource source) {
            if (source.getEntity() != null) {
                this.damagingEntity = new BedrockEntityWrapper(source.getEntity());
            }
            this.cause = source.getMsgId();
        }
    }
}
