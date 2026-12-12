package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BedrockSystemStartupBeforeEventSignalWrapper {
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

    public void fire(net.minecraft.server.MinecraftServer server) {
        BedrockSystemStartupBeforeEventWrapper eventObj = new BedrockSystemStartupBeforeEventWrapper(server);
        for (Value listener : listeners) {
            if (listener.canExecute()) {
                try {
                    listener.execute(eventObj);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
