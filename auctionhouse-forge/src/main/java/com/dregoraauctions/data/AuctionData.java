package com.dregoraauctions.data;

import com.dregoraauctions.AuctionHouseMod;
import com.dregoraauctions.gui.GuiManager;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.*;
import java.util.stream.Collectors;

public class AuctionData extends WorldSavedData {

    private static final String DATA_NAME = "auctionhouse_auctions";
    public static final int PAGE_SIZE = 28;

    private final List<AuctionListing> activeListings = new ArrayList<>();

    private final Map<UUID, List<NBTTagCompound>> expiredItems = new HashMap<>();

    public AuctionData(String name) {
        super(name);
    }

    public AuctionData() {
        this(DATA_NAME);
    }

    private long getDefaultDurationMs() {
        if (AuctionHouseMod.getAuctionConfig() != null) {
            return AuctionHouseMod.getAuctionConfig().getAuctionDurationMs();
        }
        return 48L * 60L * 60L * 1000L; 
    }

    private int getMaxListingsPerPlayer() {
        if (AuctionHouseMod.getAuctionConfig() != null) {
            return AuctionHouseMod.getAuctionConfig().getMaxListingsPerPlayer();
        }
        return 10; 
    }

    public long getAuctionDurationHours() {
        if (AuctionHouseMod.getAuctionConfig() != null) {
            return AuctionHouseMod.getAuctionConfig().getAuctionDurationHours();
        }
        return 48;
    }

    public String addListing(UUID sellerUUID, String sellerName, ItemStack item, long price) {
        if (item.isEmpty()) {
            return "You must hold an item to sell.";
        }
        if (price <= 0) {
            return "Price must be greater than 0.";
        }

        long playerListings = activeListings.stream()
                .filter(l -> l.getSellerUUID().equals(sellerUUID))
                .count();
        int maxListings = getMaxListingsPerPlayer();
        if (playerListings >= maxListings) {
            return "You have reached the maximum of " + maxListings + " active listings.";
        }

        AuctionListing listing = new AuctionListing(sellerUUID, sellerName, item, price, getDefaultDurationMs());
        activeListings.add(listing);
        markDirty();
        return null;
    }

    public AuctionListing removeListing(UUID listingId) {
        Iterator<AuctionListing> it = activeListings.iterator();
        while (it.hasNext()) {
            AuctionListing listing = it.next();
            if (listing.getId().equals(listingId)) {
                it.remove();
                markDirty();
                return listing;
            }
        }
        return null;
    }

    public AuctionListing getListingById(UUID listingId) {
        for (AuctionListing listing : activeListings) {
            if (listing.getId().equals(listingId)) {
                return listing;
            }
        }
        return null;
    }

    public List<AuctionListing> getListings(int page) {
        int start = (page - 1) * PAGE_SIZE;
        if (start >= activeListings.size()) {
            return Collections.emptyList();
        }
        int end = Math.min(start + PAGE_SIZE, activeListings.size());
        return new ArrayList<>(activeListings.subList(start, end));
    }

    public int getTotalPages() {
        return Math.max(1, (int) Math.ceil((double) activeListings.size() / PAGE_SIZE));
    }

    public int getTotalListings() {
        return activeListings.size();
    }

    public List<AuctionListing> getListingsByPlayer(UUID playerUUID) {
        return activeListings.stream()
                .filter(l -> l.getSellerUUID().equals(playerUUID))
                .collect(Collectors.toList());
    }

    public List<AuctionListing> searchListings(String query) {
        String lowerQuery = query.toLowerCase();
        return activeListings.stream()
                .filter(l -> matchesSearch(l.getItemStack(), lowerQuery))
                .collect(Collectors.toList());
    }

    /**
     * Returns true if the given ItemStack matches the search query.
     * Checks: display name, and all enchantment names (supports both
     * gear enchantments and stored enchantments on books).
     */
    public static boolean matchesSearch(ItemStack stack, String lowerQuery) {
        if (stack.isEmpty()) return false;

        // Check display name first
        if (stack.getDisplayName().toLowerCase().contains(lowerQuery)) return true;

        // Check enchantments on gear ("ench" tag)
        if (stack.hasTagCompound()) {
            NBTTagList enchList = stack.getTagCompound().getTagList("ench", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < enchList.tagCount(); i++) {
                NBTTagCompound enchTag = enchList.getCompoundTagAt(i);
                int enchId = enchTag.getInteger("id");
                Enchantment ench = Enchantment.getEnchantmentByID(enchId);
                if (ench != null) {
                    String enchName = ench.getTranslatedName(1).toLowerCase();
                    // Strip trailing level number (e.g. "sharpness i" -> "sharpness")
                    int spaceIdx = enchName.lastIndexOf(' ');
                    if (spaceIdx > 0) enchName = enchName.substring(0, spaceIdx);
                    if (enchName.contains(lowerQuery)) return true;
                }
                // Also try registry name fallback
                ResourceLocation regName = Enchantment.getEnchantmentByID(enchId) != null
                        ? ForgeRegistries.ENCHANTMENTS.getKey(Enchantment.getEnchantmentByID(enchId)) : null;
                if (regName != null && regName.toString().toLowerCase().contains(lowerQuery)) return true;
            }

            // Check stored enchantments on books ("StoredEnchantments" tag)
            NBTTagList storedList = stack.getTagCompound().getTagList("StoredEnchantments", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < storedList.tagCount(); i++) {
                NBTTagCompound enchTag = storedList.getCompoundTagAt(i);
                int enchId = enchTag.getInteger("id");
                Enchantment ench = Enchantment.getEnchantmentByID(enchId);
                if (ench != null) {
                    String enchName = ench.getTranslatedName(1).toLowerCase();
                    int spaceIdx = enchName.lastIndexOf(' ');
                    if (spaceIdx > 0) enchName = enchName.substring(0, spaceIdx);
                    if (enchName.contains(lowerQuery)) return true;
                }
                ResourceLocation regName = Enchantment.getEnchantmentByID(enchId) != null
                        ? ForgeRegistries.ENCHANTMENTS.getKey(Enchantment.getEnchantmentByID(enchId)) : null;
                if (regName != null && regName.toString().toLowerCase().contains(lowerQuery)) return true;
            }
        }

        return false;
    }

    public List<AuctionListing> getFilteredListings(String searchQuery, GuiManager.SortMode sortMode) {
        List<AuctionListing> result;

        if (searchQuery != null && !searchQuery.isEmpty()) {
            result = searchListings(searchQuery);
        } else {
            result = new ArrayList<>(activeListings);
        }

        if (sortMode != null) {
            switch (sortMode) {
                case NEWEST:

                    Collections.reverse(result);
                    break;
                case PRICE_LOW:
                    result.sort(Comparator.comparingLong(AuctionListing::getPrice));
                    break;
                case PRICE_HIGH:
                    result.sort(Comparator.comparingLong(AuctionListing::getPrice).reversed());
                    break;
                case ENDING_SOON:
                    result.sort(Comparator.comparingLong(AuctionListing::getExpiresAt));
                    break;
            }
        }

        return result;
    }

    public List<AuctionListing> getFilteredPage(String searchQuery, GuiManager.SortMode sortMode, int page) {
        List<AuctionListing> filtered = getFilteredListings(searchQuery, sortMode);
        int start = (page - 1) * PAGE_SIZE;
        if (start >= filtered.size()) {
            return Collections.emptyList();
        }
        int end = Math.min(start + PAGE_SIZE, filtered.size());
        return new ArrayList<>(filtered.subList(start, end));
    }

    public int getFilteredTotalPages(String searchQuery, GuiManager.SortMode sortMode) {
        List<AuctionListing> filtered = getFilteredListings(searchQuery, sortMode);
        return Math.max(1, (int) Math.ceil((double) filtered.size() / PAGE_SIZE));
    }

    public int getFilteredTotalListings(String searchQuery, GuiManager.SortMode sortMode) {
        return getFilteredListings(searchQuery, sortMode).size();
    }

    public void processExpired() {
        Iterator<AuctionListing> it = activeListings.iterator();
        boolean changed = false;
        while (it.hasNext()) {
            AuctionListing listing = it.next();
            if (listing.isExpired()) {

                List<NBTTagCompound> items = expiredItems.computeIfAbsent(
                        listing.getSellerUUID(), k -> new ArrayList<>());
                items.add(listing.getSerializedItem());
                it.remove();
                changed = true;
            }
        }
        if (changed) {
            markDirty();
        }
    }

    public List<ItemStack> claimExpired(UUID player) {
        List<NBTTagCompound> items = expiredItems.remove(player);
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        markDirty();
        return items.stream()
                .map(ItemStack::new)
                .collect(Collectors.toList());
    }

    public boolean hasExpiredItems(UUID player) {
        List<NBTTagCompound> items = expiredItems.get(player);
        return items != null && !items.isEmpty();
    }

    public int getExpiredItemCount(UUID player) {
        List<NBTTagCompound> items = expiredItems.get(player);
        return items != null ? items.size() : 0;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        activeListings.clear();
        expiredItems.clear();

        if (nbt.hasKey("listings")) {
            NBTTagList listingList = nbt.getTagList("listings", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < listingList.tagCount(); i++) {
                activeListings.add(AuctionListing.fromNBT(listingList.getCompoundTagAt(i)));
            }
        }

        if (nbt.hasKey("expired")) {
            NBTTagCompound expiredTag = nbt.getCompoundTag("expired");
            for (String key : expiredTag.getKeySet()) {
                UUID player = UUID.fromString(key);
                NBTTagList itemList = expiredTag.getTagList(key, Constants.NBT.TAG_COMPOUND);
                List<NBTTagCompound> items = new ArrayList<>();
                for (int i = 0; i < itemList.tagCount(); i++) {
                    items.add(itemList.getCompoundTagAt(i));
                }
                expiredItems.put(player, items);
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        NBTTagList listingList = new NBTTagList();
        for (AuctionListing listing : activeListings) {
            listingList.appendTag(listing.toNBT());
        }
        nbt.setTag("listings", listingList);

        NBTTagCompound expiredTag = new NBTTagCompound();
        for (Map.Entry<UUID, List<NBTTagCompound>> entry : expiredItems.entrySet()) {
            NBTTagList itemList = new NBTTagList();
            for (NBTTagCompound item : entry.getValue()) {
                itemList.appendTag(item);
            }
            expiredTag.setTag(entry.getKey().toString(), itemList);
        }
        nbt.setTag("expired", expiredTag);

        return nbt;
    }

    public static AuctionData get(World world) {
        MapStorage storage = world.getMapStorage();
        AuctionData instance = (AuctionData) storage.getOrLoadData(AuctionData.class, DATA_NAME);
        if (instance == null) {
            instance = new AuctionData();
            storage.setData(DATA_NAME, instance);
        }
        return instance;
    }
}
