package kaizen.core.kaizenWelcome.listeners;

import kaizen.core.kaizenWelcome.utils.ChatInputManager;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Handles chat input for GUI editing
 */
public class ChatInputListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();

        // Check if player has an active input session
        if (ChatInputManager.hasSession(player)) {
            event.setCancelled(true);

            // Get the message text
            String message = PlainTextComponentSerializer.plainText().serialize(event.message());

            // Handle the input (this will run async, which is fine)
            ChatInputManager.handleInput(player, message);
        }
    }
}
