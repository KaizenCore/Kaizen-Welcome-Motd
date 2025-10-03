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
            Component title = MessageFormatter.format("<gradient:gold:yellow>Welcome Messages</gradient>");
            this.inventory = Bukkit.createInventory(null, 54, title);
            setupItems();
        } else {
            this.inventory = null;
        }
    }

    private void setupItems() {
        // Enable/Disable Welcome Messages
        ItemStack toggleItem = new ItemStack(config.isWelcomeEnabled() ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta toggleMeta = toggleItem.getItemMeta();
        toggleMeta.displayName(Component.text("Welcome Messages: ", NamedTextColor.GOLD)
                .append(Component.text(config.isWelcomeEnabled() ? "ENABLED" : "DISABLED",
                        config.isWelcomeEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));

        List<Component> toggleLore = new ArrayList<>();
        toggleLore.add(Component.empty());
        toggleLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        toggleMeta.lore(toggleLore);
        toggleItem.setItemMeta(toggleMeta);
        inventory.setItem(10, toggleItem);

        // Selection Mode
        String mode = config.getSelectionMode();
        ItemStack modeItem = new ItemStack(Material.REPEATER);
        ItemMeta modeMeta = modeItem.getItemMeta();
        modeMeta.displayName(Component.text("Selection Mode", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));

        List<Component> modeLore = new ArrayList<>();
        modeLore.add(Component.empty());
        modeLore.add(Component.text("Current: " + mode, NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.empty());
        modeLore.add(Component.text("RANDOM - Random message", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.text("SEQUENTIAL - In order", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.text("FIRST_ONLY - Only first", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.empty());
        modeLore.add(Component.text("Click to cycle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        modeMeta.lore(modeLore);
        modeItem.setItemMeta(modeMeta);
        inventory.setItem(12, modeItem);

        // Display Modes
        ItemStack chatItem = new ItemStack(config.isChatEnabled() ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta chatMeta = chatItem.getItemMeta();
        chatMeta.displayName(Component.text("Chat Display: ", NamedTextColor.GOLD)
                .append(Component.text(config.isChatEnabled() ? "ON" : "OFF",
                        config.isChatEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        List<Component> chatLore = new ArrayList<>();
        chatLore.add(Component.text("Send messages to chat", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        chatLore.add(Component.empty());
        chatLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        chatMeta.lore(chatLore);
        chatItem.setItemMeta(chatMeta);
        inventory.setItem(20, chatItem);

        ItemStack titleItem = new ItemStack(config.isTitleEnabled() ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta titleMeta = titleItem.getItemMeta();
        titleMeta.displayName(Component.text("Title Display: ", NamedTextColor.GOLD)
                .append(Component.text(config.isTitleEnabled() ? "ON" : "OFF",
                        config.isTitleEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        List<Component> titleLore = new ArrayList<>();
        titleLore.add(Component.text("Show title/subtitle", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        titleLore.add(Component.empty());
        titleLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        titleMeta.lore(titleLore);
        titleItem.setItemMeta(titleMeta);
        inventory.setItem(22, titleItem);

        ItemStack actionBarItem = new ItemStack(config.isActionBarEnabled() ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta actionBarMeta = actionBarItem.getItemMeta();
        actionBarMeta.displayName(Component.text("Action Bar Display: ", NamedTextColor.GOLD)
                .append(Component.text(config.isActionBarEnabled() ? "ON" : "OFF",
                        config.isActionBarEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        List<Component> actionBarLore = new ArrayList<>();
        actionBarLore.add(Component.text("Show action bar message", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        actionBarLore.add(Component.empty());
        actionBarLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        actionBarMeta.lore(actionBarLore);
        actionBarItem.setItemMeta(actionBarMeta);
        inventory.setItem(24, actionBarItem);

        // Sound Settings
        ItemStack soundItem = new ItemStack(config.isSoundEnabled() ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta soundMeta = soundItem.getItemMeta();
        soundMeta.displayName(Component.text("Sound Effects: ", NamedTextColor.GOLD)
                .append(Component.text(config.isSoundEnabled() ? "ON" : "OFF",
                        config.isSoundEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        List<Component> soundLore = new ArrayList<>();
        soundLore.add(Component.text("Play sound on join", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        soundLore.add(Component.text("Type: " + config.getSoundType(), NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        soundLore.add(Component.empty());
        soundLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        soundMeta.lore(soundLore);
        soundItem.setItemMeta(soundMeta);
        inventory.setItem(14, soundItem);

        // Delay Setting
        int delay = config.getWelcomeDelay();
        ItemStack delayItem = new ItemStack(Material.CLOCK);
        ItemMeta delayMeta = delayItem.getItemMeta();
        delayMeta.displayName(Component.text("Message Delay", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));
        List<Component> delayLore = new ArrayList<>();
        delayLore.add(Component.empty());
        delayLore.add(Component.text("Current: " + delay + " ticks (" + (delay / 20.0) + "s)", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
        delayLore.add(Component.empty());
        delayLore.add(Component.text("Edit in config.yml", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        delayMeta.lore(delayLore);
        delayItem.setItemMeta(delayMeta);
        inventory.setItem(16, delayItem);

        // Info
        ItemStack infoItem = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.displayName(Component.text("Messages Configuration", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        List<Component> infoLore = new ArrayList<>();
        infoLore.add(Component.empty());
        infoLore.add(Component.text("To edit actual message text,", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("edit config.yml directly.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.empty());
        infoLore.add(Component.text("Use /kwelcome preview <text>", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("to test formatting!", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        infoMeta.lore(infoLore);
        infoItem.setItemMeta(infoMeta);
        inventory.setItem(31, infoItem);

        // Back button
        ItemStack backItem = new ItemStack(Material.ARROW);
        ItemMeta backMeta = backItem.getItemMeta();
        backMeta.displayName(Component.text("« Back to Main Menu", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
        backItem.setItemMeta(backMeta);
        inventory.setItem(49, backItem);

        // Fill empty slots
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.displayName(Component.empty());
        filler.setItemMeta(fillerMeta);

        for (int i = 0; i < 54; i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, filler);
            }
        }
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

            case 12: // Cycle Selection Mode
                gui.cycleSelectionMode();
                gui.refreshGUI();
                break;

            case 20: // Toggle Chat
                gui.toggleConfigValue("welcome.display.chat");
                gui.refreshGUI();
                break;

            case 22: // Toggle Title
                gui.toggleConfigValue("welcome.display.title");
                gui.refreshGUI();
                break;

            case 24: // Toggle Action Bar
                gui.toggleConfigValue("welcome.display.actionbar");
                gui.refreshGUI();
                break;

            case 14: // Toggle Sound
                gui.toggleConfigValue("welcome.sound.enabled");
                gui.refreshGUI();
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
