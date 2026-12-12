package com.areedelahi.rictrictionsmp.autocrafter;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

import java.util.HashSet;
import java.util.Set;

public class AutoCrafterManager extends WorldSavedData {

    private static final String DATA_NAME = "rictrictionsmp_autocrafters";
    private final Set<BlockPos> autocrafters = new HashSet<>();

    public AutoCrafterManager(String name) {
        super(name);
    }

    public AutoCrafterManager() {
        super(DATA_NAME);
    }

    public static AutoCrafterManager get(World world) {
        MapStorage storage = world.getMapStorage();
        if (storage == null) return null;
        AutoCrafterManager instance = (AutoCrafterManager) storage.getOrLoadData(AutoCrafterManager.class, DATA_NAME);
        if (instance == null) {
            instance = new AutoCrafterManager();
            storage.setData(DATA_NAME, instance);
        }
        return instance;
    }

    public Set<BlockPos> getCrafters() {
        return autocrafters;
    }

    public void addCrafter(BlockPos pos) {
        if (autocrafters.add(pos)) {
            markDirty();
        }
    }

    public void removeCrafter(BlockPos pos) {
        if (autocrafters.remove(pos)) {
            markDirty();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        autocrafters.clear();
        NBTTagList list = nbt.getTagList("Crafters", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            autocrafters.add(NBTUtil.getPosFromTag(tag));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        NBTTagList list = new NBTTagList();
        for (BlockPos pos : autocrafters) {
            list.appendTag(NBTUtil.createPosTag(pos));
        }
        nbt.setTag("Crafters", list);
        return nbt;
    }
}
