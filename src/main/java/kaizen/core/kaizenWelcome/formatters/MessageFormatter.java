package kaizen.core.kaizenWelcome.formatters;

import kaizen.core.kaizenWelcome.utils.PlaceholderUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles message formatting with MiniMessage support and gradients
 */
public class MessageFormatter {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.legacySection();
    // Pattern matches <gradient:NAME> where NAME has no colons (preset names only)
    private static final Pattern PRESET_PATTERN = Pattern.compile("<gradient:([a-zA-Z_-]+)>(?![^<]*:)");

    private static GradientPresets gradientPresets;

    /**
     * Sets the gradient presets instance
     */
    public static void setGradientPresets(GradientPresets presets) {
        gradientPresets = presets;
    }

    /**
     * Expands gradient presets in a message
     */
    private static String expandPresets(String message) {
        if (message == null || gradientPresets == null) {
            return message;
        }

        // Find all gradient tags and check if they're presets
        Pattern allGradients = Pattern.compile("<gradient:([^>]+)>");
        Matcher matcher = allGradients.matcher(message);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String content = matcher.group(1);

            // If it contains a colon, it's a regular gradient, not a preset
            if (content.contains(":")) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(0)));
                continue;
            }

            // Try to get preset
            String[] colors = gradientPresets.getPreset(content);

            if (colors != null && colors.length > 0) {
                // Build the expanded gradient tag
                StringBuilder gradient = new StringBuilder("<gradient");
                for (String color : colors) {
                    gradient.append(":").append(color);
                }
                gradient.append(">");
                matcher.appendReplacement(result, Matcher.quoteReplacement(gradient.toString()));
            } else {
                // Not a preset, keep as is
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(0)));
            }
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * Formats a single message with placeholders and MiniMessage formatting
     */
    public static Component format(String message, Player player) {
        if (message == null || message.isEmpty()) {
            return Component.empty();
        }

        // Expand gradient presets first
        String expanded = expandPresets(message);

        // Replace placeholders
        String processed = PlaceholderUtil.replacePlaceholders(expanded, player);

        // Parse MiniMessage formatting
        return MINI_MESSAGE.deserialize(processed);
    }

    /**
     * Formats a message without a player context
     */
    public static Component format(String message) {
        if (message == null || message.isEmpty()) {
            return Component.empty();
        }

        // Expand gradient presets first
        String expanded = expandPresets(message);

        // Replace placeholders without player context
        String processed = PlaceholderUtil.replacePlaceholders(expanded);

        // Parse MiniMessage formatting
        return MINI_MESSAGE.deserialize(processed);
    }

    /**
     * Formats a list of messages
     */
    public static List<Component> formatList(List<String> messages, Player player) {
        List<Component> formatted = new ArrayList<>();
        for (String message : messages) {
            formatted.add(format(message, player));
        }
        return formatted;
    }

    /**
     * Formats a list of messages without player context
     */
    public static List<Component> formatList(List<String> messages) {
        List<Component> formatted = new ArrayList<>();
        for (String message : messages) {
            formatted.add(format(message));
        }
        return formatted;
    }

    /**
     * Converts a legacy color code string to a Component
     */
    public static Component fromLegacy(String legacy) {
        if (legacy == null || legacy.isEmpty()) {
            return Component.empty();
        }
        return LEGACY_SERIALIZER.deserialize(legacy);
    }

    /**
     * Converts a Component to legacy color codes
     */
    public static String toLegacy(Component component) {
        return LEGACY_SERIALIZER.serialize(component);
    }

    /**
     * Checks if a string contains MiniMessage tags
     */
    public static boolean hasMiniMessageTags(String text) {
        return text != null && (text.contains("<") && text.contains(">"));
    }

    /**
     * Strips all MiniMessage formatting from a string
     */
    public static String stripFormatting(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        Component component = MINI_MESSAGE.deserialize(text);
        return LEGACY_SERIALIZER.serialize(component).replaceAll("§.", "");
    }

    /**
     * Creates a gradient text between two colors
     */
    public static String createGradient(String text, String startColor, String endColor) {
        return "<gradient:" + startColor + ":" + endColor + ">" + text + "</gradient>";
    }

    /**
     * Creates a gradient text with multiple colors
     */
    public static String createMultiGradient(String text, String... colors) {
        if (colors == null || colors.length < 2) {
            return text;
        }

        StringBuilder gradient = new StringBuilder("<gradient");
        for (String color : colors) {
            gradient.append(":").append(color);
        }
        gradient.append(">").append(text).append("</gradient>");
        return gradient.toString();
    }

    /**
     * Creates a rainbow gradient text
     */
    public static String createRainbow(String text) {
        return "<rainbow>" + text + "</rainbow>";
    }
}
