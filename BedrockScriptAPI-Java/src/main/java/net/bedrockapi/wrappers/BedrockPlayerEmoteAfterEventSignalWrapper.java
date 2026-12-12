package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerEmoteAfterEventSignalWrapper {
    private final java.util.List<org.graalvm.polyglot.Value> callbacks = new java.util.concurrent.CopyOnWriteArrayList<>();

    public BedrockPlayerEmoteAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(org.graalvm.polyglot.Value callback) {
        if (callback.canExecute()) {
            callbacks.add(callback);
            return callback;
        }
        return null;
    }

    @HostAccess.Export
    public void unsubscribe(org.graalvm.polyglot.Value callback) {
        callbacks.removeIf(c -> c.equals(callback));
    }
}
