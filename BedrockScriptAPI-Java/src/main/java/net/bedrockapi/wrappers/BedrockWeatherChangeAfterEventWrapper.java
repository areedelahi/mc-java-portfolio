package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockWeatherChangeAfterEventWrapper {

    public BedrockWeatherChangeAfterEventWrapper() {}

    @HostAccess.Export
    public String dimension() {
        throw new UnsupportedOperationException("WeatherChangeAfterEvent.dimension not implemented");
    }

    @HostAccess.Export
    public Object newWeather() {
        throw new UnsupportedOperationException("WeatherChangeAfterEvent.newWeather not implemented");
    }

    @HostAccess.Export
    public Object previousWeather() {
        throw new UnsupportedOperationException("WeatherChangeAfterEvent.previousWeather not implemented");
    }
}
