package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockWeatherChangeBeforeEventSignalWrapper {

    public BedrockWeatherChangeBeforeEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("WeatherChangeBeforeEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("WeatherChangeBeforeEventSignal.unsubscribe not implemented");
    }
}
