package com.bonemealplusplus;

import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BonemealPlusPlus extends JavaPlugin {

    private final Set<Material> bonemealableBlocks = new HashSet<>();
    private int maxGrowthHeight;
    private boolean consumeBonemeal;
    private boolean showParticles;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfiguration();

        getServer().getPluginManager().registerEvents(
                new BonemealListener(this), this
        );

        getLogger().info("SugarcaneBonemeal enabled! Bonemealable blocks: " + bonemealableBlocks);
    }

    @Override
    public void onDisable() {
        getLogger().info("SugarcaneBonemeal disabled.");
    }

    public void loadConfiguration() {
        reloadConfig();
        bonemealableBlocks.clear();

        List<String> blockNames = getConfig().getStringList("bonemealable-blocks");
        for (String name : blockNames) {
            Material mat = Material.matchMaterial(name.trim());
            if (mat != null) {
                bonemealableBlocks.add(mat);
            } else {
                getLogger().warning("Unknown material in config: '" + name
                        + "'. Skipping. Check Bukkit Material names.");
            }
        }

        maxGrowthHeight = getConfig().getInt("max-growth-height", 3);
        consumeBonemeal = getConfig().getBoolean("consume-bonemeal", true);
        showParticles = getConfig().getBoolean("show-particles", true);

        if (bonemealableBlocks.isEmpty()) {
            getLogger().warning("No valid bonemealable blocks configured!");
        }
    }

    public Set<Material> getBonemealableBlocks() { return bonemealableBlocks; }
    public int getMaxGrowthHeight() { return maxGrowthHeight; }
    public boolean shouldConsumeBonemeal() { return consumeBonemeal; }
    public boolean shouldShowParticles() { return showParticles; }
}
