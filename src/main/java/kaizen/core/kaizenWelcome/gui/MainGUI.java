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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Main configuration GUI
 */
public class MainGUI implements Listener {

    private final KaizenWelcome plugin;
    private final ConfigManager config;
    private final Player player;
    private final Inventory inventory;

    private static final Map<UUID, MainGUI> openGUIs = new HashMap<>();

    public MainGUI(KaizenWelcome plugin, ConfigManager config, Player player) {
        this.plugin = plugin;
        this.config = config;
        this.player = player;

        if (player != null) {
            // Only create inventory and setup items for real instances
            Component title = MessageFormatter.format("<gradient:gold:yellow>KaizenWelcome Settings</gradient>");
            this.inventory = Bukkit.createInventory(null, 54, title);
            setupItems();
        } else {
            // Dummy instance for listener registration
            this.inventory = null;
        }
    }

    /**
     * Sets up the GUI items
     */
    private void setupItems() {
        // ═══════════════ HEADER ═══════════════
        ItemStack headerItem = new ItemStack(Material.NETHER_STAR);
        ItemMeta headerMeta = headerItem.getItemMeta();
        headerMeta.displayName(MessageFormatter.format("<gradient:gold:yellow><bold>KaizenWelcome Settings</bold></gradient>"));
        List<Component> headerLore = new ArrayList<>();
        headerLore.add(Component.empty());
        headerLore.add(Component.text("Choose a category to configure", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        headerMeta.lore(headerLore);
        headerItem.setItemMeta(headerMeta);
        inventory.setItem(4, headerItem);

        // ═══════════════ MAIN OPTIONS ═══════════════
        // Welcome Messages
        ItemStack welcomeItem = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta welcomeMeta = welcomeItem.getItemMeta();
        welcomeMeta.displayName(MessageFormatter.format("<gradient:gold:yellow><bold>⭐ Welcome Messages</bold></gradient>"));

        List<Component> welcomeLore = new ArrayList<>();
        welcomeLore.add(Component.empty());
        welcomeLore.add(Component.text("Messages shown when", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        welcomeLore.add(Component.text("players join the server", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        welcomeLore.add(Component.empty());
        welcomeLore.add(Component.text("● ", config.isWelcomeEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED)
                .append(Component.text("Status: ", NamedTextColor.GRAY))
                .append(Component.text(config.isWelcomeEnabled() ? "Enabled ✓" : "Disabled ✗",
                        config.isWelcomeEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        welcomeLore.add(Component.empty());
        welcomeLore.add(Component.text("▶ Click to configure", NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        welcomeMeta.lore(welcomeLore);
        welcomeItem.setItemMeta(welcomeMeta);
        inventory.setItem(20, welcomeItem);

        // MOTD
        ItemStack motdItem = new ItemStack(Material.MAP);
        ItemMeta motdMeta = motdItem.getItemMeta();
        motdMeta.displayName(MessageFormatter.format("<gradient:aqua:blue><bold>🌐 Server MOTD</bold></gradient>"));

        List<Component> motdLore = new ArrayList<>();
        motdLore.add(Component.empty());
        motdLore.add(Component.text("Message shown in the", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        motdLore.add(Component.text("server list", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        motdLore.add(Component.empty());
        motdLore.add(Component.text("● ", config.isMOTDEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED)
                .append(Component.text("Status: ", NamedTextColor.GRAY))
                .append(Component.text(config.isMOTDEnabled() ? "Enabled ✓" : "Disabled ✗",
                        config.isMOTDEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        motdLore.add(Component.empty());
        motdLore.add(Component.text("▶ Click to configure", NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        motdMeta.lore(motdLore);
        motdItem.setItemMeta(motdMeta);
        inventory.setItem(22, motdItem);

        // First Join Settings
        ItemStack firstJoinItem = new ItemStack(Material.TOTEM_OF_UNDYING);
        ItemMeta firstJoinMeta = firstJoinItem.getItemMeta();
        firstJoinMeta.displayName(MessageFormatter.format("<gradient:#00FF00:#008000><bold>🎉 First Join Messages</bold></gradient>"));

        List<Component> firstJoinLore = new ArrayList<>();
        firstJoinLore.add(Component.empty());
        firstJoinLore.add(Component.text("Special messages for", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        firstJoinLore.add(Component.text("new players", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        firstJoinLore.add(Component.empty());
        firstJoinLore.add(Component.text("● ", config.isFirstJoinEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED)
                .append(Component.text("Status: ", NamedTextColor.GRAY))
                .append(Component.text(config.isFirstJoinEnabled() ? "Enabled ✓" : "Disabled ✗",
                        config.isFirstJoinEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        firstJoinLore.add(Component.empty());
        firstJoinLore.add(Component.text("▶ Click to configure", NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        firstJoinMeta.lore(firstJoinLore);
        firstJoinItem.setItemMeta(firstJoinMeta);
        inventory.setItem(24, firstJoinItem);

        // ═══════════════ BOTTOM ROW ═══════════════
        // Reload Config
        ItemStack reloadItem = new ItemStack(Material.RECOVERY_COMPASS);
        ItemMeta reloadMeta = reloadItem.getItemMeta();
        reloadMeta.displayName(Component.text("⟲ Reload Config", NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

        List<Component> reloadLore = new ArrayList<>();
        reloadLore.add(Component.empty());
        reloadLore.add(Component.text("Reload configuration from file", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        reloadLore.add(Component.empty());
        reloadLore.add(Component.text("Click to reload", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        reloadMeta.lore(reloadLore);
        reloadItem.setItemMeta(reloadMeta);
        inventory.setItem(48, reloadItem);

        // Info/Help
        ItemStack infoItem = new ItemStack(Material.KNOWLEDGE_BOOK);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.displayName(Component.text("ⓘ Plugin Info", NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

        List<Component> infoLore = new ArrayList<>();
        infoLore.add(Component.empty());
        infoLore.add(Component.text("KaizenWelcome v1.0", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("by Timiliris_420", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.empty());
        infoLore.add(Component.text("💡 Tip: Use MiniMessage", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("   formatting in messages!", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        infoMeta.lore(infoLore);
        infoItem.setItemMeta(infoMeta);
        inventory.setItem(50, infoItem);

        // Fill empty slots with decorative borders
        ItemStack borderItem = new ItemStack(Material.CYAN_STAINED_GLASS_PANE);
        ItemMeta borderMeta = borderItem.getItemMeta();
        borderMeta.displayName(Component.empty());
        borderItem.setItemMeta(borderMeta);

        // Top and bottom borders
        for (int i = 0; i < 9; i++) {
            if (inventory.getItem(i) == null) inventory.setItem(i, borderItem);
            if (i >= 45 && inventory.getItem(i) == null) inventory.setItem(i, borderItem);
        }

        // Side borders
        inventory.setItem(9, borderItem);
        inventory.setItem(17, borderItem);
        inventory.setItem(18, borderItem);
        inventory.setItem(26, borderItem);
        inventory.setItem(27, borderItem);
        inventory.setItem(35, borderItem);
        inventory.setItem(36, borderItem);
        inventory.setItem(44, borderItem);
    }

    /**
     * Opens the GUI for the player
     */
    public void open() {
        player.openInventory(inventory);
        openGUIs.put(player.getUniqueId(), this);
    }

    /**
     * Handles click events
     */
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player clicker = (Player) event.getWhoClicked();
        MainGUI gui = openGUIs.get(clicker.getUniqueId());

        if (gui == null || !event.getInventory().equals(gui.inventory)) {
            return;
        }

        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) {
            return;
        }

        int slot = event.getSlot();

        switch (slot) {
            case 20: // Welcome Messages
                WelcomeMessageGUI welcomeGUI = new WelcomeMessageGUI(gui.plugin, gui.config, clicker);
                welcomeGUI.open();
                break;

            case 22: // MOTD
                MOTDGUI motdGUI = new MOTDGUI(gui.plugin, gui.config, clicker);
                motdGUI.open();
                break;

            case 24: // First Join
                FirstJoinGUI firstJoinGUI = new FirstJoinGUI(gui.plugin, gui.config, clicker);
                firstJoinGUI.open();
                break;

            case 48: // Reload
                if (Permissions.has(clicker, Permissions.RELOAD)) {
                    gui.config.reload();
                    gui.plugin.getGradientPresets().reload();
                    MessageFormatter.setGradientPresets(gui.plugin.getGradientPresets());
                    clicker.sendMessage(MessageFormatter.format("<gradient:#008000:#00FF00>✓ Configuration reloaded!</gradient>"));
                    clicker.closeInventory();
                } else {
                    clicker.sendMessage(Component.text("You don't have permission to reload.", NamedTextColor.RED));
                }
                break;

            case 50: // Info
                // Do nothing, just info
                break;
        }
    }

    /**
     * Handles inventory close
     */
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getPlayer();
        openGUIs.remove(player.getUniqueId());
    }

    /**
     * Registers the GUI listener
     */
    public static void registerListener(KaizenWelcome plugin) {
        // Register a listener instance that handles all MainGUI events
        Bukkit.getPluginManager().registerEvents(new MainGUI(plugin, null, null), plugin);
    }
}
