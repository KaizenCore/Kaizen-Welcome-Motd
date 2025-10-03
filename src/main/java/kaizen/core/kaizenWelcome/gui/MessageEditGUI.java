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
            // Show MOTD messages - read from list
            int messageCount = 0;

            @SuppressWarnings("unchecked")
            List<Map<?, ?>> messages = (List<Map<?, ?>>) config.getConfig().getList("motd.messages");

            if (messages != null && !messages.isEmpty()) {
                for (int i = 0; i < messages.size() && slot < 45; i++) {
                    Map<?, ?> message = messages.get(i);
                    messageCount++;

                    String line1 = message.get("line1") != null ? message.get("line1").toString() : "";
                    String line2 = message.get("line2") != null ? message.get("line2").toString() : "";

                    // Line 1 item
                    ItemStack item1 = new ItemStack(Material.PAPER);
                    ItemMeta meta1 = item1.getItemMeta();
                    meta1.displayName(Component.text("MOTD " + (i + 1) + " - Line 1", NamedTextColor.GOLD)
                            .decoration(TextDecoration.ITALIC, false));

                    List<Component> lore1 = new ArrayList<>();
                    lore1.add(Component.empty());
                    lore1.add(Component.text("Current:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                    if (!line1.isEmpty()) {
                        lore1.add(MessageFormatter.format(line1, player).decoration(TextDecoration.ITALIC, false));
                    } else {
                        lore1.add(Component.text("(empty)", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
                    }
                    lore1.add(Component.empty());
                    lore1.add(Component.text("Click to edit", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
                    meta1.lore(lore1);
                    item1.setItemMeta(meta1);
                    inventory.setItem(slot++, item1);

                    // Line 2 item
                    ItemStack item2 = new ItemStack(Material.PAPER);
                    ItemMeta meta2 = item2.getItemMeta();
                    meta2.displayName(Component.text("MOTD " + (i + 1) + " - Line 2", NamedTextColor.AQUA)
                            .decoration(TextDecoration.ITALIC, false));

                    List<Component> lore2 = new ArrayList<>();
                    lore2.add(Component.empty());
                    lore2.add(Component.text("Current:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                    if (!line2.isEmpty()) {
                        lore2.add(MessageFormatter.format(line2, player).decoration(TextDecoration.ITALIC, false));
                    } else {
                        lore2.add(Component.text("(empty)", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
                    }
                    lore2.add(Component.empty());
                    lore2.add(Component.text("Click to edit", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
                    meta2.lore(lore2);
                    item2.setItemMeta(meta2);
                    inventory.setItem(slot++, item2);
                }
            }

            // If no messages found, show a notice
            if (messageCount == 0) {
                ItemStack noMessages = new ItemStack(Material.BARRIER);
                ItemMeta noMessagesMeta = noMessages.getItemMeta();
                noMessagesMeta.displayName(Component.text("No MOTD messages found!", NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, false));
                List<Component> noMessagesLore = new ArrayList<>();
                noMessagesLore.add(Component.empty());
                noMessagesLore.add(Component.text("Check config.yml", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                noMessagesMeta.lore(noMessagesLore);
                noMessages.setItemMeta(noMessagesMeta);
                inventory.setItem(13, noMessages);
            }
        }

        // Info item
        ItemStack infoItem = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.displayName(Component.text("Formatting Help", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));

        List<Component> infoLore = new ArrayList<>();
        infoLore.add(Component.empty());
        infoLore.add(Component.text("Use MiniMessage format:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("<gradient:color1:color2>text</gradient>", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("<rainbow>text</rainbow>", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("<bold>text</bold>", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.empty());
        infoLore.add(Component.text("Placeholders:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("%player%, %online%, %max%", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        infoMeta.lore(infoLore);
        infoItem.setItemMeta(infoMeta);
        inventory.setItem(53, infoItem);

        // Back button
        ItemStack backItem = new ItemStack(Material.ARROW);
        ItemMeta backMeta = backItem.getItemMeta();
        backMeta.displayName(Component.text("« Back", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
        backItem.setItemMeta(backMeta);
        inventory.setItem(49, backItem);

        // Fill empty slots
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.displayName(Component.empty());
        filler.setItemMeta(fillerMeta);

        for (int i = 45; i < 54; i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, filler);
            }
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
            }
            return;
        }

        // Check if it's a message item to edit
        if (clicked.getType() == Material.PAPER && slot < 45) {
            ItemMeta meta = clicked.getItemMeta();
            if (meta != null && meta.displayName() != null) {
                String displayName = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(meta.displayName());

                // Parse which message and line
                if (displayName.startsWith("MOTD")) {
                    int messageIndex = (slot / 2);
                    int lineNumber = (slot % 2) + 1;
                    String path = "motd.messages." + messageIndex + ".line" + lineNumber;

                    clicker.closeInventory();
                    ChatInputManager.startInput(clicker,
                            "Enter new text for MOTD " + (messageIndex + 1) + " Line " + lineNumber + ":",
                            (input) -> {
                                gui.config.getConfig().set(path, input);
                                gui.plugin.saveConfig();
                                gui.config.reload();

                                clicker.sendMessage(MessageFormatter.format("<gradient:#008000:#00FF00>Message updated!</gradient>"));
                                clicker.sendMessage(Component.text("Preview:", NamedTextColor.GRAY));
                                clicker.sendMessage(MessageFormatter.format(input, clicker));

                                // Reopen GUI
                                Bukkit.getScheduler().runTask(gui.plugin, () -> {
                                    MessageEditGUI newGui = new MessageEditGUI(gui.plugin, gui.config, clicker, gui.messageType);
                                    newGui.open();
                                });
                            });
                }
            }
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
