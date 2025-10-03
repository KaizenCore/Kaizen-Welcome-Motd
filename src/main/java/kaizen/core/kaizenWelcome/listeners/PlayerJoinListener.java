package kaizen.core.kaizenWelcome.listeners;

import kaizen.core.kaizenWelcome.KaizenWelcome;
import kaizen.core.kaizenWelcome.config.ConfigManager;
import kaizen.core.kaizenWelcome.formatters.MessageFormatter;
import kaizen.core.kaizenWelcome.utils.Permissions;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.Statistic;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.time.Duration;
import java.util.List;
import java.util.Random;

/**
 * Handles player join events for welcome messages
 */
public class PlayerJoinListener implements Listener {

    private final KaizenWelcome plugin;
    private final ConfigManager config;
    private final Random random = new Random();
    private int sequentialIndex = 0;

    public PlayerJoinListener(KaizenWelcome plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Remove default join message
        event.joinMessage(null);

        // Check if welcome messages are enabled
        if (!config.isWelcomeEnabled()) {
            return;
        }

        // Check if player has permission to view welcome messages
        if (!Permissions.has(player, Permissions.VIEW)) {
            return;
        }

        // Check if this is the player's first join
        boolean isFirstJoin = !player.hasPlayedBefore() || player.getStatistic(Statistic.LEAVE_GAME) == 0;

        // Schedule welcome message with delay
        int delay = config.getWelcomeDelay();

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (isFirstJoin && config.isFirstJoinEnabled()) {
                handleFirstJoin(player);
            } else {
                handleRegularJoin(player);
            }
        }, delay);
    }

    /**
     * Handles first-time join messages
     */
    private void handleFirstJoin(Player player) {
        // Send chat message
        if (config.getConfig().getBoolean("first-join.display.chat", true)) {
            List<String> messages = config.getFirstJoinChatMessage();
            for (String message : messages) {
                Component formatted = MessageFormatter.format(message, player);
                player.sendMessage(formatted);
            }
        }

        // Send title/subtitle
        if (config.getConfig().getBoolean("first-join.display.title", true)) {
            String titleText = config.getFirstJoinTitle();
            String subtitleText = config.getFirstJoinSubtitle();

            int fadeIn = config.getConfig().getInt("first-join.title.fade-in", 10);
            int stay = config.getConfig().getInt("first-join.title.stay", 100);
            int fadeOut = config.getConfig().getInt("first-join.title.fade-out", 20);

            Component title = MessageFormatter.format(titleText, player);
            Component subtitle = MessageFormatter.format(subtitleText, player);

            Title titleObj = Title.title(
                    title,
                    subtitle,
                    Title.Times.times(
                            Duration.ofMillis(fadeIn * 50L),
                            Duration.ofMillis(stay * 50L),
                            Duration.ofMillis(fadeOut * 50L)
                    )
            );
            player.showTitle(titleObj);
        }

        // Send action bar
        if (config.getConfig().getBoolean("first-join.display.actionbar", false)) {
            sendActionBar(player);
        }

        // Play sound
        if (config.getConfig().getBoolean("first-join.sound.enabled", true)) {
            try {
                String soundType = config.getConfig().getString("first-join.sound.type", "UI_TOAST_CHALLENGE_COMPLETE");
                float volume = (float) config.getConfig().getDouble("first-join.sound.volume", 1.0);
                float pitch = (float) config.getConfig().getDouble("first-join.sound.pitch", 1.0);

                Sound sound = Sound.valueOf(soundType);
                player.playSound(player.getLocation(), sound, volume, pitch);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid sound type in first-join configuration: " + e.getMessage());
            }
        }

        // Broadcast first join
        if (config.isFirstJoinBroadcastEnabled()) {
            String broadcastMessage = config.getFirstJoinBroadcastMessage();
            Component formatted = MessageFormatter.format(broadcastMessage, player);

            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!online.equals(player)) {
                    online.sendMessage(formatted);
                }
            }
        }
    }

    /**
     * Handles regular join messages
     */
    private void handleRegularJoin(Player player) {
        // Check for permission-based messages first
        if (config.isPermissionGroupsEnabled()) {
            ConfigurationSection groups = config.getConfig().getConfigurationSection("permission-groups.groups");
            if (groups != null) {
                for (String groupName : groups.getKeys(false)) {
                    String permission = groups.getString(groupName + ".permission");
                    if (permission != null && Permissions.has(player, permission)) {
                        sendPermissionGroupMessage(player, groupName);
                        return;
                    }
                }
            }
        }

        // Send regular welcome message
        sendRegularMessage(player);
    }

    /**
     * Sends permission group specific message
     */
    private void sendPermissionGroupMessage(Player player, String groupName) {
        ConfigurationSection group = config.getConfig().getConfigurationSection("permission-groups.groups." + groupName);
        if (group == null) {
            return;
        }

        // Send chat message
        List<String> chatMessages = group.getStringList("chat-message");
        if (!chatMessages.isEmpty()) {
            for (String message : chatMessages) {
                Component formatted = MessageFormatter.format(message, player);
                player.sendMessage(formatted);
            }
        }

        // Send title if configured
        ConfigurationSection titleSection = group.getConfigurationSection("title");
        if (titleSection != null) {
            String titleText = titleSection.getString("title", "");
            String subtitleText = titleSection.getString("subtitle", "");

            int fadeIn = titleSection.getInt("fade-in", 10);
            int stay = titleSection.getInt("stay", 70);
            int fadeOut = titleSection.getInt("fade-out", 20);

            Component title = MessageFormatter.format(titleText, player);
            Component subtitle = MessageFormatter.format(subtitleText, player);

            Title titleObj = Title.title(
                    title,
                    subtitle,
                    Title.Times.times(
                            Duration.ofMillis(fadeIn * 50L),
                            Duration.ofMillis(stay * 50L),
                            Duration.ofMillis(fadeOut * 50L)
                    )
            );
            player.showTitle(titleObj);
        }

        // Send action bar (use global setting)
        if (config.isActionBarEnabled()) {
            sendActionBar(player);
        }

        // Play sound
        if (config.isSoundEnabled()) {
            playWelcomeSound(player);
        }
    }

    /**
     * Sends regular welcome message
     */
    private void sendRegularMessage(Player player) {
        // Send chat message
        if (config.isChatEnabled()) {
            ConfigurationSection messagesSection = selectMessage();
            if (messagesSection != null) {
                List<String> content = messagesSection.getStringList("content");
                for (String line : content) {
                    Component formatted = MessageFormatter.format(line, player);
                    player.sendMessage(formatted);
                }
            }
        }

        // Send title
        if (config.isTitleEnabled()) {
            sendWelcomeTitle(player);
        }

        // Send action bar
        if (config.isActionBarEnabled()) {
            sendActionBar(player);
        }

        // Play sound
        if (config.isSoundEnabled()) {
            playWelcomeSound(player);
        }
    }

    /**
     * Selects a message based on selection mode
     */
    private ConfigurationSection selectMessage() {
        List<?> messages = config.getConfig().getList("welcome.messages");
        if (messages == null || messages.isEmpty()) {
            return null;
        }

        String mode = config.getSelectionMode();
        int index;

        switch (mode.toUpperCase()) {
            case "RANDOM":
                index = random.nextInt(messages.size());
                break;
            case "SEQUENTIAL":
                index = sequentialIndex % messages.size();
                sequentialIndex++;
                break;
            case "FIRST_ONLY":
            default:
                index = 0;
                break;
        }

        return config.getConfig().getConfigurationSection("welcome.messages." + index);
    }

    /**
     * Sends welcome title to player
     */
    private void sendWelcomeTitle(Player player) {
        List<?> titleMessages = config.getConfig().getList("welcome.title-messages");
        if (titleMessages == null || titleMessages.isEmpty()) {
            return;
        }

        // Select title based on selection mode
        String mode = config.getSelectionMode();
        int index = mode.equalsIgnoreCase("RANDOM") ? random.nextInt(titleMessages.size()) : 0;

        ConfigurationSection titleSection = config.getConfig().getConfigurationSection("welcome.title-messages." + index);
        if (titleSection == null) {
            return;
        }

        String titleText = titleSection.getString("title", "");
        String subtitleText = titleSection.getString("subtitle", "");
        int fadeIn = titleSection.getInt("fade-in", 10);
        int stay = titleSection.getInt("stay", 70);
        int fadeOut = titleSection.getInt("fade-out", 20);

        Component title = MessageFormatter.format(titleText, player);
        Component subtitle = MessageFormatter.format(subtitleText, player);

        Title titleObj = Title.title(
                title,
                subtitle,
                Title.Times.times(
                        Duration.ofMillis(fadeIn * 50L),
                        Duration.ofMillis(stay * 50L),
                        Duration.ofMillis(fadeOut * 50L)
                )
        );
        player.showTitle(titleObj);
    }

    /**
     * Sends action bar message to player
     */
    private void sendActionBar(Player player) {
        List<String> actionBarMessages = config.getConfig().getStringList("welcome.actionbar-messages");
        if (actionBarMessages.isEmpty()) {
            return;
        }

        String mode = config.getSelectionMode();
        int index = mode.equalsIgnoreCase("RANDOM") ? random.nextInt(actionBarMessages.size()) : 0;

        String message = actionBarMessages.get(index);
        Component formatted = MessageFormatter.format(message, player);
        player.sendActionBar(formatted);
    }

    /**
     * Plays welcome sound for player
     */
    private void playWelcomeSound(Player player) {
        try {
            String soundType = config.getSoundType();
            float volume = config.getSoundVolume();
            float pitch = config.getSoundPitch();

            Sound sound = Sound.valueOf(soundType);
            player.playSound(player.getLocation(), sound, volume, pitch);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid sound type in configuration: " + e.getMessage());
        }
    }
}
