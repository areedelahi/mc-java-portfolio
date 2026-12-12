package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BedrockWorldInitializeAfterEventSignalWrapper {

    private final List<Value> callbacks = new CopyOnWriteArrayList<>();

    public BedrockWorldInitializeAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(org.graalvm.polyglot.Value callback) {
        if (callback.canExecute()) {
            callbacks.add(callback);
            return callback;
        }
        return null;
    }

    public void fire() {
        if (callbacks.isEmpty()) return;
        BedrockWorldInitializeAfterEventWrapper event = new BedrockWorldInitializeAfterEventWrapper();
        for (Value v : callbacks) {
            try { 
                v.execute(event); 
            } catch (Exception e) { 
                System.err.println("[BedrockJS] Error in worldInitialize callback: " + e.getMessage()); 
            }
        }
    }

    @HostAccess.Export
    public void unsubscribe(org.graalvm.polyglot.Value callback) {
        callbacks.removeIf(c -> c.equals(callback));
    }
}
