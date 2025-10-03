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
        // Welcome Messages (centered)
        ItemStack welcomeItem = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta welcomeMeta = welcomeItem.getItemMeta();
        welcomeMeta.displayName(Component.text("Welcome Messages", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));

        List<Component> welcomeLore = new ArrayList<>();
        welcomeLore.add(Component.text("Configure welcome messages", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        welcomeLore.add(Component.empty());
        welcomeLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
                .append(Component.text(config.isWelcomeEnabled() ? "Enabled" : "Disabled",
                        config.isWelcomeEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        welcomeLore.add(Component.empty());
        welcomeLore.add(Component.text("Click to configure", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        welcomeMeta.lore(welcomeLore);
        welcomeItem.setItemMeta(welcomeMeta);

        inventory.setItem(11, welcomeItem);

        // MOTD (centered)
        ItemStack motdItem = new ItemStack(Material.PAINTING);
        ItemMeta motdMeta = motdItem.getItemMeta();
        motdMeta.displayName(Component.text("Server MOTD", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));

        List<Component> motdLore = new ArrayList<>();
        motdLore.add(Component.text("Configure server list message", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        motdLore.add(Component.empty());
        motdLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
                .append(Component.text(config.isMOTDEnabled() ? "Enabled" : "Disabled",
                        config.isMOTDEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        motdLore.add(Component.empty());
        motdLore.add(Component.text("Click to configure", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        motdMeta.lore(motdLore);
        motdItem.setItemMeta(motdMeta);

        inventory.setItem(13, motdItem);

        // First Join Settings (centered)
        ItemStack firstJoinItem = new ItemStack(Material.TOTEM_OF_UNDYING);
        ItemMeta firstJoinMeta = firstJoinItem.getItemMeta();
        firstJoinMeta.displayName(Component.text("First Join Messages", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));

        List<Component> firstJoinLore = new ArrayList<>();
        firstJoinLore.add(Component.text("Configure first-time join messages", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        firstJoinLore.add(Component.empty());
        firstJoinLore.add(Component.text("Status: ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)
                .append(Component.text(config.isFirstJoinEnabled() ? "Enabled" : "Disabled",
                        config.isFirstJoinEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)));
        firstJoinLore.add(Component.empty());
        firstJoinLore.add(Component.text("Edit in config.yml", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        firstJoinMeta.lore(firstJoinLore);
        firstJoinItem.setItemMeta(firstJoinMeta);

        inventory.setItem(15, firstJoinItem);

        // Reload Config (bottom center)
        ItemStack reloadItem = new ItemStack(Material.REDSTONE);
        ItemMeta reloadMeta = reloadItem.getItemMeta();
        reloadMeta.displayName(Component.text("Reload Configuration", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));

        List<Component> reloadLore = new ArrayList<>();
        reloadLore.add(Component.text("Reload the plugin configuration", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        reloadLore.add(Component.empty());
        reloadLore.add(Component.text("Click to reload", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        reloadMeta.lore(reloadLore);
        reloadItem.setItemMeta(reloadMeta);

        inventory.setItem(49, reloadItem);

        // Info/Help (bottom right)
        ItemStack infoItem = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.displayName(Component.text("Information", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));

        List<Component> infoLore = new ArrayList<>();
        infoLore.add(Component.text("KaizenWelcome v1.0", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("by Timiliris_420", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.empty());
        infoLore.add(Component.text("Use MiniMessage formatting", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("in your messages!", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        infoMeta.lore(infoLore);
        infoItem.setItemMeta(infoMeta);

        inventory.setItem(53, infoItem);

        // Fill empty slots with glass panes
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.displayName(Component.empty());
        filler.setItemMeta(fillerMeta);

        // Fill bottom row except for reload and info
        for (int i = 45; i < 54; i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, filler);
            }
        }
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
            case 11: // Welcome Messages
                WelcomeMessageGUI welcomeGUI = new WelcomeMessageGUI(gui.plugin, gui.config, clicker);
                welcomeGUI.open();
                break;

            case 13: // MOTD
                MOTDGUI motdGUI = new MOTDGUI(gui.plugin, gui.config, clicker);
                motdGUI.open();
                break;

            case 15: // First Join
                FirstJoinGUI firstJoinGUI = new FirstJoinGUI(gui.plugin, gui.config, clicker);
                firstJoinGUI.open();
                break;

            case 49: // Reload
                if (Permissions.has(clicker, Permissions.RELOAD)) {
                    gui.config.reload();
                    gui.plugin.getGradientPresets().reload();
                    MessageFormatter.setGradientPresets(gui.plugin.getGradientPresets());
                    clicker.sendMessage(MessageFormatter.format("<gradient:#008000:#00FF00>Configuration reloaded!</gradient>"));
                    clicker.closeInventory();
                } else {
                    clicker.sendMessage(Component.text("You don't have permission to reload.", NamedTextColor.RED));
                }
                break;

            case 53: // Info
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
