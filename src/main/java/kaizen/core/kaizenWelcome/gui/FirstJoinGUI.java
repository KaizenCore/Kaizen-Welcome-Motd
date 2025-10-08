package kaizen.core.kaizenWelcome.gui;

import kaizen.core.kaizenWelcome.KaizenWelcome;
import kaizen.core.kaizenWelcome.config.ConfigManager;
import kaizen.core.kaizenWelcome.formatters.MessageFormatter;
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
 * GUI for configuring first join messages
 */
public class FirstJoinGUI implements Listener {

    private final KaizenWelcome plugin;
    private final ConfigManager config;
    private final Player player;
    private final Inventory inventory;

    private static final Map<UUID, FirstJoinGUI> openGUIs = new HashMap<>();

    public FirstJoinGUI(KaizenWelcome plugin, ConfigManager config, Player player) {
        this.plugin = plugin;
        this.config = config;
        this.player = player;

        if (player != null) {
            Component title = MessageFormatter.format("<gradient:#00FF00:#008000>🎉 First Join Messages</gradient>");
            this.inventory = Bukkit.createInventory(null, 54, title);
            setupItems();
        } else {
            this.inventory = null;
        }
    }

    private void setupItems() {
        // ═══════════════ HEADER ═══════════════
        ItemStack headerItem = new ItemStack(Material.TOTEM_OF_UNDYING);
        ItemMeta headerMeta = headerItem.getItemMeta();
        headerMeta.displayName(MessageFormatter.format("<gradient:#00FF00:#008000><bold>First Join Settings</bold></gradient>"));
        List<Component> headerLore = new ArrayList<>();
        headerLore.add(Component.empty());
        headerLore.add(Component.text("Special messages for new players", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        headerMeta.lore(headerLore);
        headerItem.setItemMeta(headerMeta);
        inventory.setItem(4, headerItem);

        // ═══════════════ MAIN TOGGLE ═══════════════
        ItemStack enabledItem = new ItemStack(config.isFirstJoinEnabled() ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta enabledMeta = enabledItem.getItemMeta();
        enabledMeta.displayName(Component.text("● First Join Messages",
                config.isFirstJoinEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

        List<Component> enabledLore = new ArrayList<>();
        enabledLore.add(Component.empty());
        enabledLore.add(Component.text("Status: ", NamedTextColor.GRAY)
                .append(Component.text(config.isFirstJoinEnabled() ? "ENABLED ✓" : "DISABLED ✗",
                        config.isFirstJoinEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        enabledLore.add(Component.empty());
        enabledLore.add(Component.text("Click to " + (config.isFirstJoinEnabled() ? "disable" : "enable"),
                NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        enabledMeta.lore(enabledLore);
        enabledItem.setItemMeta(enabledMeta);
        inventory.setItem(10, enabledItem);

        // Override Standard
        boolean override = config.getConfig().getBoolean("first-join.override-standard", true);
        ItemStack overrideItem = new ItemStack(override ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta overrideMeta = overrideItem.getItemMeta();
        overrideMeta.displayName(Component.text("⚡ Override Standard",
                override ? NamedTextColor.GOLD : NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

        List<Component> overrideLore = new ArrayList<>();
        overrideLore.add(Component.empty());
        overrideLore.add(Component.text("Replace regular welcome", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        overrideLore.add(Component.text("for first-time players", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        overrideLore.add(Component.empty());
        overrideLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY)
                .append(Component.text(override ? "ON ✓" : "OFF ✗",
                        override ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        overrideLore.add(Component.empty());
        overrideLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        overrideMeta.lore(overrideLore);
        overrideItem.setItemMeta(overrideMeta);
        inventory.setItem(16, overrideItem);

        // ═══════════════ DISPLAY OPTIONS ═══════════════
        // Chat Display
        boolean chatEnabled = config.getConfig().getBoolean("first-join.display.chat", true);
        ItemStack chatItem = createToggleItem(
                chatEnabled,
                "💬 Chat Display",
                "Show messages in chat"
        );
        inventory.setItem(20, chatItem);

        // Title Display
        boolean titleEnabled = config.getConfig().getBoolean("first-join.display.title", true);
        ItemStack titleItem = createToggleItem(
                titleEnabled,
                "📺 Title Display",
                "Show title overlay"
        );
        inventory.setItem(21, titleItem);

        // Action Bar Display
        boolean actionbarEnabled = config.getConfig().getBoolean("first-join.display.actionbar", false);
        ItemStack actionbarItem = createToggleItem(
                actionbarEnabled,
                "📊 Action Bar",
                "Show above hotbar"
        );
        inventory.setItem(22, actionbarItem);

        // Sound Toggle
        boolean soundEnabled = config.getConfig().getBoolean("first-join.sound.enabled", true);
        ItemStack soundItem = createToggleItem(
                soundEnabled,
                "🔊 Sound Effects",
                "Play achievement sound"
        );
        inventory.setItem(23, soundItem);

        // Broadcast Toggle
        boolean broadcastEnabled = config.isFirstJoinBroadcastEnabled();
        ItemStack broadcastItem = new ItemStack(broadcastEnabled ? Material.BELL : Material.GRAY_DYE);
        ItemMeta broadcastMeta = broadcastItem.getItemMeta();
        broadcastMeta.displayName(Component.text("📢 Broadcast",
                broadcastEnabled ? NamedTextColor.RED : NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

        List<Component> broadcastLore = new ArrayList<>();
        broadcastLore.add(Component.empty());
        broadcastLore.add(Component.text("Announce new players", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        broadcastLore.add(Component.text("to everyone online", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        broadcastLore.add(Component.empty());
        broadcastLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY)
                .append(Component.text(broadcastEnabled ? "ON ✓" : "OFF ✗",
                        broadcastEnabled ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        broadcastLore.add(Component.empty());
        broadcastLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        broadcastMeta.lore(broadcastLore);
        broadcastItem.setItemMeta(broadcastMeta);
        inventory.setItem(24, broadcastItem);

        // ═══════════════ ACTION BUTTONS ═══════════════
        // Edit Messages
        ItemStack editItem = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta editMeta = editItem.getItemMeta();
        editMeta.displayName(Component.text("✎ Edit Messages", NamedTextColor.GREEN)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        List<Component> editLore = new ArrayList<>();
        editLore.add(Component.empty());
        editLore.add(Component.text("Edit first join message text:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        editLore.add(Component.text("• Chat messages", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        editLore.add(Component.text("• Title & subtitle", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        editLore.add(Component.text("• Broadcast message", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        editLore.add(Component.empty());
        editLore.add(Component.text("▶ Click to open editor", NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        editMeta.lore(editLore);
        editItem.setItemMeta(editMeta);
        inventory.setItem(40, editItem);

        // Info
        ItemStack infoItem = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.displayName(Component.text("ⓘ Formatting Help", NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        List<Component> infoLore = new ArrayList<>();
        infoLore.add(Component.empty());
        infoLore.add(Component.text("MiniMessage Format:", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("<gradient:red:blue>text</gradient>", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("<rainbow>text</rainbow>", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.empty());
        infoLore.add(Component.text("Placeholders:", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("%player%, %online%, etc.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoMeta.lore(infoLore);
        infoItem.setItemMeta(infoMeta);
        inventory.setItem(42, infoItem);

        // Back button
        ItemStack backItem = new ItemStack(Material.ARROW);
        ItemMeta backMeta = backItem.getItemMeta();
        backMeta.displayName(Component.text("« Back to Main Menu", NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        backItem.setItemMeta(backMeta);
        inventory.setItem(49, backItem);

        // Fill empty slots with decorative borders
        ItemStack borderItem = new ItemStack(Material.LIME_STAINED_GLASS_PANE);
        ItemMeta borderMeta = borderItem.getItemMeta();
        borderMeta.displayName(Component.empty());
        borderItem.setItemMeta(borderMeta);

        // Top and bottom borders
        for (int i = 0; i < 9; i++) {
            if (inventory.getItem(i) == null) inventory.setItem(i, borderItem);
            if (i >= 45 && inventory.getItem(i) == null) inventory.setItem(i, borderItem);
        }

        // Side borders and middle separators
        int[] borderSlots = {9, 17, 18, 26, 27, 35, 36, 44, 28, 29, 30, 32, 33, 34};
        for (int slot : borderSlots) {
            if (inventory.getItem(slot) == null) inventory.setItem(slot, borderItem);
        }
    }

    private ItemStack createToggleItem(boolean enabled, String name, String description) {
        ItemStack item = new ItemStack(enabled ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name, enabled ? NamedTextColor.GREEN : NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text(description, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        lore.add(Component.empty());
        lore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY)
                .append(Component.text(enabled ? "ON ✓" : "OFF ✗",
                        enabled ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.empty());
        lore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public void open() {
        player.openInventory(inventory);
        openGUIs.put(player.getUniqueId(), this);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player clicker = (Player) event.getWhoClicked();
        FirstJoinGUI gui = openGUIs.get(clicker.getUniqueId());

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

        switch (slot) {
            case 10: // Toggle First Join Enabled
                gui.toggleConfigValue("first-join.enabled");
                gui.refreshGUI();
                break;

            case 16: // Toggle Override Standard
                gui.toggleConfigValue("first-join.override-standard");
                gui.refreshGUI();
                break;

            case 20: // Toggle Chat
                gui.toggleConfigValue("first-join.display.chat");
                gui.refreshGUI();
                break;

            case 21: // Toggle Title
                gui.toggleConfigValue("first-join.display.title");
                gui.refreshGUI();
                break;

            case 22: // Toggle Action Bar
                gui.toggleConfigValue("first-join.display.actionbar");
                gui.refreshGUI();
                break;

            case 23: // Toggle Sound
                gui.toggleConfigValue("first-join.sound.enabled");
                gui.refreshGUI();
                break;

            case 24: // Toggle Broadcast
                gui.toggleConfigValue("first-join.broadcast.enabled");
                gui.refreshGUI();
                break;

            case 40: // Edit Messages
                MessageEditGUI messageEditGUI = new MessageEditGUI(gui.plugin, gui.config, clicker, "firstjoin");
                messageEditGUI.open();
                break;

            case 49: // Back
                MainGUI mainGUI = new MainGUI(gui.plugin, gui.config, clicker);
                mainGUI.open();
                break;
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player) {
            Player player = (Player) event.getPlayer();
            FirstJoinGUI gui = openGUIs.get(player.getUniqueId());

            if (gui != null && event.getInventory().equals(gui.inventory)) {
                openGUIs.remove(player.getUniqueId());
            }
        }
    }

    private void toggleConfigValue(String path) {
        boolean current = config.getConfig().getBoolean(path, false);
        config.getConfig().set(path, !current);
        plugin.saveConfig();
        config.reload();
    }

    private void refreshGUI() {
        inventory.clear();
        setupItems();
    }

    public static void registerListener(KaizenWelcome plugin, ConfigManager config) {
        Bukkit.getPluginManager().registerEvents(new FirstJoinGUI(plugin, config, null), plugin);
    }
}
