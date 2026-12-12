package com.peacekeeper;

import com.peacekeeper.combat.CombatManager;
import com.peacekeeper.command.*;
import com.peacekeeper.listener.CombatListener;
import com.peacekeeper.zone.ZoneManager;
import org.bukkit.plugin.java.JavaPlugin;

public class PeacekeeperPlugin extends JavaPlugin {

    private CombatManager combatManager;
    private ZoneManager zoneManager;

    @Override
    public void onEnable() {

        saveDefaultConfig();

        zoneManager = new ZoneManager(this);
        combatManager = new CombatManager(this, zoneManager);

        getServer().getPluginManager().registerEvents(new CombatListener(this, combatManager, zoneManager), this);

        getCommand("pvp").setExecutor(new PvpCommand(this, combatManager));
        getCommand("pvp_accept").setExecutor(new PvpAcceptCommand(this, combatManager));
        getCommand("pvpzone_add").setExecutor(new PvpZoneAddCommand(this, zoneManager));
        getCommand("pvpzone_remove").setExecutor(new PvpZoneRemoveCommand(this, zoneManager));
        getCommand("pvpzone_list").setExecutor(new PvpZoneListCommand(this, zoneManager));
        getCommand("pvptoggle").setExecutor(new PvpToggleCommand(this));

        getLogger().info("Peacekeeper PVP Manager enabled.");
    }

    @Override
    public void onDisable() {
        if (combatManager != null) {
            combatManager.shutdown();
        }
        getLogger().info("Peacekeeper PVP Manager disabled.");
    }

    public boolean isAddonDisabled() {
        return getConfig().getBoolean("pvp_addon_disabled", false);
    }

    public void setAddonDisabled(boolean disabled) {
        getConfig().set("pvp_addon_disabled", disabled);
        saveConfig();
    }
}
