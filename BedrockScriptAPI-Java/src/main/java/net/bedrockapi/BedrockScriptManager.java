package net.bedrockapi;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;
import net.bedrockapi.wrappers.BedrockSystemWrapper;
import net.bedrockapi.wrappers.BedrockWorldWrapper;

public class BedrockScriptManager {

    public static net.minecraft.server.MinecraftServer SERVER_INSTANCE;
    public static final java.util.Map<String, java.util.Map<String, Object>> DYNAMIC_PROPERTIES = new java.util.concurrent.ConcurrentHashMap<>();
    public static boolean VERBOSE = Boolean.getBoolean("bedrockjs.verbose");
    private Context jsContext;
    public BedrockSystemWrapper systemWrapper;

    public static void logVerbose(String message) {
        if (VERBOSE) {
            System.out.println("[BedrockJS Verbose] " + message);
        }
    }

    public void initializeEngine() {
        HostAccess hostAccess = HostAccess.newBuilder(HostAccess.EXPLICIT).allowArrayAccess(true).allowListAccess(true).build();

        this.jsContext = Context.newBuilder("js")
                .allowHostAccess(hostAccess)
                .allowIO(true)
                .option("js.esm-eval-returns-exports", "true")
                .build();

        setupCoreModules();
    }

    private void setupCoreModules() {
        Value bindings = this.jsContext.getBindings("js");

        this.systemWrapper = new BedrockSystemWrapper(SERVER_INSTANCE);
        BedrockWorldWrapper worldWrapper = new BedrockWorldWrapper(SERVER_INSTANCE);

        bindings.putMember("system", systemWrapper);
        bindings.putMember("world", worldWrapper);

        // GraalVM export
        bindings.putMember("JavaEntityWrapper", net.bedrockapi.wrappers.BedrockEntityWrapper.class);
        bindings.putMember("JavaPlayerWrapper", net.bedrockapi.wrappers.BedrockPlayerWrapper.class);
        bindings.putMember("JavaItemStackWrapper", net.bedrockapi.wrappers.BedrockItemStackWrapper.class);

        // Enum mocks
        java.util.Map<String, String> equipmentSlot = new java.util.HashMap<>();
        equipmentSlot.put("mainhand", "mainhand");
        equipmentSlot.put("offhand", "offhand");
        equipmentSlot.put("head", "head");
        equipmentSlot.put("chest", "chest");
        equipmentSlot.put("legs", "legs");
        equipmentSlot.put("feet", "feet");
        bindings.putMember("JavaEquipmentSlot", equipmentSlot);

        java.util.Map<String, String> gameMode = new java.util.HashMap<>();
        gameMode.put("creative", "creative");
        gameMode.put("survival", "survival");
        gameMode.put("adventure", "adventure");
        gameMode.put("spectator", "spectator");
        bindings.putMember("JavaGameMode", gameMode);

        java.util.Map<String, Integer> cmdPermission = new java.util.HashMap<>();
        cmdPermission.put("Normal", 0);
        cmdPermission.put("Admin", 1);
        bindings.putMember("JavaCommandPermissionLevel", cmdPermission);

        java.util.Map<String, String> cmdParamType = new java.util.HashMap<>();
        cmdParamType.put("String", "String");
        cmdParamType.put("Boolean", "Boolean");
        cmdParamType.put("Int", "Int");
        cmdParamType.put("Float", "Float");
        cmdParamType.put("BlockPosition", "BlockPosition");
        cmdParamType.put("Location", "Location");
        cmdParamType.put("Player", "Player");
        cmdParamType.put("Entity", "Entity");
        bindings.putMember("JavaCustomCommandParamType", cmdParamType);

        java.util.Map<String, String> cmdStatus = new java.util.HashMap<>();
        cmdStatus.put("Success", "Success");
        cmdStatus.put("Error", "Error");
        bindings.putMember("JavaCustomCommandStatus", cmdStatus);
    }

    public void loadAndExecuteScript(java.io.File scriptFile) {
        System.out.println("[BedrockJS] Attempting to load script: " + scriptFile.getAbsolutePath());
        try {
            org.graalvm.polyglot.Source source = org.graalvm.polyglot.Source.newBuilder("js", scriptFile)
                .mimeType("application/javascript+module")
                .build();
            this.jsContext.eval(source);
            System.out.println("[BedrockJS] Successfully executed script: " + scriptFile.getName());
        } catch (Exception e) {
            System.err.println("[BedrockJS] Exception during script execution (" + scriptFile.getName() + "):");
            e.printStackTrace();
        }
    }

    public void tick() {
        if (this.systemWrapper != null) {
            this.systemWrapper.tick();
        }
    }
}
