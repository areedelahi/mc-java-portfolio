package com.areedelahi.rictrictionsmp.autocrafter;

import com.areedelahi.rictrictionsmp.util.ItemUtil;
import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

public class AutoCrafterLogic {

    @CapabilityInject(IItemHandler.class)
    public static Capability<IItemHandler> ITEM_HANDLER_CAPABILITY = null;

    public static void process(World world, BlockPos pos, TileEntityDispenser dispenser, String lockedId) {
        if (dispenser == null || lockedId == null || lockedId.isEmpty()) return;

        String baseId = lockedId;
        int targetMeta = 0;
        int lastColon = lockedId.lastIndexOf(':');
        if (lastColon > 0) {
            String metaStr = lockedId.substring(lastColon + 1);
            try {
                targetMeta = Integer.parseInt(metaStr);
                baseId = lockedId.substring(0, lastColon);
            } catch (NumberFormatException e) {
                // Not a metadata suffix, keep defaults
            }
        }

        List<IRecipe> possibleRecipes = new ArrayList<>();
        for (IRecipe recipe : CraftingManager.REGISTRY) {
            ItemStack out = recipe.getRecipeOutput();
            if (out.isEmpty()) continue;
            
            ResourceLocation reg = out.getItem().getRegistryName();
            if (reg != null && reg.toString().equalsIgnoreCase(baseId)) {
                if (out.getMetadata() == targetMeta || out.getMetadata() == OreDictionary.WILDCARD_VALUE) {
                    possibleRecipes.add(recipe);
                }
            }
        }

        IRecipe matchedRecipe = null;
        ItemStack craftResult = ItemStack.EMPTY;
        int[] consumedFromSlot = null;
        List<ItemStack> remaindersToAdd = new ArrayList<>();

        for (IRecipe recipe : CraftingManager.REGISTRY) {
            NonNullList<Ingredient> ingredients = recipe.getIngredients();
            if (ingredients.isEmpty()) continue;

            ItemStack[] simulated = new ItemStack[9];
            for (int i = 0; i < 9; i++) {
                simulated[i] = dispenser.getStackInSlot(i).copy();
            }

            int[] currentConsumed = new int[ingredients.size()];
            for (int i = 0; i < currentConsumed.length; i++) currentConsumed[i] = -1;

            NonNullList<ItemStack> fakeGrid = NonNullList.withSize(9, ItemStack.EMPTY);
            boolean allSatisfied = true;

            for (int i = 0; i < ingredients.size(); i++) {
                Ingredient ing = ingredients.get(i);
                if (ing == null || ing == Ingredient.EMPTY) continue;

                boolean found = false;
                for (int s = 0; s < 9; s++) {
                    if (!simulated[s].isEmpty() && ing.apply(simulated[s])) {
                        ItemStack consumed = simulated[s].copy();
                        consumed.setCount(1);
                        if (i < 9) {
                            fakeGrid.set(i, consumed);
                        }
                        simulated[s].shrink(1);
                        currentConsumed[i] = s;
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    allSatisfied = false;
                    break;
                }
            }

            if (allSatisfied) {
                CraftingInventoryAutoCrafter fakeInv = new CraftingInventoryAutoCrafter(fakeGrid);
                ItemStack result = recipe.getCraftingResult(fakeInv);

                if (!result.isEmpty()) {
                    ResourceLocation reg = result.getItem().getRegistryName();
                    if (reg != null && reg.toString().equalsIgnoreCase(baseId)) {
                        if (result.getMetadata() == targetMeta || result.getMetadata() == OreDictionary.WILDCARD_VALUE) {
                            matchedRecipe = recipe;
                            craftResult = result.copy();
                            consumedFromSlot = currentConsumed;
                            remaindersToAdd.addAll(recipe.getRemainingItems(fakeInv));
                            break;
                        }
                    }
                }
            }
        }

        if (matchedRecipe == null) {
            NonNullList<ItemStack> fullGrid = NonNullList.withSize(9, ItemStack.EMPTY);
            for (int i = 0; i < 9; i++) {
                ItemStack inSlot = dispenser.getStackInSlot(i);
                if (!inSlot.isEmpty()) {
                    ItemStack single = inSlot.copy();
                    single.setCount(1);
                    fullGrid.set(i, single);
                }
            }
            CraftingInventoryAutoCrafter fullInv = new CraftingInventoryAutoCrafter(fullGrid);

            for (IRecipe recipe : CraftingManager.REGISTRY) {
                if (recipe.getIngredients().isEmpty() || recipe.isDynamic()) {
                    if (recipe.matches(fullInv, world)) {
                        ItemStack result = recipe.getCraftingResult(fullInv);
                        if (!result.isEmpty()) {
                            ResourceLocation reg = result.getItem().getRegistryName();
                            if (reg != null && reg.toString().equalsIgnoreCase(baseId)) {
                                if (result.getMetadata() == targetMeta || result.getMetadata() == OreDictionary.WILDCARD_VALUE) {
                                    matchedRecipe = recipe;
                                    craftResult = result.copy();
                                    
                                    List<Integer> consumedList = new ArrayList<>();
                                    for (int i = 0; i < 9; i++) {
                                        if (!fullGrid.get(i).isEmpty()) {
                                            consumedList.add(i);
                                        }
                                    }
                                    consumedFromSlot = new int[consumedList.size()];
                                    for (int i = 0; i < consumedList.size(); i++) {
                                        consumedFromSlot[i] = consumedList.get(i);
                                    }
                                    remaindersToAdd.addAll(recipe.getRemainingItems(fullInv));
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }

        if (matchedRecipe == null || craftResult.isEmpty()) {
            return;
        }

        if (ejectResult(world, pos, craftResult)) {
            for (int i = 0; i < consumedFromSlot.length; i++) {
                int slot = consumedFromSlot[i];
                if (slot != -1) {
                    ItemStack originalStack = dispenser.getStackInSlot(slot);
                    ItemStack containerItem = net.minecraftforge.common.ForgeHooks.getContainerItem(originalStack);
                    
                    originalStack.shrink(1);
                    if (originalStack.getCount() <= 0) {
                        dispenser.setInventorySlotContents(slot, ItemStack.EMPTY);
                    }

                    if (!containerItem.isEmpty()) {
                        if (!ejectResult(world, pos, containerItem.copy())) {
                            spawnItem(world, pos.up(), containerItem.copy());
                        }
                    }
                }
            }

            // add remaining items from dynamic recipe (e.g. buckets)
            for (ItemStack rem : remaindersToAdd) {
                if (rem != null && !rem.isEmpty()) {
                    if (!ejectResult(world, pos, rem.copy())) {
                        spawnItem(world, pos.up(), rem.copy());
                    }
                }
            }

            dispenser.markDirty();
        }
    }

    private static boolean ejectResult(World world, BlockPos pos, ItemStack result) {
        EnumFacing facing = world.getBlockState(pos).getValue(BlockDispenser.FACING);
        BlockPos targetPos = pos.offset(facing);
        TileEntity targetTE = world.getTileEntity(targetPos);

        if (targetTE != null && targetTE.hasCapability(ITEM_HANDLER_CAPABILITY, facing.getOpposite())) {
            IItemHandler handler = targetTE.getCapability(ITEM_HANDLER_CAPABILITY, facing.getOpposite());
            if (handler != null) {
                ItemStack remainder = ItemHandlerHelper.insertItemStacked(handler, result.copy(), false);
                if (remainder.isEmpty()) {
                    return true;
                } else if (remainder.getCount() < result.getCount()) {
                    spawnItem(world, targetPos, remainder);
                    return true; 
                }
                return false; 
            }
        }

        spawnItem(world, targetPos, result);
        return true;
    }

    private static void spawnItem(World world, BlockPos pos, ItemStack stack) {
        EntityItem entity = new EntityItem(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy());
        entity.motionX = 0;
        entity.motionY = 0;
        entity.motionZ = 0;
        world.spawnEntity(entity);
    }
}
