<<<<<<< Updated upstream
package com.civ.keeperallay;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class KeeperAllayMod implements ModInitializer {

    public static final String MOD_ID = "keeperallay";

    @Override
    public void onInitialize() {

        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, damageSource, damageAmount) -> {
            if (entity.level().isClientSide()) return true;
            if (entity instanceof ServerPlayer player) {

                if (player.getY() < -64) {
                    player.getInventory().clearContent();
                    return true;
                }

                if (player.isInLava()) {
                    return true;
                }

                if (player.level().getGameRules().get(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY)) {
                    return true; 
                }

                boolean hasItems = false;
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                    if (!player.getInventory().getItem(i).isEmpty()) {
                        hasItems = true;
                        break;
                    }
                }
                if (!hasItems) {
                    return true; 
                }

                ServerLevel serverLevel = (ServerLevel) player.level();
                BlockPos safePos = findSafeSpawnLocation(serverLevel, player.blockPosition());

                Allay keeper = EntityType.ALLAY.create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
                if (keeper != null) {
                    keeper.setPos(safePos.getX() + 0.5, (double)safePos.getY(), safePos.getZ() + 0.5);
                    keeper.setYRot(0.0f);
                    keeper.setXRot(0.0f);
                    keeper.setCustomName(net.minecraft.network.chat.Component.literal(player.getName().getString() + "'s Keeper"));

                    keeper.setInvulnerable(true); 
                    keeper.setCanPickUpLoot(false); 
                    keeper.addTag("KeeperAllay");

                    KeeperDataManager dataManager = KeeperDataManager.getServerState(serverLevel);
                    KeeperDataManager.KeeperData data = new KeeperDataManager.KeeperData(safePos);

                    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                        ItemStack stack = player.getInventory().getItem(i);
                        if (!stack.isEmpty()) {
                            data.items.set(i, stack.copy());
                            player.getInventory().setItem(i, ItemStack.EMPTY);
                        }
                    }

                    dataManager.getKeepers().put(keeper.getUUID(), data);
                    dataManager.setDirty();

                    serverLevel.addFreshEntity(keeper);

                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§aYour Keeper Allay gathered your items at: " + safePos.toShortString()));
                }
            }
            return true;
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide() && entity instanceof Allay allay && allay.entityTags().contains("KeeperAllay")) {
                ServerLevel serverLevel = (ServerLevel) world;
                KeeperDataManager dataManager = KeeperDataManager.getServerState(serverLevel);
                KeeperDataManager.KeeperData data = dataManager.getKeepers().get(allay.getUUID());

                if (data != null && !data.isDeparting) {
                    boolean transferred = false;
                    for (int i = 0; i < data.items.size(); i++) {
                        ItemStack stack = data.items.get(i);
                        if (!stack.isEmpty()) {
                            if (player.getInventory().add(stack)) {
                                data.items.set(i, ItemStack.EMPTY);
                                transferred = true;
                            } else {
                                entity.spawnAtLocation(serverLevel, stack);
                                data.items.set(i, ItemStack.EMPTY);
                                transferred = true;
                            }
                        }
                    }

                    if (transferred) {
                        allay.playSound(SoundEvents.ALLAY_ITEM_TAKEN, 1.0f, 1.0f);
                        data.isDeparting = true;
                        data.departTicks = 0;
                        dataManager.setDirty();
                        return InteractionResult.SUCCESS;
                    }
                }
                return InteractionResult.FAIL; 
            }
            return InteractionResult.PASS;
        });

        ServerTickEvents.END_LEVEL_TICK.register(world -> {
            KeeperDataManager dataManager = KeeperDataManager.getServerState(world);
            Iterator<Map.Entry<UUID, KeeperDataManager.KeeperData>> it = dataManager.getKeepers().entrySet().iterator();
            boolean changed = false;

            while (it.hasNext()) {
                Map.Entry<UUID, KeeperDataManager.KeeperData> entry = it.next();
                KeeperDataManager.KeeperData data = entry.getValue();

                if (world.getEntity(entry.getKey()) instanceof Allay allay && allay.entityTags().contains("KeeperAllay")) {
                    if (data.isDeparting) {
                        data.departTicks++;
                        changed = true;
                        if (data.departTicks > 300) { 
                            allay.discard();
                            it.remove();
                        } else {

                            Vec3 currentDelta = allay.getDeltaMovement();
                            Vec3 targetDelta = new Vec3(0.25, 0.2, 0.25);
                            Vec3 smoothedDelta = currentDelta.lerp(targetDelta, 0.1);
                            allay.setDeltaMovement(smoothedDelta);

                            double horizDist = Math.sqrt(smoothedDelta.x * smoothedDelta.x + smoothedDelta.z * smoothedDelta.z);
                            allay.setYRot((float)(Mth.atan2(smoothedDelta.z, smoothedDelta.x) * (180D / Math.PI)) - 90.0F);
                            allay.setXRot((float)(-(Mth.atan2(smoothedDelta.y, horizDist) * (180D / Math.PI))));
                            allay.yBodyRot = allay.getYRot();
                            allay.yHeadRot = allay.getYRot();
                        }
                    } else if (data.originPos != null) {

                        if (world.getRandom().nextInt(120) == 0) {
                            float pitch = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * 0.2F + 1.0F;
                            allay.playSound(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 1.0f, pitch);
                        }

                        if (!allay.getMoveControl().hasWanted() || world.getRandom().nextInt(80) == 0) {

                            double angle = world.getRandom().nextDouble() * 2.0 * Math.PI;
                            double distance = world.getRandom().nextDouble() * 10.0; 
                            double targetX = data.originPos.getX() + 0.5 + Math.cos(angle) * distance;
                            double targetZ = data.originPos.getZ() + 0.5 + Math.sin(angle) * distance;

                            double targetY = data.originPos.getY() + 3.0 + (world.getRandom().nextDouble() * 2.0);

                            allay.getMoveControl().setWantedPosition(targetX, targetY, targetZ, 0.4);
                        }
                    }
                }
            }
            if (changed) {
                dataManager.setDirty();
            }
        });

        System.out.println("Keeper Allay mod initialized (Server-Side Only Version)!");
    }

    private static BlockPos findSafeSpawnLocation(net.minecraft.world.level.Level level, BlockPos pos) {

        for (int y = pos.getY(); y < pos.getY() + 30; y++) {
            BlockPos check = new BlockPos(pos.getX(), y, pos.getZ());
            if (level.getBlockState(check).isAir() && level.getBlockState(check.above()).isAir()) {

                return check.above(2);
            }
        }
        return pos.above(3); 
    }
}
=======
package com.civ.keeperallay;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class KeeperAllayMod implements ModInitializer {

    public static final String MOD_ID = "keeperallay";

    @Override
    public void onInitialize() {

        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, damageSource, damageAmount) -> {
            if (entity.level().isClientSide()) return true;
            if (entity instanceof ServerPlayer player) {

                if (player.getY() < -64) {
                    player.getInventory().clearContent();
                    return true;
                }

                if (player.isInLava()) {
                    return true;
                }

                if (player.level().getGameRules().get(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY)) {
                    return true; 
                }

                boolean hasItems = false;
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                    if (!player.getInventory().getItem(i).isEmpty()) {
                        hasItems = true;
                        break;
                    }
                }
                if (!hasItems) {
                    return true; 
                }

                ServerLevel serverLevel = (ServerLevel) player.level();
                BlockPos safePos = findSafeSpawnLocation(serverLevel, player.blockPosition());

                Allay keeper = EntityType.ALLAY.create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
                if (keeper != null) {
                    keeper.setPos(safePos.getX() + 0.5, (double)safePos.getY(), safePos.getZ() + 0.5);
                    keeper.setYRot(0.0f);
                    keeper.setXRot(0.0f);
                    keeper.setCustomName(net.minecraft.network.chat.Component.literal(player.getName().getString() + "'s Keeper"));

                    keeper.setInvulnerable(true); 
                    keeper.setCanPickUpLoot(false); 
                    keeper.addTag("KeeperAllay");

                    KeeperDataManager dataManager = KeeperDataManager.getServerState(serverLevel);
                    KeeperDataManager.KeeperData data = new KeeperDataManager.KeeperData(safePos);

                    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                        ItemStack stack = player.getInventory().getItem(i);
                        if (!stack.isEmpty()) {
                            data.items.set(i, stack.copy());
                            player.getInventory().setItem(i, ItemStack.EMPTY);
                        }
                    }

                    dataManager.getKeepers().put(keeper.getUUID(), data);
                    dataManager.setDirty();

                    serverLevel.addFreshEntity(keeper);

                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§aYour Keeper Allay gathered your items at: " + safePos.toShortString()));
                }
            }
            return true;
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide() && entity instanceof Allay allay && allay.getTags().contains("KeeperAllay")) {
                ServerLevel serverLevel = (ServerLevel) world;
                KeeperDataManager dataManager = KeeperDataManager.getServerState(serverLevel);
                KeeperDataManager.KeeperData data = dataManager.getKeepers().get(allay.getUUID());

                if (data != null && !data.isDeparting) {
                    boolean transferred = false;
                    for (int i = 0; i < data.items.size(); i++) {
                        ItemStack stack = data.items.get(i);
                        if (!stack.isEmpty()) {
                            if (player.getInventory().add(stack)) {
                                data.items.set(i, ItemStack.EMPTY);
                                transferred = true;
                            } else {
                                entity.spawnAtLocation(serverLevel, stack);
                                data.items.set(i, ItemStack.EMPTY);
                                transferred = true;
                            }
                        }
                    }

                    if (transferred) {
                        allay.playSound(SoundEvents.ALLAY_ITEM_TAKEN, 1.0f, 1.0f);
                        data.isDeparting = true;
                        data.departTicks = 0;
                        dataManager.setDirty();
                        return InteractionResult.SUCCESS;
                    }
                }
                return InteractionResult.FAIL; 
            }
            return InteractionResult.PASS;
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            KeeperDataManager dataManager = KeeperDataManager.getServerState(world);
            Iterator<Map.Entry<UUID, KeeperDataManager.KeeperData>> it = dataManager.getKeepers().entrySet().iterator();
            boolean changed = false;

            while (it.hasNext()) {
                Map.Entry<UUID, KeeperDataManager.KeeperData> entry = it.next();
                KeeperDataManager.KeeperData data = entry.getValue();

                if (world.getEntity(entry.getKey()) instanceof Allay allay && allay.getTags().contains("KeeperAllay")) {
                    if (data.isDeparting) {
                        data.departTicks++;
                        changed = true;
                        if (data.departTicks > 300) { 
                            allay.discard();
                            it.remove();
                        } else {

                            Vec3 currentDelta = allay.getDeltaMovement();
                            Vec3 targetDelta = new Vec3(0.25, 0.2, 0.25);
                            Vec3 smoothedDelta = currentDelta.lerp(targetDelta, 0.1);
                            allay.setDeltaMovement(smoothedDelta);

                            double horizDist = Math.sqrt(smoothedDelta.x * smoothedDelta.x + smoothedDelta.z * smoothedDelta.z);
                            allay.setYRot((float)(Mth.atan2(smoothedDelta.z, smoothedDelta.x) * (180D / Math.PI)) - 90.0F);
                            allay.setXRot((float)(-(Mth.atan2(smoothedDelta.y, horizDist) * (180D / Math.PI))));
                            allay.yBodyRot = allay.getYRot();
                            allay.yHeadRot = allay.getYRot();
                        }
                    } else if (data.originPos != null) {

                        if (world.random.nextInt(120) == 0) {
                            float pitch = (world.random.nextFloat() - world.random.nextFloat()) * 0.2F + 1.0F;
                            allay.playSound(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 1.0f, pitch);
                        }

                        if (!allay.getMoveControl().hasWanted() || world.random.nextInt(80) == 0) {

                            double angle = world.random.nextDouble() * 2.0 * Math.PI;
                            double distance = world.random.nextDouble() * 10.0; 
                            double targetX = data.originPos.getX() + 0.5 + Math.cos(angle) * distance;
                            double targetZ = data.originPos.getZ() + 0.5 + Math.sin(angle) * distance;

                            double targetY = data.originPos.getY() + 3.0 + (world.random.nextDouble() * 2.0);

                            allay.getMoveControl().setWantedPosition(targetX, targetY, targetZ, 0.4);
                        }
                    }
                }
            }
            if (changed) {
                dataManager.setDirty();
            }
        });

        System.out.println("Keeper Allay mod initialized (Server-Side Only Version)!");
    }

    private static BlockPos findSafeSpawnLocation(net.minecraft.world.level.Level level, BlockPos pos) {

        for (int y = pos.getY(); y < pos.getY() + 30; y++) {
            BlockPos check = new BlockPos(pos.getX(), y, pos.getZ());
            if (level.getBlockState(check).isAir() && level.getBlockState(check.above()).isAir()) {

                return check.above(2);
            }
        }
        return pos.above(3); 
    }
}
>>>>>>> Stashed changes
