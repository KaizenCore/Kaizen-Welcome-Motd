package kaizen.core.kaizenWelcome.formatters;

import kaizen.core.kaizenWelcome.KaizenWelcome;
import kaizen.core.kaizenWelcome.config.ConfigManager;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Manages gradient presets from configuration
 */
public class GradientPresets {

    private final KaizenWelcome plugin;
    private final ConfigManager configManager;
    private final Map<String, String[]> presets = new HashMap<>();

    public GradientPresets(KaizenWelcome plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        loadPresets();
    }

    /**
     * Loads gradient presets from configuration
     */
    public void loadPresets() {
        presets.clear();

        ConfigurationSection section = configManager.getConfig().getConfigurationSection("gradient-presets");
        if (section == null) {
            return;
        }

        for (String key : section.getKeys(false)) {
            String value = section.getString(key);
            if (value != null && !value.isEmpty()) {
                // Split by : to get individual colors
                String[] colors = value.split(":");
                presets.put(key.toLowerCase(), colors);
            }
        }
    }

    /**
     * Gets a gradient preset by name
     */
    public String[] getPreset(String name) {
        return presets.get(name.toLowerCase());
    }

    /**
     * Checks if a preset exists
     */
    public boolean hasPreset(String name) {
        return presets.containsKey(name.toLowerCase());
    }

    /**
     * Gets all preset names
     */
    public Set<String> getPresetNames() {
        return presets.keySet();
    }

    /**
     * Applies a preset to text
     */
    public String applyPreset(String presetName, String text) {
        String[] colors = getPreset(presetName);
        if (colors == null || colors.length == 0) {
            return text;
        }

        return MessageFormatter.createMultiGradient(text, colors);
    }

    /**
     * Gets a preset as a formatted gradient string
     */
    public String getPresetGradient(String name) {
        String[] colors = getPreset(name);
        if (colors == null || colors.length == 0) {
            return "";
        }

        StringBuilder gradient = new StringBuilder("<gradient");
        for (String color : colors) {
            gradient.append(":").append(color);
        }
        gradient.append(">");
        return gradient.toString();
    }

    /**
     * Reloads presets from configuration
     */
    public void reload() {
        loadPresets();
    }
}
