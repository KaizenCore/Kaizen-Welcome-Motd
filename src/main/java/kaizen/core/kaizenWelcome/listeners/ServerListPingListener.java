package kaizen.core.kaizenWelcome.listeners;

import kaizen.core.kaizenWelcome.KaizenWelcome;
import kaizen.core.kaizenWelcome.config.ConfigManager;
import kaizen.core.kaizenWelcome.formatters.MessageFormatter;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;

import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Handles server list ping events for custom MOTD
 */
public class ServerListPingListener implements Listener {

    private final KaizenWelcome plugin;
    private final ConfigManager config;
    private final Random random = new Random();
    private int sequentialIndex = 0;

    public ServerListPingListener(KaizenWelcome plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
    }

    @EventHandler
    public void onServerListPing(ServerListPingEvent event) {
        if (!config.isMOTDEnabled()) {
            return;
        }

        Map<?, ?> motdMessage = selectMOTD();
        if (motdMessage == null) {
            return;
        }

        String line1 = motdMessage.get("line1") != null ? motdMessage.get("line1").toString() : "";
        String line2 = motdMessage.get("line2") != null ? motdMessage.get("line2").toString() : "";

        // Format lines with placeholders and MiniMessage
        Component line1Component = MessageFormatter.format(line1);
        Component line2Component = MessageFormatter.format(line2);

        // Combine lines with newline
        Component motd = Component.text()
                .append(line1Component)
                .append(Component.newline())
                .append(line2Component)
                .build();

        event.motd(motd);
    }

    /**
     * Selects a MOTD message based on rotation mode
     */
    private Map<?, ?> selectMOTD() {
        @SuppressWarnings("unchecked")
        List<Map<?, ?>> messages = (List<Map<?, ?>>) config.getConfig().getList("motd.messages");

        if (messages == null || messages.isEmpty()) {
            return null;
        }

        String mode = config.getMOTDRotationMode();
        int index;

        switch (mode.toUpperCase()) {
            case "RANDOM":
                index = random.nextInt(messages.size());
                break;
            case "SEQUENTIAL":
                index = sequentialIndex % messages.size();
                sequentialIndex++;
                break;
            default:
                index = 0;
                break;
        }

        return messages.get(index);
    }
}
