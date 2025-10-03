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
 * GUI for managing MOTD (Message of the Day)
 */
public class MOTDGUI implements Listener {

    private final KaizenWelcome plugin;
    private final ConfigManager config;
    private final Player player;
    private final Inventory inventory;

    private static final Map<UUID, MOTDGUI> openMOTDGUIs = new HashMap<>();

    public MOTDGUI(KaizenWelcome plugin, ConfigManager config, Player player) {
        this.plugin = plugin;
        this.config = config;
        this.player = player;

        if (player != null) {
            Component title = MessageFormatter.format("<gradient:aqua:blue>MOTD Configuration</gradient>");
            this.inventory = Bukkit.createInventory(null, 27, title);
            setupItems();
        } else {
            this.inventory = null;
        }
    }

    private void setupItems() {
        // Enable/Disable MOTD
        ItemStack toggleItem = new ItemStack(config.isMOTDEnabled() ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta toggleMeta = toggleItem.getItemMeta();
        toggleMeta.displayName(Component.text("MOTD: ", NamedTextColor.GOLD)
                .append(Component.text(config.isMOTDEnabled() ? "ENABLED" : "DISABLED",
                        config.isMOTDEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));

        List<Component> toggleLore = new ArrayList<>();
        toggleLore.add(Component.empty());
        toggleLore.add(Component.text("Toggle server list MOTD", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        toggleLore.add(Component.empty());
        toggleLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        toggleMeta.lore(toggleLore);
        toggleItem.setItemMeta(toggleMeta);
        inventory.setItem(10, toggleItem);

        // Rotation Mode
        String mode = config.getMOTDRotationMode();
        ItemStack modeItem = new ItemStack(Material.COMPASS);
        ItemMeta modeMeta = modeItem.getItemMeta();
        modeMeta.displayName(Component.text("Rotation Mode", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));

        List<Component> modeLore = new ArrayList<>();
        modeLore.add(Component.empty());
        modeLore.add(Component.text("Current: " + mode, NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.empty());
        modeLore.add(Component.text("RANDOM - Random MOTD", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.text("SEQUENTIAL - In order", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        modeLore.add(Component.empty());
        modeLore.add(Component.text("Click to toggle", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        modeMeta.lore(modeLore);
        modeItem.setItemMeta(modeMeta);
        inventory.setItem(12, modeItem);

        // Preview Current MOTD
        ItemStack previewItem = new ItemStack(Material.SPYGLASS);
        ItemMeta previewMeta = previewItem.getItemMeta();
        previewMeta.displayName(Component.text("Preview MOTD", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));

        List<Component> previewLore = new ArrayList<>();
        previewLore.add(Component.empty());
        previewLore.add(Component.text("View current MOTD messages", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        previewLore.add(Component.empty());
        previewLore.add(Component.text("Click to preview", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        previewMeta.lore(previewLore);
        previewItem.setItemMeta(previewMeta);
        inventory.setItem(14, previewItem);

        // Edit Messages Button
        ItemStack editItem = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta editMeta = editItem.getItemMeta();
        editMeta.displayName(Component.text("Edit Messages", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));

        List<Component> editLore = new ArrayList<>();
        editLore.add(Component.empty());
        editLore.add(Component.text("Edit MOTD message text", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        editLore.add(Component.text("using chat-based editor", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        editLore.add(Component.empty());
        editLore.add(Component.text("Click to open editor", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        editMeta.lore(editLore);
        editItem.setItemMeta(editMeta);
        inventory.setItem(16, editItem);

        // Back button
        ItemStack backItem = new ItemStack(Material.ARROW);
        ItemMeta backMeta = backItem.getItemMeta();
        backMeta.displayName(Component.text("« Back to Main Menu", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
        backItem.setItemMeta(backMeta);
        inventory.setItem(22, backItem);

        // Fill empty slots
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.displayName(Component.empty());
        filler.setItemMeta(fillerMeta);

        for (int i = 0; i < 27; i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, filler);
            }
        }
    }

    public void open() {
        player.openInventory(inventory);
        openMOTDGUIs.put(player.getUniqueId(), this);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player clicker = (Player) event.getWhoClicked();
        MOTDGUI gui = openMOTDGUIs.get(clicker.getUniqueId());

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
            case 10: // Toggle MOTD Enabled
                gui.toggleConfigValue("motd.enabled");
                gui.refreshGUI();
                break;

            case 12: // Toggle Rotation Mode
                gui.toggleRotationMode();
                gui.refreshGUI();
                break;

            case 14: // Preview MOTD
                gui.previewMOTD(clicker);
                break;

            case 16: // Edit Messages
                MessageEditGUI editGUI = new MessageEditGUI(gui.plugin, gui.config, clicker, "motd");
                editGUI.open();
                break;

            case 22: // Back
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

    private void toggleRotationMode() {
        String current = config.getMOTDRotationMode();
        String next = current.equalsIgnoreCase("RANDOM") ? "SEQUENTIAL" : "RANDOM";

        config.getConfig().set("motd.rotation-mode", next);
        plugin.saveConfig();
        config.reload();
    }

    private void previewMOTD(Player player) {
        player.sendMessage(Component.text("═══════════════════════════", NamedTextColor.DARK_GRAY));
        player.sendMessage(MessageFormatter.format("<gradient:aqua:blue>MOTD Preview:</gradient>"));
        player.sendMessage(Component.empty());

        List<?> messages = config.getConfig().getList("motd.messages");
        if (messages == null || messages.isEmpty()) {
            player.sendMessage(Component.text("No MOTD messages configured!", NamedTextColor.RED));
        } else {
            for (int i = 0; i < messages.size(); i++) {
                org.bukkit.configuration.ConfigurationSection section =
                    config.getConfig().getConfigurationSection("motd.messages." + i);

                if (section != null) {
                    String line1 = section.getString("line1", "");
                    String line2 = section.getString("line2", "");

                    player.sendMessage(Component.text("Message " + (i + 1) + ":", NamedTextColor.GOLD));

                    if (!line1.isEmpty()) {
                        player.sendMessage(MessageFormatter.format(line1, player));
                    }
                    if (!line2.isEmpty()) {
                        player.sendMessage(MessageFormatter.format(line2, player));
                    }

                    player.sendMessage(Component.empty());
                }
            }
        }

        player.sendMessage(Component.text("═══════════════════════════", NamedTextColor.DARK_GRAY));
    }

    private void refreshGUI() {
        inventory.clear();
        setupItems();
    }

    public static void registerListener(KaizenWelcome plugin, ConfigManager config) {
        Bukkit.getPluginManager().registerEvents(new MOTDGUI(plugin, config, null), plugin);
    }
}
