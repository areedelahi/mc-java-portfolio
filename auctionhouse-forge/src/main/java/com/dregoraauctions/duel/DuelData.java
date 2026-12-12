package com.dregoraauctions.duel;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.BlockPos;

import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import com.dregoraauctions.data.CurrencyData;

/**
 * WorldSavedData for the Duel system.
 *
 * Stores:
 *  - Up to 10 arena slots (coordinates + dimension)
 *  - Named kit snapshots (full inventory + armor + offhand serialised as NBT)
 *  - Active duel records (playerName → opponent, kit, arena slot)
 *  - Pending challenge requests (challengerName|targetName → kit, timestamp)
 *  - Player save states (inventory + location) so we can restore after a duel
 *
 * Arena in-use tracking is runtime-only (not persisted) – if the server restarts
 * mid-duel players simply respawn normally, which is acceptable.
 */
public class DuelData extends WorldSavedData {

    private static final String DATA_NAME = "duel_data";
    private static final int MAX_ARENAS = 10;

    // ── Arena config (persisted) ─────────────────────────────────────────────
    // Key: slot number 1-10
    private final Map<Integer, ArenaEntry> arenas = new HashMap<>();

    // ── Arena in-use (runtime only) ──────────────────────────────────────────
    // Key: slot number 1-10  Value: {player1, player2}
    private final Map<Integer, String[]> arenaInUse = new HashMap<>();

    // ── Kit snapshots (persisted) ────────────────────────────────────────────
    // Key: kit name (lowercase)
    private final Map<String, SavedKit> kits = new LinkedHashMap<>();

    // ── Active duels (persisted for safety, cleared on load if stale) ────────
    // Key: playerName (both players get an entry pointing to each other)
    private final Map<String, ActiveDuel> activeDuels = new HashMap<>();

    // ── Pending requests (persisted) ─────────────────────────────────────────
    // Key: "challengerName|targetName"
    private final Map<String, PendingRequest> pendingRequests = new HashMap<>();

    // ── Player save states (persisted) ───────────────────────────────────────
    // Key: playerName
    private final Map<String, PlayerSaveState> saveStates = new HashMap<>();

    // ────────────────────────────────────────────────────────────────────────
    // Inner data classes
    // ────────────────────────────────────────────────────────────────────────

    public static class ArenaEntry {
        public double x1, y1, z1;
        public double x2, y2, z2;
        public String dimension; // e.g. "overworld"

        public ArenaEntry(double x1, double y1, double z1,
                          double x2, double y2, double z2,
                          String dimension) {
            this.x1 = x1; this.y1 = y1; this.z1 = z1;
            this.x2 = x2; this.y2 = y2; this.z2 = z2;
            this.dimension = dimension;
        }
    }

    public static class SavedKit {
        public String displayName;
        /** Slots 0-35 (hotbar 0-8, then main inventory 9-35). null = empty. */
        public ItemStack[] inventory = new ItemStack[36];
        /** Slots: 0=boots, 1=legs, 2=chest, 3=head */
        public ItemStack[] armor = new ItemStack[4];
        public ItemStack offhand;
    }

    public static class ActiveDuel {
        public String opponent;
        public String kitName;  // null → "nokit"
        public int arenaSlot;   // 0 if no kit / no arena needed
        public long wager;
        public List<BlockPos> placedBlocks = new ArrayList<>();
    }

    public static class PendingRequest {
        public String kitName;  // null → "nokit"
        public long timestamp;
        public long wager;
    }

    public static class PlayerSaveState {
        public ItemStack[] inventory = new ItemStack[36];
        public ItemStack[] armor = new ItemStack[4];
        public ItemStack offhand;
        public double x, y, z;
        public float yaw, pitch;
        public int dimension;
        public ItemStack[] baubles; // size dynamic
        public List<PotionEffect> potions;
    }

    // ────────────────────────────────────────────────────────────────────────
    // Constructors / factory
    // ────────────────────────────────────────────────────────────────────────

    public DuelData(String name) { super(name); }
    public DuelData()            { this(DATA_NAME); }

    public static DuelData get(World world) {
        MapStorage storage = world.getMapStorage();
        DuelData instance = (DuelData) storage.getOrLoadData(DuelData.class, DATA_NAME);
        if (instance == null) {
            instance = new DuelData();
            storage.setData(DATA_NAME, instance);
        }
        return instance;
    }

    // ────────────────────────────────────────────────────────────────────────
    // Arena API
    // ────────────────────────────────────────────────────────────────────────

    public void setArena(int slot, ArenaEntry entry) {
        if (slot < 1 || slot > MAX_ARENAS) return;
        arenas.put(slot, entry);
        markDirty();
    }

    public ArenaEntry getArena(int slot) { return arenas.get(slot); }

    public void deleteArena(int slot) {
        arenas.remove(slot);
        arenaInUse.remove(slot);
        markDirty();
    }

    public Map<Integer, ArenaEntry> getAllArenas() { return Collections.unmodifiableMap(arenas); }

    /** Returns the lowest-numbered free arena slot, or -1 if none available. */
    public int findFreeArenaSlot() {
        for (int i = 1; i <= MAX_ARENAS; i++) {
            if (arenas.containsKey(i) && !arenaInUse.containsKey(i)) return i;
        }
        return -1;
    }

    public boolean hasAnyArena() { return !arenas.isEmpty(); }

    public void markArenaInUse(int slot, String p1, String p2) {
        arenaInUse.put(slot, new String[]{p1, p2});
    }

    public void clearArenaInUse(int slot) { arenaInUse.remove(slot); }

    public boolean isArenaInUse(int slot) { return arenaInUse.containsKey(slot); }

    public String[] getArenaPlayers(int slot) { return arenaInUse.get(slot); }

    // ────────────────────────────────────────────────────────────────────────
    // Kit API
    // ────────────────────────────────────────────────────────────────────────

    public void saveKit(String name, SavedKit kit) {
        kits.put(name.toLowerCase(), kit);
        markDirty();
    }

    public SavedKit getKit(String name) { return kits.get(name.toLowerCase()); }

    public void deleteKit(String name) {
        kits.remove(name.toLowerCase());
        markDirty();
    }

    /** Returns kit names in insertion order. */
    public List<String> getKitNames() { return new ArrayList<>(kits.keySet()); }

    public boolean hasKit(String name) { return kits.containsKey(name.toLowerCase()); }

    // ────────────────────────────────────────────────────────────────────────
    // Active duel API
    // ────────────────────────────────────────────────────────────────────────

    public void setActiveDuel(String player1, String player2, String kitName, int arenaSlot, long wager) {
        ActiveDuel d1 = new ActiveDuel();
        d1.opponent = player2; d1.kitName = kitName; d1.arenaSlot = arenaSlot; d1.wager = wager;
        ActiveDuel d2 = new ActiveDuel();
        d2.opponent = player1; d2.kitName = kitName; d2.arenaSlot = arenaSlot; d2.wager = wager;
        activeDuels.put(player1, d1);
        activeDuels.put(player2, d2);
        markDirty();
    }

    public ActiveDuel getActiveDuel(String playerName) { return activeDuels.get(playerName); }

    public void clearActiveDuel(String player1, String player2) {
        activeDuels.remove(player1);
        activeDuels.remove(player2);
        markDirty();
    }

    public boolean isInDuel(String playerName) { return activeDuels.containsKey(playerName); }

    // ────────────────────────────────────────────────────────────────────────
    // Pending request API
    // ────────────────────────────────────────────────────────────────────────

    private static String requestKey(String challenger, String target) {
        return challenger + "|" + target;
    }

    public void savePendingRequest(String challenger, String target, String kitName, long wager) {
        PendingRequest r = new PendingRequest();
        r.kitName = kitName;
        r.timestamp = System.currentTimeMillis();
        r.wager = wager;
        pendingRequests.put(requestKey(challenger, target), r);
        markDirty();
    }

    public PendingRequest getPendingRequest(String challenger, String target) {
        return pendingRequests.get(requestKey(challenger, target));
    }

    public void clearPendingRequest(String challenger, String target) {
        pendingRequests.remove(requestKey(challenger, target));
        markDirty();
    }

    /** All pending requests where this player is the target. */
    public List<String> getIncomingChallenges(String targetName) {
        List<String> challengers = new ArrayList<>();
        for (Map.Entry<String, PendingRequest> e : pendingRequests.entrySet()) {
            String key = e.getKey();
            int pipe = key.indexOf('|');
            if (pipe >= 0 && key.substring(pipe + 1).equals(targetName)) {
                challengers.add(key.substring(0, pipe));
            }
        }
        return challengers;
    }

    public boolean hasOutgoingChallenge(String challengerName) {
        String prefix = challengerName + "|";
        for (String key : pendingRequests.keySet()) {
            if (key.startsWith(prefix)) return true;
        }
        return false;
    }

    /** Remove all requests older than ttlMs milliseconds. */
    public void expireOldRequests(long ttlMs, MinecraftServer server) {
        long now = System.currentTimeMillis();
        pendingRequests.entrySet().removeIf(e -> {
            boolean expired = now - e.getValue().timestamp > ttlMs;
            if (expired && e.getValue().wager > 0 && server != null) {
                // Refund the challenger. Key is "challenger|target".
                String key = e.getKey();
                int pipe = key.indexOf('|');
                if (pipe >= 0) {
                    String challenger = key.substring(0, pipe);
                    EntityPlayerMP p = server.getPlayerList().getPlayerByUsername(challenger);
                    if (p != null) {
                        p.sendMessage(new net.minecraft.util.text.TextComponentString(
                                "\u00a7cDuel request expired. Refunded " + String.format("%,d", e.getValue().wager) + " coins."));
                    }
                    CurrencyData cd = CurrencyData.get(server.getWorld(0));
                    cd.addCoins(UUID.nameUUIDFromBytes(("OfflinePlayer:" + challenger).getBytes(StandardCharsets.UTF_8)), e.getValue().wager);
                }
            }
            return expired;
        });
        markDirty();
    }

    // ────────────────────────────────────────────────────────────────────────
    // Player save state API
    // ────────────────────────────────────────────────────────────────────────

    public void savePlayerState(String playerName, PlayerSaveState state) {
        saveStates.put(playerName, state);
        markDirty();
    }

    public PlayerSaveState getPlayerState(String playerName) { return saveStates.get(playerName); }

    public void clearPlayerState(String playerName) {
        saveStates.remove(playerName);
        markDirty();
    }

    // ────────────────────────────────────────────────────────────────────────
    // NBT serialisation
    // ────────────────────────────────────────────────────────────────────────

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        arenas.clear();
        kits.clear();
        activeDuels.clear();
        pendingRequests.clear();
        saveStates.clear();

        // Arenas
        if (nbt.hasKey("arenas")) {
            NBTTagList list = nbt.getTagList("arenas", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound t = list.getCompoundTagAt(i);
                int slot = t.getInteger("slot");
                ArenaEntry e = new ArenaEntry(
                        t.getDouble("x1"), t.getDouble("y1"), t.getDouble("z1"),
                        t.getDouble("x2"), t.getDouble("y2"), t.getDouble("z2"),
                        t.getString("dim"));
                arenas.put(slot, e);
            }
        }

        // Kits
        if (nbt.hasKey("kits")) {
            NBTTagList list = nbt.getTagList("kits", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound kt = list.getCompoundTagAt(i);
                String name = kt.getString("name");
                SavedKit kit = new SavedKit();
                kit.displayName = kt.getString("displayName");
                kit.inventory = readItemArray(kt, "inventory", 36);
                kit.armor     = readItemArray(kt, "armor", 4);
                if (kt.hasKey("offhand")) {
                    kit.offhand = new ItemStack(kt.getCompoundTag("offhand"));
                }
                kits.put(name, kit);
            }
        }

        // Active duels
        if (nbt.hasKey("activeDuels")) {
            NBTTagList list = nbt.getTagList("activeDuels", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound t = list.getCompoundTagAt(i);
                String pName = t.getString("player");
                ActiveDuel d = new ActiveDuel();
                d.opponent  = t.getString("opponent");
                d.kitName   = t.hasKey("kit") ? t.getString("kit") : null;
                d.arenaSlot = t.getInteger("slot");
                d.wager     = t.getLong("wager");
                if (t.hasKey("blocks")) {
                    NBTTagList bl = t.getTagList("blocks", Constants.NBT.TAG_COMPOUND);
                    for (int j = 0; j < bl.tagCount(); j++) {
                        NBTTagCompound bpTag = bl.getCompoundTagAt(j);
                        d.placedBlocks.add(new BlockPos(bpTag.getInteger("x"), bpTag.getInteger("y"), bpTag.getInteger("z")));
                    }
                }
                activeDuels.put(pName, d);
            }
        }

        // Pending requests
        if (nbt.hasKey("requests")) {
            NBTTagList list = nbt.getTagList("requests", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound t = list.getCompoundTagAt(i);
                String key = t.getString("key");
                PendingRequest r = new PendingRequest();
                r.kitName   = t.hasKey("kit") ? t.getString("kit") : null;
                r.timestamp = t.getLong("ts");
                r.wager     = t.getLong("wager");
                pendingRequests.put(key, r);
            }
        }

        // Save states
        if (nbt.hasKey("saveStates")) {
            NBTTagList list = nbt.getTagList("saveStates", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound t = list.getCompoundTagAt(i);
                String name = t.getString("player");
                PlayerSaveState state = new PlayerSaveState();
                state.inventory = readItemArray(t, "inventory", 36);
                state.armor     = readItemArray(t, "armor", 4);
                if (t.hasKey("offhand")) {
                    state.offhand = new ItemStack(t.getCompoundTag("offhand"));
                }
                state.x = t.getDouble("x"); state.y = t.getDouble("y"); state.z = t.getDouble("z");
                state.yaw = t.getFloat("yaw"); state.pitch = t.getFloat("pitch");
                state.dimension = t.getInteger("dim");
                
                if (t.hasKey("baubles")) {
                    NBTTagList bl = t.getTagList("baubles", Constants.NBT.TAG_COMPOUND);
                    int maxSlot = -1;
                    for (int j = 0; j < bl.tagCount(); j++) {
                        int slot = bl.getCompoundTagAt(j).getByte("Slot") & 255;
                        if (slot > maxSlot) maxSlot = slot;
                    }
                    if (maxSlot >= 0) {
                        state.baubles = new ItemStack[maxSlot + 1];
                        for (int j = 0; j < state.baubles.length; j++) state.baubles[j] = ItemStack.EMPTY;
                        for (int j = 0; j < bl.tagCount(); j++) {
                            NBTTagCompound itemTag = bl.getCompoundTagAt(j);
                            int slot = itemTag.getByte("Slot") & 255;
                            state.baubles[slot] = new ItemStack(itemTag);
                        }
                    } else {
                        state.baubles = new ItemStack[0];
                    }
                }
                
                if (t.hasKey("potions")) {
                    NBTTagList pl = t.getTagList("potions", Constants.NBT.TAG_COMPOUND);
                    state.potions = new ArrayList<>();
                    for (int j = 0; j < pl.tagCount(); j++) {
                        state.potions.add(PotionEffect.readCustomPotionEffectFromNBT(pl.getCompoundTagAt(j)));
                    }
                }
                
                saveStates.put(name, state);
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        // Arenas
        NBTTagList arenaList = new NBTTagList();
        for (Map.Entry<Integer, ArenaEntry> e : arenas.entrySet()) {
            NBTTagCompound t = new NBTTagCompound();
            t.setInteger("slot", e.getKey());
            ArenaEntry a = e.getValue();
            t.setDouble("x1", a.x1); t.setDouble("y1", a.y1); t.setDouble("z1", a.z1);
            t.setDouble("x2", a.x2); t.setDouble("y2", a.y2); t.setDouble("z2", a.z2);
            t.setString("dim", a.dimension != null ? a.dimension : "overworld");
            arenaList.appendTag(t);
        }
        nbt.setTag("arenas", arenaList);

        // Kits
        NBTTagList kitList = new NBTTagList();
        for (Map.Entry<String, SavedKit> e : kits.entrySet()) {
            NBTTagCompound kt = new NBTTagCompound();
            kt.setString("name", e.getKey());
            SavedKit kit = e.getValue();
            kt.setString("displayName", kit.displayName != null ? kit.displayName : e.getKey());
            writeItemArray(kt, "inventory", kit.inventory, 36);
            writeItemArray(kt, "armor",     kit.armor,     4);
            if (kit.offhand != null && !kit.offhand.isEmpty()) {
                kt.setTag("offhand", kit.offhand.writeToNBT(new NBTTagCompound()));
            }
            kitList.appendTag(kt);
        }
        nbt.setTag("kits", kitList);

        // Active duels
        NBTTagList duelList = new NBTTagList();
        for (Map.Entry<String, ActiveDuel> e : activeDuels.entrySet()) {
            NBTTagCompound t = new NBTTagCompound();
            t.setString("player", e.getKey());
            ActiveDuel d = e.getValue();
            t.setString("opponent", d.opponent);
            if (d.kitName != null) t.setString("kit", d.kitName);
            t.setInteger("slot", d.arenaSlot);
            t.setLong("wager", d.wager);
            
            if (!d.placedBlocks.isEmpty()) {
                NBTTagList bl = new NBTTagList();
                for (BlockPos pos : d.placedBlocks) {
                    NBTTagCompound bpTag = new NBTTagCompound();
                    bpTag.setInteger("x", pos.getX());
                    bpTag.setInteger("y", pos.getY());
                    bpTag.setInteger("z", pos.getZ());
                    bl.appendTag(bpTag);
                }
                t.setTag("blocks", bl);
            }
            
            duelList.appendTag(t);
        }
        nbt.setTag("activeDuels", duelList);

        // Pending requests
        NBTTagList reqList = new NBTTagList();
        for (Map.Entry<String, PendingRequest> e : pendingRequests.entrySet()) {
            NBTTagCompound t = new NBTTagCompound();
            t.setString("key", e.getKey());
            PendingRequest r = e.getValue();
            if (r.kitName != null) t.setString("kit", r.kitName);
            t.setLong("ts", r.timestamp);
            t.setLong("wager", r.wager);
            reqList.appendTag(t);
        }
        nbt.setTag("requests", reqList);

        // Save states
        NBTTagList stateList = new NBTTagList();
        for (Map.Entry<String, PlayerSaveState> e : saveStates.entrySet()) {
            NBTTagCompound t = new NBTTagCompound();
            t.setString("player", e.getKey());
            PlayerSaveState s = e.getValue();
            writeItemArray(t, "inventory", s.inventory, 36);
            writeItemArray(t, "armor",     s.armor,     4);
            if (s.offhand != null && !s.offhand.isEmpty()) {
                t.setTag("offhand", s.offhand.writeToNBT(new NBTTagCompound()));
            }
            t.setDouble("x", s.x); t.setDouble("y", s.y); t.setDouble("z", s.z);
            t.setFloat("yaw", s.yaw); t.setFloat("pitch", s.pitch);
            t.setInteger("dim", s.dimension);
            
            if (s.baubles != null) {
                NBTTagList bl = new NBTTagList();
                for (int i = 0; i < s.baubles.length; i++) {
                    if (s.baubles[i] != null && !s.baubles[i].isEmpty()) {
                        NBTTagCompound itemTag = new NBTTagCompound();
                        itemTag.setByte("Slot", (byte) i);
                        s.baubles[i].writeToNBT(itemTag);
                        bl.appendTag(itemTag);
                    }
                }
                t.setTag("baubles", bl);
            }
            
            if (s.potions != null) {
                NBTTagList pl = new NBTTagList();
                for (PotionEffect pe : s.potions) {
                    pl.appendTag(pe.writeCustomPotionEffectToNBT(new NBTTagCompound()));
                }
                t.setTag("potions", pl);
            }
            
            stateList.appendTag(t);
        }
        nbt.setTag("saveStates", stateList);

        return nbt;
    }

    // ────────────────────────────────────────────────────────────────────────
    // NBT helpers
    // ────────────────────────────────────────────────────────────────────────

    private static void writeItemArray(NBTTagCompound parent, String key, ItemStack[] arr, int size) {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < size; i++) {
            NBTTagCompound slot = new NBTTagCompound();
            slot.setByte("idx", (byte) i);
            ItemStack stack = (arr != null && i < arr.length) ? arr[i] : null;
            if (stack != null && !stack.isEmpty()) {
                slot.setTag("item", stack.writeToNBT(new NBTTagCompound()));
            }
            list.appendTag(slot);
        }
        parent.setTag(key, list);
    }

    private static ItemStack[] readItemArray(NBTTagCompound parent, String key, int size) {
        ItemStack[] arr = new ItemStack[size];
        if (!parent.hasKey(key)) return arr;
        NBTTagList list = parent.getTagList(key, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound slot = list.getCompoundTagAt(i);
            int idx = slot.getByte("idx") & 0xFF;
            if (idx < size && slot.hasKey("item")) {
                arr[idx] = new ItemStack(slot.getCompoundTag("item"));
            }
        }
        return arr;
    }
}
