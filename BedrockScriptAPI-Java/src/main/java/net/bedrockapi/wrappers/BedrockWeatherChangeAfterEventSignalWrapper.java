package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockWeatherChangeAfterEventSignalWrapper {

    public BedrockWeatherChangeAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("WeatherChangeAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("WeatherChangeAfterEventSignal.unsubscribe not implemented");
    }
}
