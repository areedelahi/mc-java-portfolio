package com.areedelahi.rictrictionsmp.config.sections;

import com.areedelahi.rictrictionsmp.config.ConfigManager;
import com.moandjiezana.toml.Toml;
import java.io.File;
import java.util.Map;

public class FastHopperConfig {
    private final File file;
    private boolean enabled = true;
    private int amountPerCycle = 12;

    private FastHopperConfig(File file) {
        this.file = file;
    }

    public static FastHopperConfig load(File file) {
        FastHopperConfig config = new FastHopperConfig(file);
        if (!file.exists()) {
            config.save();
            return config;
        }
        Toml toml = ConfigManager.readToml(file);
        config.enabled = toml.getBoolean("enabled", true);
        // Default is 12. Using toml.getLong since Toml4j returns Long for integers.
        config.amountPerCycle = toml.getLong("amountPerCycle", 12L).intValue();
        
        return config;
    }

    public void save() {
        Map<String, Object> values = ConfigManager.newMap();
        values.put("enabled", this.enabled);
        values.put("amountPerCycle", this.amountPerCycle);
        ConfigManager.writeToml(this.file, values);
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public int getAmountPerCycle() {
        return this.amountPerCycle;
    }
}
