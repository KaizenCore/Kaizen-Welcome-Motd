package kaizen.core.kaizenWelcome;

import kaizen.core.kaizenWelcome.commands.KWelcomeCommand;
import kaizen.core.kaizenWelcome.config.ConfigManager;
import kaizen.core.kaizenWelcome.formatters.GradientPresets;
import kaizen.core.kaizenWelcome.gui.FirstJoinGUI;
import kaizen.core.kaizenWelcome.gui.GradientGUI;
import kaizen.core.kaizenWelcome.gui.MainGUI;
import kaizen.core.kaizenWelcome.gui.MessageEditGUI;
import kaizen.core.kaizenWelcome.gui.MOTDGUI;
import kaizen.core.kaizenWelcome.gui.WelcomeMessageGUI;
import kaizen.core.kaizenWelcome.listeners.ChatInputListener;
import kaizen.core.kaizenWelcome.listeners.PlayerJoinListener;
import kaizen.core.kaizenWelcome.listeners.ServerListPingListener;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class KaizenWelcome extends JavaPlugin {

    private ConfigManager configManager;
    private GradientPresets gradientPresets;
    private java.io.File customDataFolder;

    public java.io.File getCustomDataFolder() {
        if (customDataFolder == null) {
            // Create custom data folder: plugins/kaizen/kaizenwelcome/
            customDataFolder = new java.io.File(getDataFolder().getParentFile(), "kaizen/kaizenwelcome");
            if (!customDataFolder.exists()) {
                customDataFolder.mkdirs();
            }
        }
        return customDataFolder;
    }

    @Override
    public void onEnable() {
        // Initialize custom data folder
        getCustomDataFolder();

        // Initialize configuration
        configManager = new ConfigManager(this);

        // Initialize gradient presets
        gradientPresets = new GradientPresets(this, configManager);

        // Set gradient presets for MessageFormatter
        kaizen.core.kaizenWelcome.formatters.MessageFormatter.setGradientPresets(gradientPresets);

        // Register event listeners
        registerListeners();

        // Register commands
        registerCommands();

        // Log startup message
        Component startupMessage = Component.text()
                .append(Component.text("[KaizenWelcome] ", NamedTextColor.GOLD))
                .append(Component.text("Plugin enabled successfully!", NamedTextColor.GREEN))
                .build();

        Bukkit.getConsoleSender().sendMessage(startupMessage);

        // Check for updates if enabled
        if (configManager.shouldCheckUpdates()) {
            getLogger().info("Update checking is enabled. (Feature coming soon)");
        }
    }

    @Override
    public void onDisable() {
        // Log shutdown message
        Component shutdownMessage = Component.text()
                .append(Component.text("[KaizenWelcome] ", NamedTextColor.GOLD))
                .append(Component.text("Plugin disabled.", NamedTextColor.YELLOW))
                .build();

        Bukkit.getConsoleSender().sendMessage(shutdownMessage);
    }

    /**
     * Registers all event listeners
     */
    private void registerListeners() {
        // Register join listener
        getServer().getPluginManager().registerEvents(
                new PlayerJoinListener(this, configManager),
                this
        );

        // Register MOTD listener
        getServer().getPluginManager().registerEvents(
                new ServerListPingListener(this, configManager),
                this
        );

        // Register chat input listener
        getServer().getPluginManager().registerEvents(
                new ChatInputListener(),
                this
        );

        // Register GUI listeners
        MainGUI.registerListener(this);
        GradientGUI.registerListener(this, configManager);
        WelcomeMessageGUI.registerListener(this, configManager);
        MOTDGUI.registerListener(this, configManager);
        MessageEditGUI.registerListener(this, configManager);
        FirstJoinGUI.registerListener(this, configManager);

        getLogger().info("Event listeners registered.");
    }

    /**
     * Registers all commands
     */
    private void registerCommands() {
        PluginCommand kwelcomeCmd = getCommand("kwelcome");
        if (kwelcomeCmd != null) {
            KWelcomeCommand commandHandler = new KWelcomeCommand(this, configManager);
            kwelcomeCmd.setExecutor(commandHandler);
            kwelcomeCmd.setTabCompleter(commandHandler);
            getLogger().info("Commands registered.");
        } else {
            getLogger().warning("Failed to register /kwelcome command!");
        }
    }

    /**
     * Gets the configuration manager
     */
    public ConfigManager getConfigManager() {
        return configManager;
    }

    /**
     * Gets the gradient presets manager
     */
    public GradientPresets getGradientPresets() {
        return gradientPresets;
    }

    /**
     * Saves the configuration to the custom data folder
     */
    @Override
    public void saveConfig() {
        configManager.saveConfig();
    }
}

