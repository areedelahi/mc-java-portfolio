package net.bedrockapi;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class AddonLoader {

    private static final String ADDONS_DIR = "addons";
    private static final String MANIFEST_FILE = "manifest.json";
    private final Gson gson = new Gson();
    
    // Supported modules
    private final List<String> supportedModules = List.of("@minecraft/server");

    public void loadAddons(BedrockScriptManager scriptManager) {
        File dir = new File(ADDONS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
            return;
        }

        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                loadFromDirectory(file, scriptManager);
            } else if (file.getName().endsWith(".mcpack") || file.getName().endsWith(".zip")) {
                loadFromZip(file, scriptManager);
            }
        }
    }

    private void loadFromDirectory(File dir, BedrockScriptManager scriptManager) {
        File manifest = new File(dir, MANIFEST_FILE);
        if (!manifest.exists()) return;

        try (FileReader reader = new FileReader(manifest)) {
            JsonObject json = gson.fromJson(reader, JsonObject.class);
            if (validateDependencies(json, dir.getName())) {
                String entryPoint = getEntryPoint(json);
                if (entryPoint != null) {
                    System.out.println("[BedrockJS] Addon '" + dir.getName() + "' passed dependency check. Entry point: " + entryPoint);
                    File scriptsDir = new File(dir, "scripts");
                    if (scriptsDir.exists() && scriptsDir.isDirectory()) {
                        generateMockModules(scriptsDir);
                        rewriteImportsInDirectory(scriptsDir);
                    }
                    Path scriptPath = dir.toPath().resolve(entryPoint);
                    if (Files.exists(scriptPath)) {
                        scriptManager.loadAndExecuteScript(scriptPath.toFile());
                    } else {
                        System.out.println("[BedrockJS] WARNING: Entry point script not found at " + scriptPath);
                    }
                } else {
                    System.out.println("[BedrockJS] WARNING: No script entry point found for addon '" + dir.getName() + "'");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void generateMockModules(File scriptsDir) {
        try {
            File bedrockServer = new File(scriptsDir, "bedrock_server.js");
            String mockContent = "export const world = globalThis.world;\n" +
                                 "export const system = globalThis.system;\n" +
                                 "export const EquipmentSlot = globalThis.JavaEquipmentSlot || { mainhand: 'mainhand', offhand: 'offhand', head: 'head', chest: 'chest', legs: 'legs', feet: 'feet' };\n" +
                                 "export const GameMode = globalThis.JavaGameMode || { survival: 'survival', creative: 'creative', adventure: 'adventure', spectator: 'spectator' };\n" +
                                 "export const DisplaySlotId = { sidebar: 'sidebar', list: 'list', belowName: 'belowName' };\n" +
                                 "export const Direction = { north: 'North', south: 'South', east: 'East', west: 'West', up: 'Up', down: 'Down' };\n" +
                                 "export const FluidType = { water: 'Water', lava: 'Lava' };\n" +
                                 "export const ItemLockMode = { none: 'none', slot: 'slot', inventory: 'inventory' };\n" +
                                 "export const EntityDamageCause = { entityAttack: 'entityAttack', fall: 'fall', fire: 'fire', lava: 'lava', drowning: 'drowning', blockExplosion: 'blockExplosion', entityExplosion: 'entityExplosion', void: 'void', suicide: 'suicide', magic: 'magic', wither: 'wither', starvation: 'starvation', custom: 'custom' };\n" +
                                 "export const CommandPermissionLevel = globalThis.JavaCommandPermissionLevel;\n" +
                                 "export const CustomCommandParamType = globalThis.JavaCustomCommandParamType;\n" +
                                 "export const CustomCommandStatus = globalThis.JavaCustomCommandStatus;\n" +
                                 "export const ItemStack = globalThis.JavaItemStackWrapper;\n" +
                                 "export const Player = class { static [Symbol.hasInstance](instance) { return instance != null && typeof instance.commandPermissionLevel === 'function'; } };\n" +
                                 "export const Entity = class { static [Symbol.hasInstance](instance) { return instance != null && typeof instance.typeId === 'function'; } };\n" +
                                 "export class Dimension { }\n" +
                                 "export class Container { }\n" +
                                 "export class Vector3 { }\n" +
                                 "export class Block { }\n" +
                                 "export class BlockPermutation { }\n";
            Files.writeString(bedrockServer.toPath(), mockContent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void rewriteImportsInDirectory(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.isDirectory()) {
                rewriteImportsInDirectory(file);
            } else if (file.getName().endsWith(".js")) {
                try {
                    String content = Files.readString(file.toPath());
                    content = content.replace("'@minecraft/server'", "'./bedrock_server.js'")
                                     .replace("\"@minecraft/server\"", "'./bedrock_server.js'");
                    Files.writeString(file.toPath(), content);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void loadFromZip(File zipFile, BedrockScriptManager scriptManager) {
        File extractDir = new File(zipFile.getParentFile(), ".extracted_" + zipFile.getName());
        if (!extractDir.exists()) extractDir.mkdirs();

        try (ZipFile zip = new ZipFile(zipFile)) {
            zip.stream().forEach(entry -> {
                try {
                    File outFile = new File(extractDir, entry.getName());
                    if (entry.isDirectory()) {
                        outFile.mkdirs();
                    } else {
                        outFile.getParentFile().mkdirs();
                        Files.copy(zip.getInputStream(entry), outFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            loadFromDirectory(extractDir, scriptManager);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean validateDependencies(JsonObject manifest, String addonName) {
        if (!manifest.has("dependencies")) return true;

        JsonArray dependencies = manifest.getAsJsonArray("dependencies");
        for (JsonElement element : dependencies) {
            JsonObject dep = element.getAsJsonObject();
            if (dep.has("module_name")) {
                String moduleName = dep.get("module_name").getAsString();
                if (!supportedModules.contains(moduleName)) {
                    System.out.println("[BedrockJS] WARNING: Blocked addon '" + addonName + "' because it requires unsupported module: " + moduleName);
                    return false;
                }
            }
        }
        return true;
    }

    private String getEntryPoint(JsonObject manifest) {
        if (!manifest.has("modules")) return null;
        
        JsonArray modules = manifest.getAsJsonArray("modules");
        for (JsonElement element : modules) {
            JsonObject module = element.getAsJsonObject();
            if (module.has("type") && module.get("type").getAsString().equals("script")) {
                return module.has("entry") ? module.get("entry").getAsString() : "scripts/main.js";
            }
        }
        return null;
    }
}
