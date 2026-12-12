package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSystemBeforeEventsWrapper {

    public static final BedrockSystemShutdownBeforeEventSignalWrapper SHUTDOWN = new BedrockSystemShutdownBeforeEventSignalWrapper();
    public static final BedrockSystemStartupBeforeEventSignalWrapper STARTUP = new BedrockSystemStartupBeforeEventSignalWrapper();

    @HostAccess.Export
    public final BedrockSystemShutdownBeforeEventSignalWrapper shutdown = SHUTDOWN;

    @HostAccess.Export
    public final BedrockSystemStartupBeforeEventSignalWrapper startup = STARTUP;

    public BedrockSystemBeforeEventsWrapper() {}
}
