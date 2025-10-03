package kaizen.core.kaizenWelcome.utils;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility class for replacing placeholders in messages
 */
public class PlaceholderUtil {

    /**
     * Replaces all placeholders in the given text for the specified player
     */
    public static String replacePlaceholders(String text, Player player) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        // Player-specific placeholders
        text = text.replace("%player%", player.getName());
        text = text.replace("%displayname%", player.getDisplayName());
        text = text.replace("%world%", player.getWorld().getName());

        // Player statistics
        int joinCount = player.getStatistic(Statistic.LEAVE_GAME) + 1;
        text = text.replace("%join_count%", String.valueOf(joinCount));

        // Server placeholders
        text = text.replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()));
        text = text.replace("%max%", String.valueOf(Bukkit.getMaxPlayers()));
        text = text.replace("%total_players%", String.valueOf(Bukkit.getOfflinePlayers().length));

        // Time placeholders
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date now = new Date();
        text = text.replace("%time%", timeFormat.format(now));
        text = text.replace("%date%", dateFormat.format(now));

        return text;
    }

    /**
     * Replaces placeholders in text without a specific player context
     */
    public static String replacePlaceholders(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        // Server placeholders
        text = text.replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()));
        text = text.replace("%max%", String.valueOf(Bukkit.getMaxPlayers()));
        text = text.replace("%total_players%", String.valueOf(Bukkit.getOfflinePlayers().length));

        // Time placeholders
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date now = new Date();
        text = text.replace("%time%", timeFormat.format(now));
        text = text.replace("%date%", dateFormat.format(now));

        return text;
    }
}
