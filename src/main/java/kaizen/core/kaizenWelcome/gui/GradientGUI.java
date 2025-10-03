package kaizen.core.kaizenWelcome.gui;

import kaizen.core.kaizenWelcome.KaizenWelcome;
import kaizen.core.kaizenWelcome.config.ConfigManager;
import kaizen.core.kaizenWelcome.formatters.GradientPresets;
import kaizen.core.kaizenWelcome.formatters.MessageFormatter;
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
 * GUI for viewing and previewing gradient presets
 */
public class GradientGUI implements Listener {

    private final KaizenWelcome plugin;
    private final ConfigManager config;
    private final Player player;
    private final Inventory inventory;

    private static final Map<UUID, GradientGUI> openGradientGUIs = new HashMap<>();

    // Material mapping for each preset (for visual variety)
    private static final Map<String, Material> PRESET_MATERIALS = new HashMap<>();

    static {
        PRESET_MATERIALS.put("rainbow", Material.PRISMARINE_SHARD);
        PRESET_MATERIALS.put("fire", Material.BLAZE_POWDER);
        PRESET_MATERIALS.put("ocean", Material.HEART_OF_THE_SEA);
        PRESET_MATERIALS.put("sunset", Material.ORANGE_DYE);
        PRESET_MATERIALS.put("purple-pink", Material.PURPLE_DYE);
        PRESET_MATERIALS.put("forest", Material.OAK_SAPLING);
        PRESET_MATERIALS.put("lava", Material.LAVA_BUCKET);
        PRESET_MATERIALS.put("ice", Material.ICE);
        PRESET_MATERIALS.put("cherry", Material.PINK_DYE);
        PRESET_MATERIALS.put("emerald", Material.EMERALD);
    }

    public GradientGUI(KaizenWelcome plugin, ConfigManager config, Player player) {
        this.plugin = plugin;
        this.config = config;
        this.player = player;

        if (player != null) {
            // Only create inventory and setup items for real instances
            Component title = MessageFormatter.format("<gradient:rainbow>Gradient Presets</gradient>");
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
        GradientPresets presets = plugin.getGradientPresets();
        Set<String> presetNames = presets.getPresetNames();

        int slot = 0;
        for (String presetName : presetNames) {
            if (slot >= 45) break; // Leave space for controls

            String[] colors = presets.getPreset(presetName);
            if (colors == null) continue;

            Material material = PRESET_MATERIALS.getOrDefault(presetName, Material.PAPER);
            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();

            // Create formatted preset name
            String displayName = capitalize(presetName.replace("-", " "));
            Component nameComponent = MessageFormatter.format(presets.applyPreset(presetName, displayName));
            meta.displayName(nameComponent.decoration(TextDecoration.ITALIC, false));

            List<Component> lore = new ArrayList<>();
            lore.add(Component.empty());
            lore.add(Component.text("Colors: ", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));

            // Show first few colors
            for (int i = 0; i < Math.min(colors.length, 5); i++) {
                lore.add(Component.text("  " + colors[i], NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
            }
            if (colors.length > 5) {
                lore.add(Component.text("  ... and " + (colors.length - 5) + " more", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
            }

            lore.add(Component.empty());
            lore.add(Component.text("Click to preview!", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));

            meta.lore(lore);
            item.setItemMeta(meta);

            inventory.setItem(slot, item);
            slot++;
        }

        // Back button
        ItemStack backItem = new ItemStack(Material.ARROW);
        ItemMeta backMeta = backItem.getItemMeta();
        backMeta.displayName(Component.text("« Back", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));

        List<Component> backLore = new ArrayList<>();
        backLore.add(Component.text("Return to main menu", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        backMeta.lore(backLore);
        backItem.setItemMeta(backMeta);

        inventory.setItem(49, backItem);

        // Info item
        ItemStack infoItem = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.displayName(Component.text("Gradient Info", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));

        List<Component> infoLore = new ArrayList<>();
        infoLore.add(Component.text("Use gradients in messages:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("<gradient:preset>text</gradient>", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.empty());
        infoLore.add(Component.text("Or custom colors:", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        infoLore.add(Component.text("<gradient:#FF0000:#0000FF>text</gradient>", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
        infoMeta.lore(infoLore);
        infoItem.setItemMeta(infoMeta);

        inventory.setItem(53, infoItem);

        // Fill empty slots
        ItemStack filler = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.displayName(Component.empty());
        filler.setItemMeta(fillerMeta);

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
        openGradientGUIs.put(player.getUniqueId(), this);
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
        GradientGUI gui = openGradientGUIs.get(clicker.getUniqueId());

        if (gui == null || !event.getInventory().equals(gui.inventory)) {
            return;
        }

        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) {
            return;
        }

        int slot = event.getSlot();

        if (slot == 49) {
            // Back button
            MainGUI mainGUI = new MainGUI(gui.plugin, gui.config, clicker);
            mainGUI.open();
            return;
        }

        if (slot < 45) {
            // Preview gradient
            ItemMeta meta = clicked.getItemMeta();
            if (meta != null && meta.displayName() != null) {
                Component name = meta.displayName();

                clicker.sendMessage(Component.text("═══════════════════════════", NamedTextColor.DARK_GRAY));
                clicker.sendMessage(Component.text("Gradient Preview:", NamedTextColor.GOLD));
                clicker.sendMessage(name);
                clicker.sendMessage(Component.text("The quick brown fox jumps over the lazy dog").color(NamedTextColor.GRAY));
                clicker.sendMessage(Component.text("1234567890").color(NamedTextColor.GRAY));
                clicker.sendMessage(Component.text("═══════════════════════════", NamedTextColor.DARK_GRAY));
            }
        }
    }

    /**
     * Capitalizes the first letter of each word
     */
    private String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        String[] words = text.split(" ");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        return result.toString().trim();
    }

    /**
     * Registers the GUI listener
     */
    public static void registerListener(KaizenWelcome plugin, ConfigManager config) {
        // Register a listener instance that handles all GradientGUI events
        Bukkit.getPluginManager().registerEvents(new GradientGUI(plugin, config, null), plugin);
    }
}
