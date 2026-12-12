package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockMolangVariableMapWrapper {

    public BedrockMolangVariableMapWrapper() {}

    @HostAccess.Export
    public void setColorRGB(String variableName, Object color) {
        throw new UnsupportedOperationException("MolangVariableMap.setColorRGB not implemented");
    }

    @HostAccess.Export
    public void setColorRGBA(String variableName, Object color) {
        throw new UnsupportedOperationException("MolangVariableMap.setColorRGBA not implemented");
    }

    @HostAccess.Export
    public void setFloat(String variableName, double number) {
        throw new UnsupportedOperationException("MolangVariableMap.setFloat not implemented");
    }

    @HostAccess.Export
    public void setSpeedAndDirection(String variableName, double speed, Object direction) {
        throw new UnsupportedOperationException("MolangVariableMap.setSpeedAndDirection not implemented");
    }

    @HostAccess.Export
    public void setVector3(String variableName, Object vector) {
        throw new UnsupportedOperationException("MolangVariableMap.setVector3 not implemented");
    }
}
