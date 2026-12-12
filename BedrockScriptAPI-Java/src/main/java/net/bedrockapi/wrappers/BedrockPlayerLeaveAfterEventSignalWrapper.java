package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BedrockPlayerLeaveAfterEventSignalWrapper {

    private final List<Value> callbacks = new CopyOnWriteArrayList<>();

    public BedrockPlayerLeaveAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(org.graalvm.polyglot.Value callback) {
        if (callback.canExecute()) {
            callbacks.add(callback);
            return callback;
        }
        return null;
    }

    public void fire(ServerPlayer player) {
        if (callbacks.isEmpty()) return;
        BedrockPlayerLeaveAfterEventWrapper event = new BedrockPlayerLeaveAfterEventWrapper(player);
        for (Value v : callbacks) {
            try { 
                v.execute(event); 
            } catch (Exception e) { 
                System.err.println("[BedrockJS] Error in playerLeave: " + e.getMessage()); 
            }
        }
    }

    @HostAccess.Export
    public void unsubscribe(org.graalvm.polyglot.Value callback) {
        callbacks.removeIf(c -> c.equals(callback));
    }
}
