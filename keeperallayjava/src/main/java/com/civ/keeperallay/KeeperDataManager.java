package com.civ.keeperallay;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.util.datafix.DataFixTypes;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.minecraft.resources.Identifier;

public class KeeperDataManager extends SavedData {

    public static class KeeperData {
        public NonNullList<ItemStack> items;
        public BlockPos originPos;
        public boolean isDeparting;
        public int departTicks;

        public KeeperData(NonNullList<ItemStack> items, BlockPos originPos, boolean isDeparting, int departTicks) {
            this.items = items;
            this.originPos = originPos;
            this.isDeparting = isDeparting;
            this.departTicks = departTicks;
        }

        public KeeperData(BlockPos pos) {
            this.items = NonNullList.withSize(54, ItemStack.EMPTY);
            this.originPos = pos;
            this.isDeparting = false;
            this.departTicks = 0;
        }

        public static final Codec<KeeperData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ItemStack.OPTIONAL_CODEC.listOf().fieldOf("items").forGetter(d -> d.items),
                BlockPos.CODEC.optionalFieldOf("originPos").forGetter(d -> Optional.ofNullable(d.originPos)),
                Codec.BOOL.fieldOf("isDeparting").orElse(false).forGetter(d -> d.isDeparting),
                Codec.INT.fieldOf("departTicks").orElse(0).forGetter(d -> d.departTicks)
        ).apply(instance, (itemsList, originPosOpt, isDeparting, departTicks) -> {
            NonNullList<ItemStack> items = NonNullList.withSize(54, ItemStack.EMPTY);
            for (int i = 0; i < Math.min(54, itemsList.size()); i++) {
                items.set(i, itemsList.get(i));
            }
            return new KeeperData(items, originPosOpt.orElse(null), isDeparting, departTicks);
        }));
    }

    private final Map<UUID, KeeperData> keepers;

    public KeeperDataManager(Map<UUID, KeeperData> keepers) {
        this.keepers = new HashMap<>(keepers);
    }

    public KeeperDataManager() {
        this.keepers = new HashMap<>();
    }

    public Map<UUID, KeeperData> getKeepers() {
        return keepers;
    }

    public static final Codec<KeeperDataManager> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, KeeperData.CODEC).fieldOf("keepers").forGetter(KeeperDataManager::getKeepers)
    ).apply(instance, KeeperDataManager::new));

    public static final SavedDataType<KeeperDataManager> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("keeperallay", "keeper_allay_data"),
            KeeperDataManager::new,
            CODEC,
            DataFixTypes.SAVED_DATA_MAP_DATA 
    );

    public static KeeperDataManager getServerState(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }
}
