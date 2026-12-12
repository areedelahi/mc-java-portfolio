package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class BedrockCustomCommandRegistryWrapper {
    
    private final MinecraftServer server;
    private final Map<String, List<String>> enums = new HashMap<>();

    public BedrockCustomCommandRegistryWrapper(MinecraftServer server) {
        this.server = server;
    }

    public static class CommandOriginWrapper {
        @HostAccess.Export public int type = 1;
        @HostAccess.Export public BedrockPlayerWrapper sourceEntity;

        public CommandOriginWrapper(net.minecraft.server.level.ServerPlayer p) {
            this.sourceEntity = p != null ? new BedrockPlayerWrapper(p) : null;
        }
    }

    @HostAccess.Export
    public void registerEnum(String name, Value values) {
        List<String> list = new ArrayList<>();
        if (values.hasArrayElements()) {
            for (int i = 0; i < values.getArraySize(); i++) {
                list.add(values.getArrayElement(i).asString());
            }
        }
        enums.put(name, list);
    }

    @HostAccess.Export
    public void registerCommand(Value commandDef, Value callback) {
        String originalName = commandDef.getMember("name").asString();
        String name = originalName;
        if (name.contains(":")) {
            name = name.split(":")[1];
        }

        CommandDispatcher<CommandSourceStack> dispatcher = server.getCommands().getDispatcher();

        List<Value> mand = new ArrayList<>();
        if (commandDef.hasMember("mandatoryParameters")) {
            Value arr = commandDef.getMember("mandatoryParameters");
            for (int i = 0; i < arr.getArraySize(); i++) mand.add(arr.getArrayElement(i));
        }

        List<Value> opt = new ArrayList<>();
        if (commandDef.hasMember("optionalParameters")) {
            Value arr = commandDef.getMember("optionalParameters");
            for (int i = 0; i < arr.getArraySize(); i++) opt.add(arr.getArrayElement(i));
        }

        List<Value> allParams = new ArrayList<>();
        allParams.addAll(mand);
        allParams.addAll(opt);

        final String finalName = name;
        com.mojang.brigadier.Command<CommandSourceStack> executeLogic = ctx -> {
            try {
                Map<String, Object> jsArgs = new HashMap<>();
                for (Value param : allParams) {
                    String pName = param.getMember("name").asString();
                    String pType = param.hasMember("type") ? String.valueOf(param.getMember("type")) : "String";
                    try {
                        if ("Location".equals(pType) || "BlockPosition".equals(pType) || pType.contains("Location") || pType.contains("BlockPosition")) {
                            Vec3 vec = Vec3Argument.getVec3(ctx, pName);
                            jsArgs.put(pName, new BedrockVector3Wrapper(vec.x, vec.y, vec.z));
                        } else {
                            String val = StringArgumentType.getString(ctx, pName);
                            jsArgs.put(pName, val);
                        }
                    } catch (Exception e) {
                    }
                }

                CommandOriginWrapper origin = null;
                if (ctx.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer p) {
                    origin = new CommandOriginWrapper(p);
                }

                if (callback.canExecute()) {
                    List<Object> cbArgs = new ArrayList<>();
                    cbArgs.add(origin);
                    for (Value param : allParams) {
                        String pName = param.getMember("name").asString();
                        cbArgs.add(jsArgs.get(pName));
                    }

                    net.bedrockapi.BedrockScriptManager.logVerbose("Executing custom command callback for: /" + finalName + " with args: " + jsArgs);
                    try {
                        callback.execute(cbArgs.toArray());
                    } catch (Exception e) {
                        System.err.println("[BedrockJS] ERROR executing command callback for " + finalName);
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                System.err.println("[BedrockJS] Unexpected error in command wrapper for " + finalName);
                e.printStackTrace();
            }
            return 1;
        };

        List<String> namesToRegister = new ArrayList<>();
        namesToRegister.add(name);
        if (commandDef.hasMember("aliases")) {
            Value aliasArr = commandDef.getMember("aliases");
            if (aliasArr.hasArrayElements()) {
                for (int a = 0; a < aliasArr.getArraySize(); a++) {
                    String alias = aliasArr.getArrayElement(a).asString();
                    if (alias.contains(":")) alias = alias.split(":")[1];
                    if (!namesToRegister.contains(alias)) namesToRegister.add(alias);
                }
            }
        }

        for (String cmdName : namesToRegister) {
            LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(cmdName);
            if (mand.isEmpty()) {
                root.executes(executeLogic);
            }

            com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> currentBuilder = null;

            for (int i = allParams.size() - 1; i >= 0; i--) {
                Value param = allParams.get(i);
                String pName = param.getMember("name").asString();
                String pType = param.hasMember("type") ? String.valueOf(param.getMember("type")) : "String";
                
                com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> argBuilder;
                if ("Location".equals(pType) || "BlockPosition".equals(pType) || pType.contains("Location") || pType.contains("BlockPosition")) {
                    RequiredArgumentBuilder<CommandSourceStack, net.minecraft.commands.arguments.coordinates.Coordinates> locArg = Commands.argument(pName, Vec3Argument.vec3());
                    if (i >= mand.size() - 1) {
                        locArg.executes(executeLogic);
                    }
                    argBuilder = locArg;
                } else {
                    RequiredArgumentBuilder<CommandSourceStack, String> strArg = Commands.argument(pName, i == allParams.size() - 1 ? StringArgumentType.greedyString() : StringArgumentType.word());
                    if (enums.containsKey(pName)) {
                        strArg.suggests((ctx, builder) -> {
                            for (String val : enums.get(pName)) {
                                builder.suggest(val);
                            }
                            return builder.buildFuture();
                        });
                    }
                    if (i >= mand.size() - 1) {
                        strArg.executes(executeLogic);
                    }
                    argBuilder = strArg;
                }

                if (currentBuilder != null) {
                    argBuilder.then(currentBuilder);
                }
                currentBuilder = argBuilder;
            }

            if (currentBuilder != null) {
                root.then(currentBuilder);
            }

            dispatcher.register(root);
        }
    }
}
