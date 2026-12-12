package com.claims;

import com.claims.commands.*;
import com.claims.data.ClaimDataManager;
import com.claims.listeners.*;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

public final class ClaimsPlugin extends JavaPlugin {

    private static ClaimsPlugin instance;
    private ClaimDataManager claimDataManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        claimDataManager = new ClaimDataManager(this);
        claimDataManager.loadAll();

        getServer().getPluginManager().registerEvents(new TNTListener(this), this);
        getServer().getPluginManager().registerEvents(new ClaimProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(new ClaimEntryListener(this), this);
        getServer().getPluginManager().registerEvents(new PickupListener(this), this);
        getServer().getPluginManager().registerEvents(new PermissionGUIListener(this), this);

        getCommand("claim").setExecutor(new ClaimCommand(this));
        getCommand("unclaim").setExecutor(new UnclaimCommand(this));
        getCommand("claiminfo").setExecutor(new ClaimInfoCommand(this));
        getCommand("claimperm").setExecutor(new ClaimPermCommand(this));
        getCommand("claimadmin").setExecutor(new ClaimAdminCommand(this));

        getLogger().info("ClaimsPlugin v" + getDescription().getVersion() + " enabled!");
    }

    @Override
    public void onDisable() {

        if (claimDataManager != null) {
            claimDataManager.saveAll();
        }

        getLogger().info("ClaimsPlugin disabled.");
    }

    public static ClaimsPlugin getInstance() {
        return instance;
    }

    public ClaimDataManager getClaimDataManager() {
        return claimDataManager;
    }

    public void reloadPlugin() {
        reloadConfig();
    }

    public String msg(String configKey) {
        String prefix = ChatColor.translateAlternateColorCodes('&',
                getConfig().getString("messages.prefix", "&8[&6Claims&8] &r"));
        String message = ChatColor.translateAlternateColorCodes('&',
                getConfig().getString("messages." + configKey, "&cMissing message: " + configKey));
        return prefix + message;
    }

    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
