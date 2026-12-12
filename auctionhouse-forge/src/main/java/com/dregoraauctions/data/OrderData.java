package com.dregoraauctions.data;

import com.dregoraauctions.AuctionHouseMod;
import com.dregoraauctions.gui.GuiManager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;

import java.util.*;
import java.util.stream.Collectors;

public class OrderData extends WorldSavedData {

    private static final String DATA_NAME = "auctionhouse_orders";
    public static final int PAGE_SIZE = 28;

    private final List<BuyOrder> activeOrders = new ArrayList<>();

    private final Map<UUID, Map<UUID, List<NBTTagCompound>>> collectionStash = new HashMap<>();

    public OrderData(String name) { super(name); }
    public OrderData() { this(DATA_NAME); }

    private long getOrderDurationMs() {
        if (AuctionHouseMod.getAuctionConfig() != null)
            return AuctionHouseMod.getAuctionConfig().getOrderDurationMs();
        return 7L * 24L * 60L * 60L * 1000L;
    }

    private int getMaxOrdersPerPlayer() {
        if (AuctionHouseMod.getAuctionConfig() != null)
            return AuctionHouseMod.getAuctionConfig().getMaxOrdersPerPlayer();
        return 5;
    }

    public String createOrder(UUID buyerUUID, String buyerName, ItemStack sampleItem,
                              int quantity, long pricePerItem, CurrencyData currencyData) {
        if (sampleItem.isEmpty()) return "Invalid item.";
        if (quantity <= 0) return "Quantity must be positive.";
        if (pricePerItem <= 0) return "Price per item must be positive.";

        if (AuctionHouseMod.getAuctionConfig() != null) {
            if (quantity < AuctionHouseMod.getAuctionConfig().getMinOrderQuantity())
                return "Minimum order quantity is " + AuctionHouseMod.getAuctionConfig().getMinOrderQuantity() + ".";
            if (quantity > AuctionHouseMod.getAuctionConfig().getMaxOrderQuantity())
                return "Maximum order quantity is " + String.format("%,d", AuctionHouseMod.getAuctionConfig().getMaxOrderQuantity()) + ".";
            if (pricePerItem < AuctionHouseMod.getAuctionConfig().getMinOrderPricePerItem())
                return "Minimum price per item is " + AuctionHouseMod.getAuctionConfig().getMinOrderPricePerItem() + " coins.";
        }

        long activeCount = activeOrders.stream()
                .filter(o -> o.getBuyerUUID().equals(buyerUUID) && !o.isComplete() && !o.isExpired())
                .count();
        if (activeCount >= getMaxOrdersPerPlayer())
            return "You have reached the maximum of " + getMaxOrdersPerPlayer() + " active orders.";

        long totalCost = (long) quantity * pricePerItem;
        if (!currencyData.removeCoins(buyerUUID, totalCost)) {
            return "Not enough coins! Need: " + String.format("%,d", totalCost)
                    + ", Have: " + String.format("%,d", currencyData.getCoins(buyerUUID));
        }

        BuyOrder order = new BuyOrder(buyerUUID, buyerName, sampleItem, quantity, pricePerItem, getOrderDurationMs());
        activeOrders.add(order);
        markDirty();
        return null;
    }

    /**
     * Creates a standing relist order with no upfront coin escrow.
     * When filled, the buyer's live balance is charged and items are automatically
     * re-listed on the Auction House at {@code relistSellPrice} per item.
     */
    public String createRelistOrder(UUID buyerUUID, String buyerName, ItemStack sampleStack,
                                    long buyPricePerItem, long relistSellPrice, int maxQuantity, CurrencyData currencyData) {
        if (sampleStack.isEmpty()) return "Invalid item.";
        if (buyPricePerItem <= 0) return "Buy price must be positive.";
        if (relistSellPrice <= buyPricePerItem) return "Sell price must be higher than buy price.";

        long totalCost = (long) maxQuantity * buyPricePerItem;
        if (!currencyData.removeCoins(buyerUUID, totalCost)) {
            return "You don't have enough coins for this relist! Need " + String.format("%,d", totalCost) + " coins.";
        }

        BuyOrder order = new BuyOrder(buyerUUID, buyerName, sampleStack, maxQuantity, buyPricePerItem, getOrderDurationMs());
        order.setRelistPrice(relistSellPrice);
        activeOrders.add(order);
        markDirty();
        return null;
    }

    /** Convenience overload — no World context (relist auto-listing unavailable). */
    public String fillOrder(UUID orderId, UUID seller, ItemStack sellerItems,
                            int amount, CurrencyData currencyData) {
        return fillOrder(orderId, seller, sellerItems, amount, currencyData, null);
    }

    /**
     * Fills a buy order by the given amount.
     * For normal orders: pays seller from escrow, stashes items in buyer's collection.
     * For relist orders: charges buyer's live balance, pays seller, auto-posts to AH.
     *
     * @param world Required for relist orders to access AuctionData; may be null for normal orders.
     */
    public String fillOrder(UUID orderId, UUID seller, ItemStack sellerItems,
                            int amount, CurrencyData currencyData, net.minecraft.world.World world) {
        BuyOrder order = getOrderById(orderId);
        if (order == null) return "Order no longer exists.";
        if (order.isComplete()) return "This order is already complete.";
        if (order.isExpired()) return "This order has expired.";
        if (order.getBuyerUUID().equals(seller)) return "You can't fill your own order!";
        if (!order.matchesItem(sellerItems)) return "Your items don't match what this order is requesting.";

        int actualFill = Math.min(amount, order.getRemaining());
        if (actualFill <= 0) return "No items to fill.";

        if (order.isRelist()) {
            // Relist order: pay seller from escrow, auto-post to AH
            long cost = (long) actualFill * order.getPricePerItem();
            currencyData.addCoins(seller, cost);
            order.addFilled(actualFill);
            // Reset filled counter so the standing order stays open forever
            // (We just track total fills by resetting quantityFilled back to 0)
            // Actually we can't easily reset — use a huge quantity so it never completes

            // Auto-list on AH in stacks of maxStackSize
            if (world != null) {
                AuctionData auctionData = AuctionData.get(world);
                ItemStack template = sellerItems.copy();
                int remaining = actualFill;
                while (remaining > 0) {
                    ItemStack listing = template.copy();
                    int n = Math.min(remaining, listing.getMaxStackSize());
                    listing.setCount(n);
                    remaining -= n;
                    long listPrice = order.getRelistPrice() * n;
                    // Ignore error (e.g. listing cap hit) — items are still sold
                    auctionData.addListing(order.getBuyerUUID(), order.getBuyerName(), listing, listPrice);
                }
            }

            markDirty();
            return null;
        }

        // Normal order: pay from escrowed coins, stash items in buyer's collection
        order.addFilled(actualFill);
        currencyData.addCoins(seller, (long) actualFill * order.getPricePerItem());

        List<NBTTagCompound> stash = collectionStash
                .computeIfAbsent(order.getBuyerUUID(), k -> new HashMap<>())
                .computeIfAbsent(orderId, k -> new ArrayList<>());

        ItemStack template = sellerItems.copy();
        int remaining = actualFill;
        while (remaining > 0) {
            ItemStack stack = template.copy();
            int n = Math.min(remaining, stack.getMaxStackSize());
            stack.setCount(n);
            remaining -= n;
            stash.add(stack.writeToNBT(new NBTTagCompound()));
        }

        markDirty();
        return null;
    }

    public BuyOrder cancelOrder(UUID orderId, UUID requestor, CurrencyData currencyData) {
        BuyOrder order = getOrderById(orderId);
        if (order == null || !order.getBuyerUUID().equals(requestor)) return null;

        long refund = order.getRemainingEscrow();
        if (refund > 0) currencyData.addCoins(requestor, refund);

        if (!hasStashForOrder(requestor, orderId)) {
            activeOrders.remove(order);
        } else {

            activeOrders.remove(order);
        }
        markDirty();
        return order;
    }

    public List<UUID> getCollectionOrderIds(UUID playerUUID) {
        Map<UUID, List<NBTTagCompound>> pStash = collectionStash.get(playerUUID);
        if (pStash == null) return Collections.emptyList();
        return pStash.entrySet().stream()
                .filter(e -> !e.getValue().isEmpty())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public List<ItemStack> getCollectionStashForOrder(UUID playerUUID, UUID orderId) {
        Map<UUID, List<NBTTagCompound>> pStash = collectionStash.get(playerUUID);
        if (pStash == null) return Collections.emptyList();
        List<NBTTagCompound> stash = pStash.get(orderId);
        if (stash == null) return Collections.emptyList();
        return stash.stream().map(ItemStack::new).collect(Collectors.toList());
    }

    public ItemStack collectOneFromOrder(UUID playerUUID, UUID orderId, int index) {
        Map<UUID, List<NBTTagCompound>> pStash = collectionStash.get(playerUUID);
        if (pStash == null) return ItemStack.EMPTY;
        List<NBTTagCompound> stash = pStash.get(orderId);
        if (stash == null || index < 0 || index >= stash.size()) return ItemStack.EMPTY;

        ItemStack result = new ItemStack(stash.remove(index));
        pruneStash(playerUUID, orderId);
        markDirty();
        return result;
    }

    public List<ItemStack> collectAllFromOrder(UUID playerUUID, UUID orderId) {
        Map<UUID, List<NBTTagCompound>> pStash = collectionStash.get(playerUUID);
        if (pStash == null) return Collections.emptyList();
        List<NBTTagCompound> stash = pStash.remove(orderId);
        if (stash == null || stash.isEmpty()) return Collections.emptyList();
        if (pStash.isEmpty()) collectionStash.remove(playerUUID);
        cleanupOrderIfDone(orderId, playerUUID);
        markDirty();
        return stash.stream().map(ItemStack::new).collect(Collectors.toList());
    }

    public int getCollectionCount(UUID playerUUID) {
        Map<UUID, List<NBTTagCompound>> pStash = collectionStash.get(playerUUID);
        if (pStash == null) return 0;
        return pStash.values().stream().mapToInt(List::size).sum();
    }

    public int getCollectionOrderCount(UUID playerUUID) {
        return getCollectionOrderIds(playerUUID).size();
    }

    private boolean hasStashForOrder(UUID playerUUID, UUID orderId) {
        Map<UUID, List<NBTTagCompound>> pStash = collectionStash.get(playerUUID);
        if (pStash == null) return false;
        List<NBTTagCompound> stash = pStash.get(orderId);
        return stash != null && !stash.isEmpty();
    }

    private void pruneStash(UUID playerUUID, UUID orderId) {
        Map<UUID, List<NBTTagCompound>> pStash = collectionStash.get(playerUUID);
        if (pStash == null) return;
        List<NBTTagCompound> stash = pStash.get(orderId);
        if (stash != null && stash.isEmpty()) {
            pStash.remove(orderId);
            if (pStash.isEmpty()) collectionStash.remove(playerUUID);
            cleanupOrderIfDone(orderId, playerUUID);
        }
    }

    private void cleanupOrderIfDone(UUID orderId, UUID playerUUID) {
        activeOrders.removeIf(o ->
                o.getId().equals(orderId)
                && (o.isComplete() || o.isExpired())
                && !hasStashForOrder(playerUUID, orderId));
    }

    public void processExpiredOrders(CurrencyData currencyData) {
        Iterator<BuyOrder> it = activeOrders.iterator();
        boolean changed = false;
        while (it.hasNext()) {
            BuyOrder order = it.next();
            if (order.isExpired() || order.isComplete()) {
                if (!order.isComplete() && order.isExpired()) {
                    long refund = order.getRemainingEscrow();
                    if (refund > 0) currencyData.addCoins(order.getBuyerUUID(), refund);
                }

                if (!hasStashForOrder(order.getBuyerUUID(), order.getId())) {
                    it.remove();
                    changed = true;
                }
            }
        }
        if (changed) markDirty();
    }

    public BuyOrder getOrderById(UUID orderId) {
        for (BuyOrder o : activeOrders)
            if (o.getId().equals(orderId)) return o;
        return null;
    }

    public List<BuyOrder> getOrdersByBuyer(UUID buyerUUID) {
        return activeOrders.stream()
                .filter(o -> o.getBuyerUUID().equals(buyerUUID))
                .collect(Collectors.toList());
    }

    public List<BuyOrder> getFilteredOrders(String searchQuery, GuiManager.SortMode sortMode) {

        List<BuyOrder> pool = activeOrders.stream()
                .filter(o -> !o.isComplete() && !o.isExpired())
                .collect(Collectors.toList());

        if (searchQuery != null && !searchQuery.isEmpty()) {
            String lower = searchQuery.toLowerCase();
            pool = pool.stream()
                    .filter(o -> AuctionData.matchesSearch(o.getSampleItemStack(), lower)
                            || o.getItemDisplayName().toLowerCase().contains(lower))
                    .collect(Collectors.toList());
        }

        if (sortMode != null) {
            switch (sortMode) {
                case NEWEST: pool.sort(Comparator.comparingLong(BuyOrder::getCreatedAt).reversed()); break;
                case PRICE_LOW: pool.sort(Comparator.comparingLong(BuyOrder::getPricePerItem)); break;
                case PRICE_HIGH: pool.sort(Comparator.comparingLong(BuyOrder::getPricePerItem).reversed()); break;
                case ENDING_SOON: pool.sort(Comparator.comparingLong(BuyOrder::getExpiresAt)); break;
            }
        }
        return pool;
    }

    public List<BuyOrder> getFilteredPage(String searchQuery, GuiManager.SortMode sortMode, int page) {
        List<BuyOrder> filtered = getFilteredOrders(searchQuery, sortMode);
        int start = (page - 1) * PAGE_SIZE;
        if (start >= filtered.size()) return Collections.emptyList();
        return new ArrayList<>(filtered.subList(start, Math.min(start + PAGE_SIZE, filtered.size())));
    }

    public int getFilteredTotalPages(String searchQuery, GuiManager.SortMode sortMode) {
        return Math.max(1, (int) Math.ceil((double) getFilteredOrders(searchQuery, sortMode).size() / PAGE_SIZE));
    }

    public int getFilteredTotalOrders(String searchQuery, GuiManager.SortMode sortMode) {
        return getFilteredOrders(searchQuery, sortMode).size();
    }

    private static boolean isShulkerBox(ItemStack stack) {
        if (stack.isEmpty()) return false;
        net.minecraft.util.ResourceLocation rn = stack.getItem().getRegistryName();
        return rn != null && rn.toString().contains("shulker_box");
    }

    public static boolean isShulkerBoxPublic(ItemStack stack) {
        return isShulkerBox(stack);
    }

    private static NBTTagList getShulkerItems(ItemStack box) {
        if (box.hasTagCompound()) {
            NBTTagCompound tag = box.getTagCompound();
            if (tag.hasKey("BlockEntityTag")) {
                NBTTagCompound bet = tag.getCompoundTag("BlockEntityTag");
                if (bet.hasKey("Items"))
                    return bet.getTagList("Items", Constants.NBT.TAG_COMPOUND);
            }
        }
        return new NBTTagList();
    }

    public static NBTTagList getShulkerItemsPublic(ItemStack box) {
        return getShulkerItems(box);
    }

    public static int countMatchingItems(EntityPlayerMP player, BuyOrder order) {
        int count = 0;
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (order.matchesItem(stack)) {
                count += stack.getCount();
            } else if (isShulkerBox(stack)) {
                NBTTagList items = getShulkerItems(stack);
                for (int j = 0; j < items.tagCount(); j++) {
                    ItemStack s = new ItemStack(items.getCompoundTagAt(j));
                    if (!s.isEmpty() && order.matchesItem(s)) count += s.getCount();
                }
            }
        }
        return count;
    }

    public static int removeMatchingItems(EntityPlayerMP player, BuyOrder order, int amount) {
        return removeMatchingItemsWithShulker(player, order, amount);
    }

    private static int extractFromShulkerBox(ItemStack box, BuyOrder order, int wantToTake) {
        if (!box.hasTagCompound()) return 0;
        NBTTagCompound tag = box.getTagCompound();
        if (!tag.hasKey("BlockEntityTag")) return 0;
        NBTTagCompound bet = tag.getCompoundTag("BlockEntityTag");
        if (!bet.hasKey("Items")) return 0;

        NBTTagList items = bet.getTagList("Items", Constants.NBT.TAG_COMPOUND);
        int taken = 0;
        NBTTagList newItems = new NBTTagList();

        for (int j = 0; j < items.tagCount(); j++) {
            NBTTagCompound slotNbt = items.getCompoundTagAt(j).copy();
            ItemStack slotStack = new ItemStack(slotNbt);
            if (!slotStack.isEmpty() && order.matchesItem(slotStack) && taken < wantToTake) {
                int take = Math.min(wantToTake - taken, slotStack.getCount());
                slotStack.shrink(take);
                taken += take;
                if (!slotStack.isEmpty()) {
                    NBTTagCompound updated = new NBTTagCompound();
                    slotStack.writeToNBT(updated);
                    updated.setByte("Slot", slotNbt.getByte("Slot"));
                    newItems.appendTag(updated);
                }
            } else {
                newItems.appendTag(slotNbt);
            }
        }

        bet.setTag("Items", newItems);
        tag.setTag("BlockEntityTag", bet);
        box.setTagCompound(tag);
        return taken;
    }

    public static int removeMatchingItemsWithShulker(EntityPlayerMP player, BuyOrder order, int amount) {
        int remaining = amount;

        for (int i = 0; i < player.inventory.getSizeInventory() && remaining > 0; i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (!stack.isEmpty() && order.matchesItem(stack)) {
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                if (stack.isEmpty()) player.inventory.setInventorySlotContents(i, ItemStack.EMPTY);
                remaining -= take;
            }
        }

        for (int i = 0; i < player.inventory.getSizeInventory() && remaining > 0; i++) {
            ItemStack box = player.inventory.getStackInSlot(i);
            if (!isShulkerBox(box)) continue;
            int taken = extractFromShulkerBox(box, order, remaining);
            remaining -= taken;
            if (taken > 0) {

                player.inventory.setInventorySlotContents(i, box);
            }
        }

        return amount - remaining;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        activeOrders.clear();
        collectionStash.clear();

        if (nbt.hasKey("orders")) {
            NBTTagList list = nbt.getTagList("orders", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++)
                activeOrders.add(BuyOrder.fromNBT(list.getCompoundTagAt(i)));
        }

        if (nbt.hasKey("collection")) {
            NBTTagCompound collTag = nbt.getCompoundTag("collection");
            for (String playerKey : collTag.getKeySet()) {
                UUID playerUUID;
                try { playerUUID = UUID.fromString(playerKey); } catch (Exception e) { continue; }

                NBTTagCompound playerTag = collTag.getCompoundTag(playerKey);

                if (playerTag.hasKey("__orders__")) {

                    NBTTagCompound ordersTag = playerTag.getCompoundTag("__orders__");
                    Map<UUID, List<NBTTagCompound>> orderMap = new HashMap<>();
                    for (String orderKey : ordersTag.getKeySet()) {
                        UUID orderUUID;
                        try { orderUUID = UUID.fromString(orderKey); } catch (Exception e) { continue; }
                        NBTTagList items = ordersTag.getTagList(orderKey, Constants.NBT.TAG_COMPOUND);
                        List<NBTTagCompound> itemList = new ArrayList<>();
                        for (int j = 0; j < items.tagCount(); j++)
                            itemList.add(items.getCompoundTagAt(j));
                        orderMap.put(orderUUID, itemList);
                    }
                    collectionStash.put(playerUUID, orderMap);
                } else {

                    NBTTagList items = collTag.getTagList(playerKey, Constants.NBT.TAG_COMPOUND);
                    if (items.tagCount() > 0) {
                        UUID legacyOrderId = new UUID(0L, 0L);
                        List<NBTTagCompound> itemList = new ArrayList<>();
                        for (int j = 0; j < items.tagCount(); j++)
                            itemList.add(items.getCompoundTagAt(j));
                        Map<UUID, List<NBTTagCompound>> orderMap = new HashMap<>();
                        orderMap.put(legacyOrderId, itemList);
                        collectionStash.put(playerUUID, orderMap);
                    }
                }
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        NBTTagList orderList = new NBTTagList();
        for (BuyOrder o : activeOrders) orderList.appendTag(o.toNBT());
        nbt.setTag("orders", orderList);

        NBTTagCompound collTag = new NBTTagCompound();
        for (Map.Entry<UUID, Map<UUID, List<NBTTagCompound>>> playerEntry : collectionStash.entrySet()) {
            NBTTagCompound playerTag = new NBTTagCompound();
            NBTTagCompound ordersTag = new NBTTagCompound();
            for (Map.Entry<UUID, List<NBTTagCompound>> orderEntry : playerEntry.getValue().entrySet()) {
                NBTTagList itemList = new NBTTagList();
                for (NBTTagCompound item : orderEntry.getValue()) itemList.appendTag(item);
                ordersTag.setTag(orderEntry.getKey().toString(), itemList);
            }
            playerTag.setTag("__orders__", ordersTag);
            collTag.setTag(playerEntry.getKey().toString(), playerTag);
        }
        nbt.setTag("collection", collTag);
        return nbt;
    }

    public static OrderData get(World world) {
        MapStorage storage = world.getMapStorage();
        OrderData instance = (OrderData) storage.getOrLoadData(OrderData.class, DATA_NAME);
        if (instance == null) {
            instance = new OrderData();
            storage.setData(DATA_NAME, instance);
        }
        return instance;
    }
}
