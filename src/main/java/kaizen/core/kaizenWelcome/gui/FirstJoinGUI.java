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
            Component title = MessageFormatter.format("<gradient:#008000:#00FF00>First Join Settings</gradient>");
            this.inventory = Bukkit.createInventory(null, 54, title);
            setupItems();
        } else {
            this.inventory = null;
        }
    }

    private void setupItems() {
        // Toggle First Join Enabled
        ItemStack enabledItem = new ItemStack(config.isFirstJoinEnabled() ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta enabledMeta = enabledItem.getItemMeta();
        enabledMeta.displayName(Component.text("First Join Messages", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));

        List<Component> enabledLore = new ArrayList<>();
        enabledLore.add(Component.text("Enable/disable first join messages", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        enabledLore.add(Component.empty());
        enabledLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
                .append(Component.text(config.isFirstJoinEnabled() ? "Enabled" : "Disabled",
                        config.isFirstJoinEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        enabledLore.add(Component.empty());
        enabledLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        enabledMeta.lore(enabledLore);
        enabledItem.setItemMeta(enabledMeta);

        inventory.setItem(10, enabledItem);

        // Toggle Override Standard
        boolean override = config.getConfig().getBoolean("first-join.override-standard", true);
        ItemStack overrideItem = new ItemStack(override ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta overrideMeta = overrideItem.getItemMeta();
        overrideMeta.displayName(Component.text("Override Standard", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));

        List<Component> overrideLore = new ArrayList<>();
        overrideLore.add(Component.text("Override standard welcome message", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        overrideLore.add(Component.empty());
        overrideLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
                .append(Component.text(override ? "Enabled" : "Disabled",
                        override ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        overrideLore.add(Component.empty());
        overrideLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        overrideMeta.lore(overrideLore);
        overrideItem.setItemMeta(overrideMeta);

        inventory.setItem(12, overrideItem);

        // Display Settings
        boolean chatEnabled = config.getConfig().getBoolean("first-join.display.chat", true);
        ItemStack chatItem = new ItemStack(chatEnabled ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta chatMeta = chatItem.getItemMeta();
        chatMeta.displayName(Component.text("Chat Display", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));

        List<Component> chatLore = new ArrayList<>();
        chatLore.add(Component.text("Show in chat", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        chatLore.add(Component.empty());
        chatLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
                .append(Component.text(chatEnabled ? "Enabled" : "Disabled",
                        chatEnabled ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        chatLore.add(Component.empty());
        chatLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        chatMeta.lore(chatLore);
        chatItem.setItemMeta(chatMeta);

        inventory.setItem(20, chatItem);

        // Title Display
        boolean titleEnabled = config.getConfig().getBoolean("first-join.display.title", true);
        ItemStack titleItem = new ItemStack(titleEnabled ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta titleMeta = titleItem.getItemMeta();
        titleMeta.displayName(Component.text("Title Display", NamedTextColor.LIGHT_PURPLE).decoration(TextDecoration.ITALIC, false));

        List<Component> titleLore = new ArrayList<>();
        titleLore.add(Component.text("Show as title/subtitle", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        titleLore.add(Component.empty());
        titleLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
                .append(Component.text(titleEnabled ? "Enabled" : "Disabled",
                        titleEnabled ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        titleLore.add(Component.empty());
        titleLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        titleMeta.lore(titleLore);
        titleItem.setItemMeta(titleMeta);

        inventory.setItem(22, titleItem);

        // Action Bar Display
        boolean actionbarEnabled = config.getConfig().getBoolean("first-join.display.actionbar", false);
        ItemStack actionbarItem = new ItemStack(actionbarEnabled ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta actionbarMeta = actionbarItem.getItemMeta();
        actionbarMeta.displayName(Component.text("Action Bar Display", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));

        List<Component> actionbarLore = new ArrayList<>();
        actionbarLore.add(Component.text("Show as action bar", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        actionbarLore.add(Component.empty());
        actionbarLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
                .append(Component.text(actionbarEnabled ? "Enabled" : "Disabled",
                        actionbarEnabled ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        actionbarLore.add(Component.empty());
        actionbarLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        actionbarMeta.lore(actionbarLore);
        actionbarItem.setItemMeta(actionbarMeta);

        inventory.setItem(24, actionbarItem);

        // Sound Toggle
        boolean soundEnabled = config.getConfig().getBoolean("first-join.sound.enabled", true);
        ItemStack soundItem = new ItemStack(soundEnabled ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta soundMeta = soundItem.getItemMeta();
        soundMeta.displayName(Component.text("Sound Effects", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));

        List<Component> soundLore = new ArrayList<>();
        soundLore.add(Component.text("Play sound on first join", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        soundLore.add(Component.empty());
        soundLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
                .append(Component.text(soundEnabled ? "Enabled" : "Disabled",
                        soundEnabled ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        soundLore.add(Component.empty());
        soundLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        soundMeta.lore(soundLore);
        soundItem.setItemMeta(soundMeta);

        inventory.setItem(14, soundItem);

        // Broadcast Toggle
        boolean broadcastEnabled = config.isFirstJoinBroadcastEnabled();
        ItemStack broadcastItem = new ItemStack(broadcastEnabled ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta broadcastMeta = broadcastItem.getItemMeta();
        broadcastMeta.displayName(Component.text("Broadcast First Join", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));

        List<Component> broadcastLore = new ArrayList<>();
        broadcastLore.add(Component.text("Announce to all players", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        broadcastLore.add(Component.empty());
        broadcastLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
                .append(Component.text(broadcastEnabled ? "Enabled" : "Disabled",
                        broadcastEnabled ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        broadcastLore.add(Component.empty());
        broadcastLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        broadcastMeta.lore(broadcastLore);
        broadcastItem.setItemMeta(broadcastMeta);

        inventory.setItem(16, broadcastItem);

        // Back button
        ItemStack backItem = new ItemStack(Material.ARROW);
        ItemMeta backMeta = backItem.getItemMeta();
        backMeta.displayName(Component.text("« Back", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
        backItem.setItemMeta(backMeta);

        inventory.setItem(49, backItem);

        // Fill empty slots with glass panes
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

            case 12: // Toggle Override Standard
                gui.toggleConfigValue("first-join.override-standard");
                gui.refreshGUI();
                break;

            case 14: // Toggle Sound
                gui.toggleConfigValue("first-join.sound.enabled");
                gui.refreshGUI();
                break;

            case 16: // Toggle Broadcast
                gui.toggleConfigValue("first-join.broadcast.enabled");
                gui.refreshGUI();
                break;

            case 20: // Toggle Chat
                gui.toggleConfigValue("first-join.display.chat");
                gui.refreshGUI();
                break;

            case 22: // Toggle Title
                gui.toggleConfigValue("first-join.display.title");
                gui.refreshGUI();
                break;

            case 24: // Toggle Action Bar
                gui.toggleConfigValue("first-join.display.actionbar");
                gui.refreshGUI();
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
