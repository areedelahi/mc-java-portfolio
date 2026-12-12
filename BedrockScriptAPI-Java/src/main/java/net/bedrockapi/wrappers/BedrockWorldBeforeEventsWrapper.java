package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockWorldBeforeEventsWrapper extends BedrockProxyObject {

    public static final BedrockEntityHurtBeforeEventSignalWrapper ENTITY_HURT = new BedrockEntityHurtBeforeEventSignalWrapper();

    @HostAccess.Export
    public BedrockEntityHurtBeforeEventSignalWrapper entityHurt = ENTITY_HURT;

    @HostAccess.Export
    public BedrockEntityHurtBeforeEventSignalWrapper entityHurt() {
        return ENTITY_HURT;
    }
}
