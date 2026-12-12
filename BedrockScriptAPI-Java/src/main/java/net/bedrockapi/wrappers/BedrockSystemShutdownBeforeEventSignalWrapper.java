package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BedrockSystemShutdownBeforeEventSignalWrapper {
    private final List<Value> listeners = new CopyOnWriteArrayList<>();

    @HostAccess.Export
    public Object subscribe(Value callback) {
        listeners.add(callback);
        return callback;
    }

    @HostAccess.Export
    public void unsubscribe(Value callback) {
        listeners.remove(callback);
    }

    public void fire() {
        for (Value listener : listeners) {
            if (listener.canExecute()) {
                try {
                    listener.execute(new Object());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
