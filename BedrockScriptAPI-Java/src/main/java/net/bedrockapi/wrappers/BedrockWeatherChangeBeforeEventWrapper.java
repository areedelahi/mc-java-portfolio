package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockWeatherChangeBeforeEventWrapper {

    public BedrockWeatherChangeBeforeEventWrapper() {}

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("WeatherChangeBeforeEvent.cancel not implemented");
    }

    @HostAccess.Export
    public double duration() {
        throw new UnsupportedOperationException("WeatherChangeBeforeEvent.duration not implemented");
    }

    @HostAccess.Export
    public Object newWeather() {
        throw new UnsupportedOperationException("WeatherChangeBeforeEvent.newWeather not implemented");
    }

    @HostAccess.Export
    public Object previousWeather() {
        throw new UnsupportedOperationException("WeatherChangeBeforeEvent.previousWeather not implemented");
    }
}
