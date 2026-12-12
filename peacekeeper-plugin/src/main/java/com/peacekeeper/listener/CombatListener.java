package com.peacekeeper.listener;

import com.peacekeeper.PeacekeeperPlugin;
import com.peacekeeper.combat.CombatManager;
import com.peacekeeper.zone.ZoneManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class CombatListener implements Listener {

    private final PeacekeeperPlugin plugin;
    private final CombatManager combatManager;
    private final ZoneManager zoneManager;

    public CombatListener(PeacekeeperPlugin plugin, CombatManager combatManager, ZoneManager zoneManager) {
        this.plugin = plugin;
        this.combatManager = combatManager;
        this.zoneManager = zoneManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = false)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {

        if (!(event.getEntity() instanceof Player victim)) return;
        if (!(event.getDamager() instanceof Player attacker)) return;

        if (plugin.isAddonDisabled()) return;

        boolean inPvpZone = zoneManager.isInAnyPvpZone(victim.getLocation())
                && zoneManager.isInAnyPvpZone(attacker.getLocation());

        boolean mutualCombat = combatManager.inCombatWith(victim, attacker);

        if (inPvpZone || mutualCombat) {

            combatManager.setCombatWith(victim, attacker);
        } else {

            event.setCancelled(true);

            victim.setFireTicks(0);

            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (victim.isOnline()) victim.setFireTicks(0);
            }, 3L);
        }
    }
}
