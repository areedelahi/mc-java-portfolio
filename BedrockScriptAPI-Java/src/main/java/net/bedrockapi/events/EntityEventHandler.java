package net.bedrockapi.events;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.bedrockapi.wrappers.BedrockEntityHurtBeforeEventSignalWrapper;
import net.bedrockapi.wrappers.BedrockWorldAfterEventsWrapper;
import org.graalvm.polyglot.Value;

public class EntityEventHandler {

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(EntityEventHandler::onAllowDamage);
        ServerLivingEntityEvents.AFTER_DEATH.register(EntityEventHandler::onAfterDeath);
    }

    private static boolean onAllowDamage(LivingEntity entity, DamageSource source, float amount) {
        try {
            BedrockEntityHurtBeforeEventSignalWrapper.EntityHurtBeforeEvent ev =
                new BedrockEntityHurtBeforeEventSignalWrapper.EntityHurtBeforeEvent(entity, source, amount);
            
            if (!BedrockEntityHurtBeforeEventSignalWrapper.LISTENERS.isEmpty()) {
                net.bedrockapi.BedrockScriptManager.logVerbose("Firing entityHurt beforeEvent to " + BedrockEntityHurtBeforeEventSignalWrapper.LISTENERS.size() + " listeners");
            }
            for (Value listener : BedrockEntityHurtBeforeEventSignalWrapper.LISTENERS) {
                try {
                    listener.execute(ev);
                } catch (Exception e) {
                    System.err.println("[BedrockJS] ERROR in entityHurt beforeEvent listener: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            if (ev.cancel) {
                net.bedrockapi.BedrockScriptManager.logVerbose("entityHurt beforeEvent was CANCELED by JS script");
                return false;
            }
            BedrockWorldAfterEventsWrapper.ENTITY_HURT.fire(entity, source, amount);
        } catch (Exception e) {
            System.err.println("[BedrockJS] ERROR in EntityEventHandler.onAllowDamage: " + e.getMessage());
            e.printStackTrace();
        }
        return true;
    }

    private static void onAfterDeath(LivingEntity entity, DamageSource source) {
        try {
            BedrockWorldAfterEventsWrapper.ENTITY_DIE.fire(entity, source);
        } catch (Exception e) {
            System.err.println("[BedrockJS] ERROR in EntityEventHandler.onAfterDeath: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
