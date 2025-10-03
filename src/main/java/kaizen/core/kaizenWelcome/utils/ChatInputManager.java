package kaizen.core.kaizenWelcome.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Manages chat-based input for GUI editing
 */
public class ChatInputManager {

    private static final Map<UUID, InputSession> sessions = new HashMap<>();

    public static class InputSession {
        private final Consumer<String> callback;
        private final String prompt;
        private final boolean allowCancel;

        public InputSession(String prompt, Consumer<String> callback, boolean allowCancel) {
            this.prompt = prompt;
            this.callback = callback;
            this.allowCancel = allowCancel;
        }

        public Consumer<String> getCallback() {
            return callback;
        }

        public String getPrompt() {
            return prompt;
        }

        public boolean isAllowCancel() {
            return allowCancel;
        }
    }

    /**
     * Starts a chat input session for a player
     */
    public static void startInput(Player player, String prompt, Consumer<String> callback) {
        startInput(player, prompt, callback, true);
    }

    /**
     * Starts a chat input session for a player
     */
    public static void startInput(Player player, String prompt, Consumer<String> callback, boolean allowCancel) {
        InputSession session = new InputSession(prompt, callback, allowCancel);
        sessions.put(player.getUniqueId(), session);

        player.sendMessage(Component.text("═══════════════════════════", NamedTextColor.DARK_GRAY));
        player.sendMessage(Component.text(prompt, NamedTextColor.GOLD));
        player.sendMessage(Component.empty());
        if (allowCancel) {
            player.sendMessage(Component.text("Type 'cancel' to cancel", NamedTextColor.GRAY));
        }
        player.sendMessage(Component.text("═══════════════════════════", NamedTextColor.DARK_GRAY));
    }

    /**
     * Processes chat input from a player
     * Returns true if the input was handled by a session
     */
    public static boolean handleInput(Player player, String input) {
        InputSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            return false;
        }

        // Check for cancel
        if (session.isAllowCancel() && input.equalsIgnoreCase("cancel")) {
            sessions.remove(player.getUniqueId());
            player.sendMessage(Component.text("Input cancelled.", NamedTextColor.YELLOW));
            return true;
        }

        // Process input
        sessions.remove(player.getUniqueId());
        session.getCallback().accept(input);
        return true;
    }

    /**
     * Checks if a player has an active input session
     */
    public static boolean hasSession(Player player) {
        return sessions.containsKey(player.getUniqueId());
    }

    /**
     * Cancels an input session
     */
    public static void cancelSession(Player player) {
        sessions.remove(player.getUniqueId());
    }

    /**
     * Clears all sessions
     */
    public static void clearAllSessions() {
        sessions.clear();
    }
}
