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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

/**
 * GUI for managing welcome messages
 */
public class WelcomeMessageGUI implements Listener {

    private final KaizenWelcome plugin;
    private final ConfigManager config;
    private final Player player;
    private final Inventory inventory;

    private static final Map<UUID, WelcomeMessageGUI> openWelcomeGUIs = new HashMap<>();

    public WelcomeMessageGUI(KaizenWelcome plugin, ConfigManager config, Player player) {
        this.plugin = plugin;
        this.config = config;
        this.player = player;

        if (player != null) {
            Component title = MessageFormatter.format("<gradient:gold:yellow>⭐ Welcome Messages</gradient>");
            this.inventory = Bukkit.createInventory(null, 54, title);
            setupItems();
        } else {
            this.inventory = null;
        }
    }

    private void setupItems() {
        // ═══════════════ HEADER ═══════════════
        ItemStack headerItem = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta headerMeta = headerItem.getItemMeta();
        headerMeta.displayName(MessageFormatter.format("<gradient:gold:yellow><bold>Welcome Messages Settings</bold></gradient>"));
        List<Component> headerLore = new ArrayList<>();
        headerLore.add(Component.empty());
        headerLore.add(Component.text("Configure messages shown when players join", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        headerMeta.lore(headerLore);
        headerItem.setItemMeta(headerMeta);
        inventory.setItem(4, headerItem);

        // ═══════════════ MAIN TOGGLE ═══════════════
        ItemStack toggleItem = new ItemStack(config.isWelcomeEnabled() ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta toggleMeta = toggleItem.getItemMeta();
        toggleMeta.displayName(Component.text("● Welcome Messages",
                config.isWelcomeEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

        List<Component> toggleLore = new ArrayList<>();
        toggleLore.add(Component.empty());
        toggleLore.add(Component.text("Status: ", NamedTextColor.GRAY)
                .append(Component.text(config.isWelcomeEnabled() ? "ENABLED ✓" : "DISABLED ✗",
                        config.isWelcomeEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        toggleLore.add(Component.empty());
        toggleLore.add(Component.text("Click to " + (config.isWelcomeEnabled() ? "disable" : "enable"),
                NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        toggleMeta.lore(toggleLore);
        toggleItem.setItemMeta(toggleMeta);
        inventory.setItem(10, toggleItem);

        // Selection Mode
        String mode = config.getSelectionMode();
        ItemStack modeItem = new ItemStack(Material.REPEATER);
        ItemMeta modeMeta = modeItem.getItemMeta();
        modeMeta.displayName(Component.text("🔄 Selection Mode", NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

        List<Component> modeLore = new ArrayList<>();
        modeLore.add(Component.empty());
        modeLore.add(Component.text("Current: ", NamedTextColor.GRAY)
                .append(Component.text(mode, NamedTextColor.GOLD))
                .decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.empty());
        modeLore.add(Component.text("▪ RANDOM", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.text("  Pick random message", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.text("▪ SEQUENTIAL", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.text("  Cycle through in order", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.text("▪ FIRST_ONLY", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.text("  Always use first message", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.empty());
        modeLore.add(Component.text("Click to cycle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        modeMeta.lore(modeLore);
        modeItem.setItemMeta(modeMeta);
        inventory.setItem(16, modeItem);

        // ═══════════════ DISPLAY OPTIONS ═══════════════
        // Chat Display
        ItemStack chatItem = createToggleItem(
                config.isChatEnabled(),
                "💬 Chat Display",
                "Show messages in chat window"
        );
        inventory.setItem(20, chatItem);

        // Title Display
        ItemStack titleItem = createToggleItem(
                config.isTitleEnabled(),
                "📺 Title Display",
                "Show large title overlay"
        );
        inventory.setItem(21, titleItem);

        // Action Bar Display
        ItemStack actionBarItem = createToggleItem(
                config.isActionBarEnabled(),
                "📊 Action Bar",
                "Show message above hotbar"
        );
        inventory.setItem(22, actionBarItem);

        // Sound Effects
        ItemStack soundItem = createToggleItem(
                config.isSoundEnabled(),
                "🔊 Sound Effects",
                "Play sound: " + config.getSoundType()
        );
        inventory.setItem(23, soundItem);

        // Delay Setting
        int delay = config.getWelcomeDelay();
        ItemStack delayItem = new ItemStack(Material.CLOCK);
        ItemMeta delayMeta = delayItem.getItemMeta();
        delayMeta.displayName(Component.text("⏱ Message Delay", NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        List<Component> delayLore = new ArrayList<>();
        delayLore.add(Component.empty());
        delayLore.add(Component.text("Current: ", NamedTextColor.GRAY)
                .append(Component.text(delay + " ticks", NamedTextColor.GOLD))
                .append(Component.text(" (" + (delay / 20.0) + "s)", NamedTextColor.DARK_GRAY))
                .decoration(TextDecoration.ITALIC, false));
        delayLore.add(Component.empty());
        delayLore.add(Component.text("Edit in config.yml", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        delayMeta.lore(delayLore);
        delayItem.setItemMeta(delayMeta);
        inventory.setItem(24, delayItem);

        // ═══════════════ ACTION BUTTONS ═══════════════
        // Edit Messages
        ItemStack editItem = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta editMeta = editItem.getItemMeta();
        editMeta.displayName(Component.text("✎ Edit Messages", NamedTextColor.GREEN)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        List<Component> editLore = new ArrayList<>();
        editLore.add(Component.empty());
        editLore.add(Component.text("Edit welcome message text", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        editLore.add(Component.text("directly from the GUI", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        editLore.add(Component.empty());
        editLore.add(Component.text("▶ Click to open editor", NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        editMeta.lore(editLore);
        editItem.setItemMeta(editMeta);
        inventory.setItem(40, editItem);

        // Help/Info
        ItemStack infoItem = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.displayName(Component.text("ⓘ Formatting Help", NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        List<Component> infoLore = new ArrayList<>();
        infoLore.add(Component.empty());
        infoLore.add(Component.text("MiniMessage Format:", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("<gradient:red:blue>text</gradient>", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("<rainbow>text</rainbow>", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("<bold>text</bold>", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.empty());
        infoLore.add(Component.text("Placeholders:", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("%player%, %online%, %max%", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.empty());
        infoLore.add(Component.text("Use /kwelcome preview <text>", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("to test formatting!", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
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
        ItemStack borderItem = new ItemStack(Material.YELLOW_STAINED_GLASS_PANE);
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
        openWelcomeGUIs.put(player.getUniqueId(), this);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player clicker = (Player) event.getWhoClicked();
        WelcomeMessageGUI gui = openWelcomeGUIs.get(clicker.getUniqueId());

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
            case 10: // Toggle Welcome Enabled
                gui.toggleConfigValue("welcome.enabled");
                gui.refreshGUI();
                break;

            case 16: // Cycle Selection Mode
                gui.cycleSelectionMode();
                gui.refreshGUI();
                break;

            case 20: // Toggle Chat
                gui.toggleConfigValue("welcome.display.chat");
                gui.refreshGUI();
                break;

            case 21: // Toggle Title
                gui.toggleConfigValue("welcome.display.title");
                gui.refreshGUI();
                break;

            case 22: // Toggle Action Bar
                gui.toggleConfigValue("welcome.display.actionbar");
                gui.refreshGUI();
                break;

            case 23: // Toggle Sound
                gui.toggleConfigValue("welcome.sound.enabled");
                gui.refreshGUI();
                break;

            case 40: // Edit Messages
                MessageEditGUI messageEditGUI = new MessageEditGUI(gui.plugin, gui.config, clicker, "welcome");
                messageEditGUI.open();
                break;

            case 49: // Back
                MainGUI mainGUI = new MainGUI(gui.plugin, gui.config, clicker);
                mainGUI.open();
                break;
        }
    }

    private void toggleConfigValue(String path) {
        boolean current = config.getConfig().getBoolean(path);
        config.getConfig().set(path, !current);
        plugin.saveConfig();
        config.reload();
    }

    private void cycleSelectionMode() {
        String current = config.getSelectionMode();
        String next;

        switch (current.toUpperCase()) {
            case "RANDOM":
                next = "SEQUENTIAL";
                break;
            case "SEQUENTIAL":
                next = "FIRST_ONLY";
                break;
            default:
                next = "RANDOM";
                break;
        }

        config.getConfig().set("welcome.selection-mode", next);
        plugin.saveConfig();
        config.reload();
    }

    private void refreshGUI() {
        inventory.clear();
        setupItems();
    }

    public static void registerListener(KaizenWelcome plugin, ConfigManager config) {
        Bukkit.getPluginManager().registerEvents(new WelcomeMessageGUI(plugin, config, null), plugin);
    }
}
