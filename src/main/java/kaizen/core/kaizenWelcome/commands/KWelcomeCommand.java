package kaizen.core.kaizenWelcome.commands;

import kaizen.core.kaizenWelcome.KaizenWelcome;
import kaizen.core.kaizenWelcome.config.ConfigManager;
import kaizen.core.kaizenWelcome.formatters.MessageFormatter;
import kaizen.core.kaizenWelcome.gui.MainGUI;
import kaizen.core.kaizenWelcome.utils.Permissions;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Main command handler for /kwelcome
 */
public class KWelcomeCommand implements CommandExecutor, TabCompleter {

    private final KaizenWelcome plugin;
    private final ConfigManager config;

    public KWelcomeCommand(KaizenWelcome plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload":
                return handleReload(sender);

            case "gui":
                return handleGUI(sender);

            case "preview":
                return handlePreview(sender, args);

            case "help":
            default:
                sendHelp(sender);
                return true;
        }
    }

    /**
     * Handles the reload subcommand
     */
    private boolean handleReload(CommandSender sender) {
        if (!Permissions.has(sender, Permissions.RELOAD)) {
            sender.sendMessage(Component.text("You don't have permission to reload the configuration.", NamedTextColor.RED));
            return true;
        }

        config.reload();
        plugin.getGradientPresets().reload();

        // Re-register gradient presets with MessageFormatter after reload
        MessageFormatter.setGradientPresets(plugin.getGradientPresets());

        sender.sendMessage(MessageFormatter.format("<gradient:#008000:#00FF00>Configuration reloaded successfully!</gradient>"));
        return true;
    }

    /**
     * Handles the GUI subcommand
     */
    private boolean handleGUI(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("Only players can open the GUI.", NamedTextColor.RED));
            return true;
        }

        Player player = (Player) sender;

        if (!Permissions.has(player, Permissions.GUI)) {
            player.sendMessage(Component.text("You don't have permission to open the GUI.", NamedTextColor.RED));
            return true;
        }

        MainGUI gui = new MainGUI(plugin, config, player);
        gui.open();

        return true;
    }

    /**
     * Handles the preview subcommand
     */
    private boolean handlePreview(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("Only players can preview messages.", NamedTextColor.RED));
            return true;
        }

        Player player = (Player) sender;

        if (!Permissions.has(player, Permissions.COMMAND_PREVIEW)) {
            player.sendMessage(Component.text("You don't have permission to preview messages.", NamedTextColor.RED));
            return true;
        }

        if (args.length < 2) {
            player.sendMessage(Component.text("Usage: /kwelcome preview <text>", NamedTextColor.YELLOW));
            return true;
        }

        // Join all args after "preview" to form the message
        StringBuilder messageBuilder = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            if (i > 1) {
                messageBuilder.append(" ");
            }
            messageBuilder.append(args[i]);
        }

        String message = messageBuilder.toString();
        Component formatted = MessageFormatter.format(message, player);

        player.sendMessage(Component.text("Preview:", NamedTextColor.GRAY));
        player.sendMessage(formatted);

        return true;
    }

    /**
     * Sends help message
     */
    private void sendHelp(CommandSender sender) {
        Component header = MessageFormatter.format("<gradient:gold:yellow>=== KaizenWelcome Help ===</gradient>");
        Component reload = Component.text("/kwelcome reload", NamedTextColor.AQUA)
                .append(Component.text(" - Reload configuration", NamedTextColor.GRAY));
        Component gui = Component.text("/kwelcome gui", NamedTextColor.AQUA)
                .append(Component.text(" - Open configuration GUI", NamedTextColor.GRAY));
        Component preview = Component.text("/kwelcome preview <text>", NamedTextColor.AQUA)
                .append(Component.text(" - Preview formatted message", NamedTextColor.GRAY));
        Component help = Component.text("/kwelcome help", NamedTextColor.AQUA)
                .append(Component.text(" - Show this help", NamedTextColor.GRAY));

        sender.sendMessage(header);
        sender.sendMessage(reload);
        sender.sendMessage(gui);
        sender.sendMessage(preview);
        sender.sendMessage(help);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            List<String> subCommands = Arrays.asList("reload", "gui", "preview", "help");
            String input = args[0].toLowerCase();

            for (String subCommand : subCommands) {
                if (subCommand.startsWith(input)) {
                    completions.add(subCommand);
                }
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("preview")) {
            // Suggest some example text for preview
            completions.add("<gradient:rainbow>Example");
            completions.add("<gradient:gold:yellow>Text");
        }

        return completions;
    }
}
