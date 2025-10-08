package kaizen.core.kaizenWelcome.gui;

import kaizen.core.kaizenWelcome.KaizenWelcome;
import kaizen.core.kaizenWelcome.config.ConfigManager;
import kaizen.core.kaizenWelcome.formatters.MessageFormatter;
import kaizen.core.kaizenWelcome.utils.ChatInputManager;
import kaizen.core.kaizenWelcome.utils.Permissions;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

/**
 * GUI for editing individual message lines
 */
public class MessageEditGUI implements Listener {

    private final KaizenWelcome plugin;
    private final ConfigManager config;
    private final Player player;
    private final Inventory inventory;
    private final String messageType; // "welcome" or "motd"

    private static final Map<UUID, MessageEditGUI> openEditGUIs = new HashMap<>();

    public MessageEditGUI(KaizenWelcome plugin, ConfigManager config, Player player, String messageType) {
        this.plugin = plugin;
        this.config = config;
        this.player = player;
        this.messageType = messageType;

        if (player != null) {
            Component title = MessageFormatter.format("<gradient:gold:yellow>Edit " + capitalize(messageType) + " Messages</gradient>");
            this.inventory = Bukkit.createInventory(null, 54, title);
            setupItems();
        } else {
            this.inventory = null;
        }
    }

    private void setupItems() {
        int slot = 0;

        if (messageType.equals("motd")) {
            // ═══════════════ HEADER ═══════════════
            ItemStack headerItem = new ItemStack(Material.MAP);
            ItemMeta headerMeta = headerItem.getItemMeta();
            headerMeta.displayName(MessageFormatter.format("<gradient:aqua:blue><bold>Edit MOTD Messages</bold></gradient>"));
            List<Component> headerLore = new ArrayList<>();
            headerLore.add(Component.empty());
            headerLore.add(Component.text("Click any line to edit", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            headerLore.add(Component.text("Each MOTD has 2 lines", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
            headerMeta.lore(headerLore);
            headerItem.setItemMeta(headerMeta);
            inventory.setItem(4, headerItem);

            // Show MOTD messages - read from list
            int messageCount = 0;
            slot = 10; // Start at row 2 for better spacing

            @SuppressWarnings("unchecked")
            List<Map<?, ?>> messages = (List<Map<?, ?>>) config.getConfig().getList("motd.messages");

            if (messages != null && !messages.isEmpty()) {
                for (int i = 0; i < messages.size() && slot < 45; i++) {
                    Map<?, ?> message = messages.get(i);
                    messageCount++;

                    String line1 = message.get("line1") != null ? message.get("line1").toString() : "";
                    String line2 = message.get("line2") != null ? message.get("line2").toString() : "";

                    // Header for each MOTD
                    ItemStack motdHeader = new ItemStack(Material.BOOK);
                    ItemMeta motdHeaderMeta = motdHeader.getItemMeta();
                    motdHeaderMeta.displayName(Component.text("━━━ MOTD " + (i + 1) + " ━━━", NamedTextColor.AQUA)
                            .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
                    List<Component> headerLore2 = new ArrayList<>();
                    headerLore2.add(Component.empty());
                    headerLore2.add(Component.text("2 lines total", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                    motdHeaderMeta.lore(headerLore2);
                    motdHeader.setItemMeta(motdHeaderMeta);
                    inventory.setItem(slot++, motdHeader);

                    // Line 1 item
                    ItemStack item1 = new ItemStack(Material.PAPER);
                    ItemMeta meta1 = item1.getItemMeta();
                    meta1.displayName(Component.text("  📄 Line 1", NamedTextColor.GOLD)
                            .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

                    List<Component> lore1 = new ArrayList<>();
                    lore1.add(Component.empty());
                    lore1.add(Component.text("Current:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                    if (!line1.isEmpty()) {
                        lore1.add(MessageFormatter.format(line1, player).decoration(TextDecoration.ITALIC, false));
                    } else {
                        lore1.add(Component.text("(empty)", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
                    }
                    lore1.add(Component.empty());
                    lore1.add(Component.text("▶ Click to edit", NamedTextColor.YELLOW)
                            .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
                    meta1.lore(lore1);
                    item1.setItemMeta(meta1);
                    inventory.setItem(slot++, item1);

                    // Line 2 item
                    ItemStack item2 = new ItemStack(Material.PAPER);
                    ItemMeta meta2 = item2.getItemMeta();
                    meta2.displayName(Component.text("  📄 Line 2", NamedTextColor.AQUA)
                            .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

                    List<Component> lore2 = new ArrayList<>();
                    lore2.add(Component.empty());
                    lore2.add(Component.text("Current:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                    if (!line2.isEmpty()) {
                        lore2.add(MessageFormatter.format(line2, player).decoration(TextDecoration.ITALIC, false));
                    } else {
                        lore2.add(Component.text("(empty)", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
                    }
                    lore2.add(Component.empty());
                    lore2.add(Component.text("▶ Click to edit", NamedTextColor.YELLOW)
                            .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
                    meta2.lore(lore2);
                    item2.setItemMeta(meta2);
                    inventory.setItem(slot++, item2);

                    // Add spacing between MOTDs
                    slot++;
                }
            }

            // If no messages found, show a notice
            if (messageCount == 0) {
                ItemStack noMessages = new ItemStack(Material.BARRIER);
                ItemMeta noMessagesMeta = noMessages.getItemMeta();
                noMessagesMeta.displayName(Component.text("✗ No MOTD Messages", NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
                List<Component> noMessagesLore = new ArrayList<>();
                noMessagesLore.add(Component.empty());
                noMessagesLore.add(Component.text("No messages configured", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                noMessagesLore.add(Component.text("in config.yml", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                noMessagesLore.add(Component.empty());
                noMessagesLore.add(Component.text("Add messages in the", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
                noMessagesLore.add(Component.text("motd.messages section", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
                noMessagesMeta.lore(noMessagesLore);
                noMessages.setItemMeta(noMessagesMeta);
                inventory.setItem(22, noMessages);
            }
        } else if (messageType.equals("welcome")) {
            // Show Welcome messages - read from list
            int messageCount = 0;

            @SuppressWarnings("unchecked")
            List<Map<?, ?>> messages = (List<Map<?, ?>>) config.getConfig().getList("welcome.messages");

            // Debug logging
            if (config.getConfig().getBoolean("settings.debug", false)) {
                plugin.getLogger().info("Loading welcome messages - found: " + (messages != null ? messages.size() : "null"));
            }

            if (messages != null && !messages.isEmpty()) {
                for (int i = 0; i < messages.size() && slot < 45; i++) {
                    Map<?, ?> message = messages.get(i);

                    @SuppressWarnings("unchecked")
                    List<String> contentLines = (List<String>) message.get("content");

                    if (contentLines != null && !contentLines.isEmpty()) {
                        messageCount++;

                        // Create a header item for each message
                        ItemStack headerItem = new ItemStack(Material.BOOK);
                        ItemMeta headerMeta = headerItem.getItemMeta();
                        headerMeta.displayName(Component.text("Message " + (i + 1), NamedTextColor.GOLD)
                                .decoration(TextDecoration.ITALIC, false)
                                .decoration(TextDecoration.BOLD, true));
                        List<Component> headerLore = new ArrayList<>();
                        headerLore.add(Component.empty());
                        headerLore.add(Component.text(contentLines.size() + " lines", NamedTextColor.GRAY)
                                .decoration(TextDecoration.ITALIC, false));
                        headerMeta.lore(headerLore);
                        headerItem.setItemMeta(headerMeta);
                        inventory.setItem(slot++, headerItem);

                        // Create items for each line in the message
                        for (int lineNum = 0; lineNum < contentLines.size() && slot < 45; lineNum++) {
                            String line = contentLines.get(lineNum);

                            ItemStack lineItem = new ItemStack(Material.PAPER);
                            ItemMeta lineMeta = lineItem.getItemMeta();
                            lineMeta.displayName(Component.text("  Line " + (lineNum + 1), NamedTextColor.AQUA)
                                    .decoration(TextDecoration.ITALIC, false));

                            List<Component> lineLore = new ArrayList<>();
                            lineLore.add(Component.empty());
                            lineLore.add(Component.text("Current:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                            if (!line.isEmpty()) {
                                lineLore.add(MessageFormatter.format(line, player).decoration(TextDecoration.ITALIC, false));
                            } else {
                                lineLore.add(Component.text("(empty)", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
                            }
                            lineLore.add(Component.empty());
                            lineLore.add(Component.text("Click to edit", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
                            lineMeta.lore(lineLore);
                            lineItem.setItemMeta(lineMeta);
                            inventory.setItem(slot++, lineItem);
                        }
                    }
                }
            }

            // If no messages found, show a notice
            if (messageCount == 0) {
                ItemStack noMessages = new ItemStack(Material.BARRIER);
                ItemMeta noMessagesMeta = noMessages.getItemMeta();
                noMessagesMeta.displayName(Component.text("No welcome messages found!", NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
                List<Component> noMessagesLore = new ArrayList<>();
                noMessagesLore.add(Component.empty());
                noMessagesLore.add(Component.text("Messages might be missing or empty", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                noMessagesLore.add(Component.empty());
                noMessagesLore.add(Component.text("Solutions:", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
                noMessagesLore.add(Component.text("• Check config.yml format", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                noMessagesLore.add(Component.text("• Try /kwelcome reload", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                noMessagesLore.add(Component.text("• Ensure messages have content", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                noMessagesMeta.lore(noMessagesLore);
                noMessages.setItemMeta(noMessagesMeta);
                inventory.setItem(13, noMessages);

                // Log for debugging
                plugin.getLogger().warning("No welcome messages found in config! Messages list: " +
                    (messages == null ? "null" : messages.size() + " entries"));
            }
        } else if (messageType.equals("firstjoin")) {
            // Show First Join messages
            slot = 0;

            // Chat Message Section
            ItemStack chatHeaderItem = new ItemStack(Material.BOOK);
            ItemMeta chatHeaderMeta = chatHeaderItem.getItemMeta();
            chatHeaderMeta.displayName(Component.text("Chat Messages", NamedTextColor.GOLD)
                    .decoration(TextDecoration.ITALIC, false)
                    .decoration(TextDecoration.BOLD, true));
            List<Component> chatHeaderLore = new ArrayList<>();
            chatHeaderLore.add(Component.empty());
            chatHeaderLore.add(Component.text("Messages shown in chat", NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false));
            chatHeaderMeta.lore(chatHeaderLore);
            chatHeaderItem.setItemMeta(chatHeaderMeta);
            inventory.setItem(slot++, chatHeaderItem);

            List<String> chatMessages = config.getFirstJoinChatMessage();
            for (int i = 0; i < chatMessages.size() && slot < 45; i++) {
                String line = chatMessages.get(i);

                ItemStack lineItem = new ItemStack(Material.PAPER);
                ItemMeta lineMeta = lineItem.getItemMeta();
                lineMeta.displayName(Component.text("  Chat Line " + (i + 1), NamedTextColor.AQUA)
                        .decoration(TextDecoration.ITALIC, false));

                List<Component> lineLore = new ArrayList<>();
                lineLore.add(Component.empty());
                lineLore.add(Component.text("Current:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                if (!line.isEmpty()) {
                    lineLore.add(MessageFormatter.format(line, player).decoration(TextDecoration.ITALIC, false));
                } else {
                    lineLore.add(Component.text("(empty)", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
                }
                lineLore.add(Component.empty());
                lineLore.add(Component.text("Click to edit", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
                lineMeta.lore(lineLore);
                lineItem.setItemMeta(lineMeta);
                inventory.setItem(slot++, lineItem);
            }

            // Title Section
            slot = Math.max(slot, 18); // Start at row 2
            ItemStack titleHeaderItem = new ItemStack(Material.BOOK);
            ItemMeta titleHeaderMeta = titleHeaderItem.getItemMeta();
            titleHeaderMeta.displayName(Component.text("Title Messages", NamedTextColor.LIGHT_PURPLE)
                    .decoration(TextDecoration.ITALIC, false)
                    .decoration(TextDecoration.BOLD, true));
            List<Component> titleHeaderLore = new ArrayList<>();
            titleHeaderLore.add(Component.empty());
            titleHeaderLore.add(Component.text("Title and subtitle shown", NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false));
            titleHeaderMeta.lore(titleHeaderLore);
            titleHeaderItem.setItemMeta(titleHeaderMeta);
            inventory.setItem(slot++, titleHeaderItem);

            // Title
            String titleText = config.getFirstJoinTitle();
            ItemStack titleItem = new ItemStack(Material.PAPER);
            ItemMeta titleMeta = titleItem.getItemMeta();
            titleMeta.displayName(Component.text("  Title", NamedTextColor.AQUA)
                    .decoration(TextDecoration.ITALIC, false));
            List<Component> titleLore = new ArrayList<>();
            titleLore.add(Component.empty());
            titleLore.add(Component.text("Current:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            if (!titleText.isEmpty()) {
                titleLore.add(MessageFormatter.format(titleText, player).decoration(TextDecoration.ITALIC, false));
            } else {
                titleLore.add(Component.text("(empty)", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
            }
            titleLore.add(Component.empty());
            titleLore.add(Component.text("Click to edit", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            titleMeta.lore(titleLore);
            titleItem.setItemMeta(titleMeta);
            inventory.setItem(slot++, titleItem);

            // Subtitle
            String subtitleText = config.getFirstJoinSubtitle();
            ItemStack subtitleItem = new ItemStack(Material.PAPER);
            ItemMeta subtitleMeta = subtitleItem.getItemMeta();
            subtitleMeta.displayName(Component.text("  Subtitle", NamedTextColor.AQUA)
                    .decoration(TextDecoration.ITALIC, false));
            List<Component> subtitleLore = new ArrayList<>();
            subtitleLore.add(Component.empty());
            subtitleLore.add(Component.text("Current:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            if (!subtitleText.isEmpty()) {
                subtitleLore.add(MessageFormatter.format(subtitleText, player).decoration(TextDecoration.ITALIC, false));
            } else {
                subtitleLore.add(Component.text("(empty)", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
            }
            subtitleLore.add(Component.empty());
            subtitleLore.add(Component.text("Click to edit", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            subtitleMeta.lore(subtitleLore);
            subtitleItem.setItemMeta(subtitleMeta);
            inventory.setItem(slot++, subtitleItem);

            // Broadcast Section
            slot = Math.max(slot, 27); // Start at row 3
            ItemStack broadcastHeaderItem = new ItemStack(Material.BOOK);
            ItemMeta broadcastHeaderMeta = broadcastHeaderItem.getItemMeta();
            broadcastHeaderMeta.displayName(Component.text("Broadcast Message", NamedTextColor.RED)
                    .decoration(TextDecoration.ITALIC, false)
                    .decoration(TextDecoration.BOLD, true));
            List<Component> broadcastHeaderLore = new ArrayList<>();
            broadcastHeaderLore.add(Component.empty());
            broadcastHeaderLore.add(Component.text("Announced to all players", NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false));
            broadcastHeaderMeta.lore(broadcastHeaderLore);
            broadcastHeaderItem.setItemMeta(broadcastHeaderMeta);
            inventory.setItem(slot++, broadcastHeaderItem);

            // Broadcast message
            String broadcastText = config.getFirstJoinBroadcastMessage();
            ItemStack broadcastItem = new ItemStack(Material.PAPER);
            ItemMeta broadcastMeta = broadcastItem.getItemMeta();
            broadcastMeta.displayName(Component.text("  Broadcast Text", NamedTextColor.AQUA)
                    .decoration(TextDecoration.ITALIC, false));
            List<Component> broadcastLore = new ArrayList<>();
            broadcastLore.add(Component.empty());
            broadcastLore.add(Component.text("Current:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            if (!broadcastText.isEmpty()) {
                broadcastLore.add(MessageFormatter.format(broadcastText, player).decoration(TextDecoration.ITALIC, false));
            } else {
                broadcastLore.add(Component.text("(empty)", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
            }
            broadcastLore.add(Component.empty());
            broadcastLore.add(Component.text("Click to edit", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            broadcastMeta.lore(broadcastLore);
            broadcastItem.setItemMeta(broadcastMeta);
            inventory.setItem(slot++, broadcastItem);
        }

        // Info item
        ItemStack infoItem = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.displayName(Component.text("ⓘ Formatting Help", NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

        List<Component> infoLore = new ArrayList<>();
        infoLore.add(Component.empty());

        if (messageType.equals("motd")) {
            infoLore.add(Component.text("💡 MOTD Tips:", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
            infoLore.add(Component.text("Keep it simple!", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            infoLore.add(Component.empty());
            infoLore.add(Component.text("Complex formatting may", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
            infoLore.add(Component.text("not work in server list", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
            infoLore.add(Component.empty());
            infoLore.add(Component.text("Placeholders:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            infoLore.add(Component.text("%online%, %max%", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        } else {
            infoLore.add(Component.text("MiniMessage Format:", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
            infoLore.add(Component.text("<gradient:color1:color2>text</gradient>", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            infoLore.add(Component.text("<rainbow>text</rainbow>", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            infoLore.add(Component.text("<bold>text</bold>", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            infoLore.add(Component.empty());
            infoLore.add(Component.text("Placeholders:", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
            infoLore.add(Component.text("%player%, %online%, etc.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        }

        infoMeta.lore(infoLore);
        infoItem.setItemMeta(infoMeta);
        inventory.setItem(53, infoItem);

        // Back button
        ItemStack backItem = new ItemStack(Material.ARROW);
        ItemMeta backMeta = backItem.getItemMeta();
        backMeta.displayName(Component.text("« Back", NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        backItem.setItemMeta(backMeta);
        inventory.setItem(49, backItem);

        // Fill empty slots with borders
        ItemStack borderItem;
        if (messageType.equals("motd")) {
            borderItem = new ItemStack(Material.LIGHT_BLUE_STAINED_GLASS_PANE);
        } else if (messageType.equals("welcome")) {
            borderItem = new ItemStack(Material.YELLOW_STAINED_GLASS_PANE);
        } else if (messageType.equals("firstjoin")) {
            borderItem = new ItemStack(Material.LIME_STAINED_GLASS_PANE);
        } else {
            borderItem = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        }

        ItemMeta borderMeta = borderItem.getItemMeta();
        borderMeta.displayName(Component.empty());
        borderItem.setItemMeta(borderMeta);

        // Top and bottom borders
        for (int i = 0; i < 9; i++) {
            if (inventory.getItem(i) == null) inventory.setItem(i, borderItem);
            if (i >= 45 && inventory.getItem(i) == null) inventory.setItem(i, borderItem);
        }

        // Side borders
        int[] sideBorders = {9, 17, 18, 26, 27, 35, 36, 44};
        for (int borderSlot : sideBorders) {
            if (inventory.getItem(borderSlot) == null) inventory.setItem(borderSlot, borderItem);
        }
    }

    public void open() {
        player.openInventory(inventory);
        openEditGUIs.put(player.getUniqueId(), this);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player clicker = (Player) event.getWhoClicked();
        MessageEditGUI gui = openEditGUIs.get(clicker.getUniqueId());

        if (gui == null || !event.getInventory().equals(gui.inventory)) {
            return;
        }

        event.setCancelled(true);

        if (!Permissions.has(clicker, Permissions.GUI_EDIT)) {
            clicker.sendMessage(Component.text("You don't have permission to edit settings.", NamedTextColor.RED));
            return;
        }

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) {
            return;
        }

        int slot = event.getSlot();

        if (slot == 49) {
            // Back button
            if (gui.messageType.equals("motd")) {
                MOTDGUI motdGUI = new MOTDGUI(gui.plugin, gui.config, clicker);
                motdGUI.open();
            } else if (gui.messageType.equals("welcome")) {
                WelcomeMessageGUI welcomeGUI = new WelcomeMessageGUI(gui.plugin, gui.config, clicker);
                welcomeGUI.open();
            } else if (gui.messageType.equals("firstjoin")) {
                FirstJoinGUI firstJoinGUI = new FirstJoinGUI(gui.plugin, gui.config, clicker);
                firstJoinGUI.open();
            }
            return;
        }

        // Check if it's a message item to edit
        if (clicked.getType() == Material.PAPER && slot < 45) {
            ItemMeta meta = clicked.getItemMeta();
            if (meta != null && meta.displayName() != null) {
                String displayName = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(meta.displayName());

                // Parse which message and line
                if (displayName.contains("📄 Line")) {
                    // New MOTD format with headers
                    handleMOTDMessageEdit(clicker, slot);
                } else if (displayName.trim().startsWith("Line ")) {
                    // This is a welcome message line
                    handleWelcomeMessageEdit(clicker, slot);
                } else if (displayName.trim().startsWith("Chat Line ")) {
                    // This is a first join chat message line
                    handleFirstJoinChatEdit(clicker, displayName);
                } else if (displayName.trim().equals("Title")) {
                    // First join title
                    handleFirstJoinTitleEdit(clicker);
                } else if (displayName.trim().equals("Subtitle")) {
                    // First join subtitle
                    handleFirstJoinSubtitleEdit(clicker);
                } else if (displayName.trim().equals("Broadcast Text")) {
                    // First join broadcast message
                    handleFirstJoinBroadcastEdit(clicker);
                }
            }
        }
    }

    private void handleFirstJoinChatEdit(Player clicker, String displayName) {
        // Extract line number from "Chat Line X"
        String[] parts = displayName.trim().split(" ");
        if (parts.length >= 3) {
            try {
                int lineNum = Integer.parseInt(parts[2]) - 1;
                String path = "first-join.chat-message." + lineNum;

                clicker.closeInventory();
                ChatInputManager.startInput(clicker,
                        "Enter new text for First Join Chat Line " + (lineNum + 1) + ":",
                        (input) -> {
                            config.getConfig().set(path, input);
                            plugin.saveConfig();
                            config.reload();

                            clicker.sendMessage(MessageFormatter.format("<gradient:#008000:#00FF00>Message updated!</gradient>"));
                            clicker.sendMessage(Component.text("Preview:", NamedTextColor.GRAY));
                            clicker.sendMessage(MessageFormatter.format(input, clicker));

                            // Reopen GUI
                            Bukkit.getScheduler().runTask(plugin, () -> {
                                MessageEditGUI newGui = new MessageEditGUI(plugin, config, clicker, messageType);
                                newGui.open();
                            });
                        },
                        () -> {
                            // Cancel callback - return to parent GUI
                            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                                FirstJoinGUI firstJoinGUI = new FirstJoinGUI(plugin, config, clicker);
                                firstJoinGUI.open();
                            }, 3L);
                        });
            } catch (NumberFormatException e) {
                clicker.sendMessage(Component.text("Error parsing line number!", NamedTextColor.RED));
            }
        }
    }

    private void handleFirstJoinTitleEdit(Player clicker) {
        String path = "first-join.title.title";

        clicker.closeInventory();
        ChatInputManager.startInput(clicker,
                "Enter new text for First Join Title:",
                (input) -> {
                    config.getConfig().set(path, input);
                    plugin.saveConfig();
                    config.reload();

                    clicker.sendMessage(MessageFormatter.format("<gradient:#008000:#00FF00>Title updated!</gradient>"));
                    clicker.sendMessage(Component.text("Preview:", NamedTextColor.GRAY));
                    clicker.sendMessage(MessageFormatter.format(input, clicker));

                    // Reopen GUI
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        MessageEditGUI newGui = new MessageEditGUI(plugin, config, clicker, messageType);
                        newGui.open();
                    });
                },
                () -> {
                    // Cancel callback - return to parent GUI
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        FirstJoinGUI firstJoinGUI = new FirstJoinGUI(plugin, config, clicker);
                        firstJoinGUI.open();
                    }, 3L);
                });
    }

    private void handleFirstJoinSubtitleEdit(Player clicker) {
        String path = "first-join.title.subtitle";

        clicker.closeInventory();
        ChatInputManager.startInput(clicker,
                "Enter new text for First Join Subtitle:",
                (input) -> {
                    config.getConfig().set(path, input);
                    plugin.saveConfig();
                    config.reload();

                    clicker.sendMessage(MessageFormatter.format("<gradient:#008000:#00FF00>Subtitle updated!</gradient>"));
                    clicker.sendMessage(Component.text("Preview:", NamedTextColor.GRAY));
                    clicker.sendMessage(MessageFormatter.format(input, clicker));

                    // Reopen GUI
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        MessageEditGUI newGui = new MessageEditGUI(plugin, config, clicker, messageType);
                        newGui.open();
                    });
                },
                () -> {
                    // Cancel callback - return to parent GUI
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        FirstJoinGUI firstJoinGUI = new FirstJoinGUI(plugin, config, clicker);
                        firstJoinGUI.open();
                    }, 3L);
                });
    }

    private void handleFirstJoinBroadcastEdit(Player clicker) {
        String path = "first-join.broadcast.message";

        clicker.closeInventory();
        ChatInputManager.startInput(clicker,
                "Enter new text for First Join Broadcast Message:",
                (input) -> {
                    config.getConfig().set(path, input);
                    plugin.saveConfig();
                    config.reload();

                    clicker.sendMessage(MessageFormatter.format("<gradient:#008000:#00FF00>Broadcast message updated!</gradient>"));
                    clicker.sendMessage(Component.text("Preview:", NamedTextColor.GRAY));
                    clicker.sendMessage(MessageFormatter.format(input, clicker));

                    // Reopen GUI
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        MessageEditGUI newGui = new MessageEditGUI(plugin, config, clicker, messageType);
                        newGui.open();
                    });
                },
                () -> {
                    // Cancel callback - return to parent GUI
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        FirstJoinGUI firstJoinGUI = new FirstJoinGUI(plugin, config, clicker);
                        firstJoinGUI.open();
                    }, 3L);
                });
    }

    private void handleMOTDMessageEdit(Player clicker, int slot) {
        // Find which MOTD and line this slot corresponds to
        // New layout: starts at slot 10
        // Each MOTD has: 1 header + 2 lines + 1 spacing = 4 slots

        @SuppressWarnings("unchecked")
        List<Map<?, ?>> messages = (List<Map<?, ?>>) config.getConfig().getList("motd.messages");

        if (messages == null || messages.isEmpty()) {
            return;
        }

        int adjustedSlot = slot - 10; // Adjust for starting position
        int motdIndex = adjustedSlot / 4; // Each MOTD block is 4 slots
        int positionInBlock = adjustedSlot % 4; // Position within the MOTD block

        // Position 0 is header, 1 is line1, 2 is line2, 3 is spacing
        if (positionInBlock == 0 || positionInBlock == 3 || motdIndex >= messages.size()) {
            return; // Clicked on header or spacing
        }

        int lineNumber = positionInBlock; // 1 or 2
        String path = "motd.messages." + motdIndex + ".line" + lineNumber;

        clicker.closeInventory();
        ChatInputManager.startInput(clicker,
                "Enter new text for MOTD " + (motdIndex + 1) + " Line " + lineNumber + ":",
                (input) -> {
                    config.getConfig().set(path, input);
                    plugin.saveConfig();
                    config.reload();

                    clicker.sendMessage(MessageFormatter.format("<gradient:#008000:#00FF00>✓ MOTD updated!</gradient>"));
                    clicker.sendMessage(Component.text("Preview:", NamedTextColor.GRAY));
                    clicker.sendMessage(MessageFormatter.format(input, clicker));

                    // Reopen GUI
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        MessageEditGUI newGui = new MessageEditGUI(plugin, config, clicker, messageType);
                        newGui.open();
                    });
                },
                () -> {
                    // Cancel callback - return to parent GUI
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        MOTDGUI motdGUI = new MOTDGUI(plugin, config, clicker);
                        motdGUI.open();
                    }, 3L);
                });
    }

    private void handleWelcomeMessageEdit(Player clicker, int slot) {
        // Find which message and line this slot corresponds to
        @SuppressWarnings("unchecked")
        List<Map<?, ?>> messages = (List<Map<?, ?>>) config.getConfig().getList("welcome.messages");

        if (messages == null || messages.isEmpty()) {
            return;
        }

        int currentSlot = 0;
        int messageIndex = 0;
        int lineIndex = 0;
        boolean found = false;

        for (int i = 0; i < messages.size() && !found; i++) {
            Map<?, ?> message = messages.get(i);
            @SuppressWarnings("unchecked")
            List<String> contentLines = (List<String>) message.get("content");

            if (contentLines != null) {
                // Skip the header item
                currentSlot++;

                // Check each line
                for (int lineNum = 0; lineNum < contentLines.size() && !found; lineNum++) {
                    if (currentSlot == slot) {
                        messageIndex = i;
                        lineIndex = lineNum;
                        found = true;
                    }
                    currentSlot++;
                }
            }
        }

        if (found) {
            String path = "welcome.messages." + messageIndex + ".content." + lineIndex;
            final int finalMessageIndex = messageIndex;
            final int finalLineIndex = lineIndex;

            clicker.closeInventory();
            ChatInputManager.startInput(clicker,
                    "Enter new text for Welcome Message " + (finalMessageIndex + 1) + " Line " + (finalLineIndex + 1) + ":",
                    (input) -> {
                        config.getConfig().set(path, input);
                        plugin.saveConfig();
                        config.reload();

                        clicker.sendMessage(MessageFormatter.format("<gradient:#008000:#00FF00>Message updated!</gradient>"));
                        clicker.sendMessage(Component.text("Preview:", NamedTextColor.GRAY));
                        clicker.sendMessage(MessageFormatter.format(input, clicker));

                        // Reopen GUI
                        Bukkit.getScheduler().runTask(plugin, () -> {
                            MessageEditGUI newGui = new MessageEditGUI(plugin, config, clicker, messageType);
                            newGui.open();
                        });
                    },
                    () -> {
                        // Cancel callback - return to parent GUI
                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            WelcomeMessageGUI welcomeGUI = new WelcomeMessageGUI(plugin, config, clicker);
                            welcomeGUI.open();
                        }, 3L);
                    });
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getPlayer();
        MessageEditGUI gui = openEditGUIs.get(player.getUniqueId());

        if (gui != null && event.getInventory().equals(gui.inventory)) {
            openEditGUIs.remove(player.getUniqueId());
        }
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    public static void registerListener(KaizenWelcome plugin, ConfigManager config) {
        Bukkit.getPluginManager().registerEvents(new MessageEditGUI(plugin, config, null, ""), plugin);
    }
}
