package kaizen.core.kaizenWelcome.utils;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Centralized permission node constants and utility methods
 */
public class Permissions {

    // Base permission
    public static final String BASE = "kwelcome";

    // View permissions
    public static final String VIEW = BASE + ".view";

    // Edit permissions
    public static final String EDIT = BASE + ".edit";

    // GUI access
    public static final String GUI = BASE + ".gui";
    public static final String GUI_EDIT = BASE + ".gui.edit";

    // Reload permission
    public static final String RELOAD = BASE + ".reload";

    // Command permissions
    public static final String COMMAND = BASE + ".command";
    public static final String COMMAND_SET = BASE + ".command.set";
    public static final String COMMAND_PREVIEW = BASE + ".command.preview";

    // Admin permission (grants all)
    public static final String ADMIN = BASE + ".admin";

    // Group permissions (prefix)
    public static final String GROUP_PREFIX = BASE + ".group.";

    /**
     * Checks if a sender has the specified permission
     */
    public static boolean has(CommandSender sender, String permission) {
        return sender.hasPermission(permission) || sender.hasPermission(ADMIN);
    }

    /**
     * Checks if a player has the specified permission
     */
    public static boolean has(Player player, String permission) {
        return player.hasPermission(permission) || player.hasPermission(ADMIN);
    }

    /**
     * Gets the group permission node for a specific group
     */
    public static String getGroupPermission(String group) {
        return GROUP_PREFIX + group;
    }

    /**
     * Checks if a player has a specific group permission
     */
    public static boolean hasGroup(Player player, String group) {
        return has(player, getGroupPermission(group));
    }
}
