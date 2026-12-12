package com.peacekeeper.combat;

import com.peacekeeper.PeacekeeperPlugin;
import com.peacekeeper.zone.ZoneManager;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CombatManager {

    private static final long COMBAT_DURATION_MS = 5 * 60 * 1000L;

    private static final long REQUEST_EXPIRY_MS = 60 * 1000L;

    private final PeacekeeperPlugin plugin;
    private final ZoneManager zoneManager;

    private final Map<UUID, Map<UUID, Long>> combatMap = new ConcurrentHashMap<>();

    private final Map<String, String> pvpRequests = new ConcurrentHashMap<>();

    private final Map<String, OpenRequest> openRequests = new ConcurrentHashMap<>();

    private BukkitTask cleanupTask;

    public CombatManager(PeacekeeperPlugin plugin, ZoneManager zoneManager) {
        this.plugin = plugin;
        this.zoneManager = zoneManager;
        startCleanupTask();
    }

    public boolean inCombatWith(Player a, Player b) {
        Map<UUID, Long> map = combatMap.get(a.getUniqueId());
        if (map == null) return false;
        Long expiry = map.get(b.getUniqueId());
        return expiry != null && System.currentTimeMillis() < expiry;
    }

    public void setCombatWith(Player a, Player b) {
        long expiry = System.currentTimeMillis() + COMBAT_DURATION_MS;
        combatMap.computeIfAbsent(a.getUniqueId(), k -> new ConcurrentHashMap<>()).put(b.getUniqueId(), expiry);
        combatMap.computeIfAbsent(b.getUniqueId(), k -> new ConcurrentHashMap<>()).put(a.getUniqueId(), expiry);
    }

    public void sendDuelRequest(Player requester, Player target) {
        pvpRequests.put(target.getName(), requester.getName());

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (requester.getName().equals(pvpRequests.get(target.getName()))) {
                pvpRequests.remove(target.getName());
                if (requester.isOnline()) {
                    requester.sendMessage("§cYour PVP request to " + target.getName() + " has expired.");
                }
            }
        }, 20L * 60L);
    }

    public String getPendingRequester(String targetName) {
        return pvpRequests.get(targetName);
    }

    public void clearDuelRequest(String targetName) {
        pvpRequests.remove(targetName);
    }

    public void openFfaRequest(Player host) {
        long expiry = System.currentTimeMillis() + REQUEST_EXPIRY_MS;
        openRequests.put(host.getName(), new OpenRequest(expiry, new ArrayList<>(List.of(host))));
    }

    public boolean joinFfaRequest(String hostName, Player joiner) {
        OpenRequest req = openRequests.get(hostName);
        if (req == null) return false;

        if (System.currentTimeMillis() > req.expiry()) {
            openRequests.remove(hostName);
            return false;
        }

        for (Player p : req.participants()) {
            if (!p.getUniqueId().equals(joiner.getUniqueId())) {
                setCombatWith(joiner, p);
            }
        }
        req.participants().add(joiner);
        return true;
    }

    private void startCleanupTask() {
        cleanupTask = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();

            for (Player player : plugin.getServer().getOnlinePlayers()) {
                Map<UUID, Long> map = combatMap.get(player.getUniqueId());
                if (map == null) continue;

                Iterator<Map.Entry<UUID, Long>> it = map.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<UUID, Long> entry = it.next();
                    if (now > entry.getValue()) {
                        it.remove();

                        Player opponent = plugin.getServer().getPlayer(entry.getKey());
                        String opponentName = opponent != null ? opponent.getName() : "a player";
                        player.sendMessage("§aYou are no longer in combat with " + opponentName + ".");
                    }
                }

                if (map.isEmpty()) {
                    combatMap.remove(player.getUniqueId());
                }
            }
        }, 20L, 20L);
    }

    public void shutdown() {
        if (cleanupTask != null) cleanupTask.cancel();
    }

    public record OpenRequest(long expiry, List<Player> participants) {}
}
