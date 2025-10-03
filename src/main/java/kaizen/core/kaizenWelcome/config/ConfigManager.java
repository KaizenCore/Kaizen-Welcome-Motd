package kaizen.core.kaizenWelcome.config;

import kaizen.core.kaizenWelcome.KaizenWelcome;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;

/**
 * Manages plugin configuration loading and access
 */
public class ConfigManager {
    private final KaizenWelcome plugin;
    private FileConfiguration config;
    private File configFile;

    public ConfigManager(KaizenWelcome plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    /**
     * Loads or reloads the configuration file
     */
    public void loadConfig() {
        // Use custom data folder
        File dataFolder = plugin.getCustomDataFolder();
        configFile = new File(dataFolder, "config.yml");

        // Create default config if it doesn't exist
        if (!configFile.exists()) {
            try {
                InputStream defaultConfig = plugin.getResource("config.yml");
                if (defaultConfig != null) {
                    Files.copy(defaultConfig, configFile.toPath());
                    defaultConfig.close();
                }
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create default config file!");
                e.printStackTrace();
            }
        }

        // Load the configuration
        this.config = YamlConfiguration.loadConfiguration(configFile);
    }

    /**
     * Reloads the configuration
     */
    public void reload() {
        loadConfig();
    }

    /**
     * Saves the configuration to file
     */
    public void saveConfig() {
        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save config file!");
            e.printStackTrace();
        }
    }

    /**
     * Gets the raw configuration object
     */
    public FileConfiguration getConfig() {
        return config;
    }

    // Welcome Messages
    public boolean isWelcomeEnabled() {
        return config.getBoolean("welcome.enabled", true);
    }

    public int getWelcomeDelay() {
        return config.getInt("welcome.delay", 20);
    }

    public String getSelectionMode() {
        return config.getString("welcome.selection-mode", "RANDOM");
    }

    public boolean isChatEnabled() {
        return config.getBoolean("welcome.display.chat", true);
    }

    public boolean isTitleEnabled() {
        return config.getBoolean("welcome.display.title", true);
    }

    public boolean isSubtitleEnabled() {
        return config.getBoolean("welcome.display.subtitle", true);
    }

    public boolean isActionBarEnabled() {
        return config.getBoolean("welcome.display.actionbar", false);
    }

    public boolean isSoundEnabled() {
        return config.getBoolean("welcome.sound.enabled", true);
    }

    public String getSoundType() {
        return config.getString("welcome.sound.type", "ENTITY_PLAYER_LEVELUP");
    }

    public float getSoundVolume() {
        return (float) config.getDouble("welcome.sound.volume", 1.0);
    }

    public float getSoundPitch() {
        return (float) config.getDouble("welcome.sound.pitch", 1.0);
    }

    // First Join
    public boolean isFirstJoinEnabled() {
        return config.getBoolean("first-join.enabled", true);
    }

    public boolean shouldOverrideStandard() {
        return config.getBoolean("first-join.override-standard", true);
    }

    public boolean isFirstJoinBroadcastEnabled() {
        return config.getBoolean("first-join.broadcast.enabled", true);
    }

    public String getFirstJoinBroadcastMessage() {
        return config.getString("first-join.broadcast.message", "");
    }

    public List<String> getFirstJoinChatMessage() {
        return config.getStringList("first-join.chat-message");
    }

    public String getFirstJoinTitle() {
        return config.getString("first-join.title.title", "");
    }

    public String getFirstJoinSubtitle() {
        return config.getString("first-join.title.subtitle", "");
    }

    // MOTD
    public boolean isMOTDEnabled() {
        return config.getBoolean("motd.enabled", true);
    }

    public String getMOTDRotationMode() {
        return config.getString("motd.rotation-mode", "SEQUENTIAL");
    }

    // Permission Groups
    public boolean isPermissionGroupsEnabled() {
        return config.getBoolean("permission-groups.enabled", true);
    }

    // Settings
    public boolean shouldCheckUpdates() {
        return config.getBoolean("settings.check-updates", true);
    }

    public boolean isMetricsEnabled() {
        return config.getBoolean("settings.metrics", true);
    }

    public boolean isDebugMode() {
        return config.getBoolean("settings.debug", false);
    }

    /**
     * Gets a gradient preset by name
     */
    public String getGradientPreset(String name) {
        return config.getString("gradient-presets." + name, "");
    }
}
