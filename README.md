# KaizenWelcome

**Advanced welcome messages & MOTD customization for Minecraft servers**

A feature-rich Paper/Spigot plugin with MiniMessage support, in-game GUI editor, permission groups, and comprehensive customization options.

## ✨ What Makes It Special

- 🎨 **15+ Gradient Presets** - Modern clean gradients + classic color schemes
- 🎮 **Full In-Game Editor** - Edit all messages without touching config files
- 💬 **Chat-Based Input** - Type new messages directly in chat with cancel support
- 🎯 **Permission Groups** - Different messages for VIP, Staff, Donors
- 🎊 **First-Join System** - Special welcome for new players with broadcasts
- 📜 **Dynamic MOTD** - Rotating server list messages with gradients
- 🔊 **Sound Effects** - Customizable sounds on join events
- 📊 **8 Placeholders** - Player info, server stats, time/date
- 🖼️ **Multiple Display Modes** - Chat, titles, subtitles, action bars
- ⚙️ **Easy Configuration** - Intuitive GUI with live preview

## Features

### 🎨 Full Gradient Support
- **Multiple gradients** in a single message
- **15+ pre-built gradient presets** - Modern (blue-purple, cyan-blue, etc.) + Classic (rainbow, fire, ocean, sunset, etc.)
- **Custom gradient creation** with any hex colors
- **MiniMessage formatting** for rich text styling (bold, italic, hover, click events)

### 👋 Welcome Messages
- **Multiple display modes**: Chat, Title, Subtitle, Action Bar
- **Message rotation**: Random, Sequential, or First-only
- **Configurable delay** before sending messages
- **Sound effects** on player join
- **Multiple message variants** for variety

### 🎊 First-Join Messages
- **Special messages** for new players
- **Broadcast announcements** when someone joins for the first time
- **Customizable** titles, subtitles, and chat messages
- **Separate configuration** from regular welcome messages

### 🎯 Permission-Based Messages
- **Custom messages per group** (VIP, Staff, etc.)
- **Priority system** for multiple permission groups
- **Per-group titles and sounds**

### 📜 Server MOTD
- **Gradient-enabled** server list messages
- **Multiple MOTD variants** with rotation
- **Placeholder support** for dynamic content

### 🎮 Interactive GUI
- **Full in-game editor** - Edit all messages directly from the game
- **Chat-based input** - Type new messages in chat with cancel support
- **Visual configuration** - Toggle settings with intuitive menus
- **Live preview** - See your changes immediately
- **Gradient preset browser** - Browse and test color schemes
- **No file editing required** - Everything configurable in-game
- **Modern design** - Beautiful, organized menus with borders and icons

### 🔧 Placeholders
- `%player%` - Player name
- `%displayname%` - Player display name
- `%join_count%` - Player's total joins
- `%total_players%` - Total unique players
- `%online%` - Current online players
- `%max%` - Max server capacity
- `%world%` - Player's current world
- `%time%` - Current server time
- `%date%` - Current date

## Commands

| Command | Description | Permission | Aliases |
|---------|-------------|------------|---------|
| `/kwelcome` | Show help menu | `kwelcome.command` | `/kw`, `/welcome` |
| `/kwelcome gui` | Open the main configuration GUI | `kwelcome.command.gui` | - |
| `/kwelcome reload` | Reload configuration from file | `kwelcome.command.reload` | - |
| `/kwelcome preview` | Preview your welcome messages | `kwelcome.command.preview` | - |
| `/kwelcome set <path> <value>` | Set a configuration value | `kwelcome.command.set` | - |

### GUI Navigation
Once in the GUI, you can:
- **Edit Welcome Messages** - Modify chat messages, titles, and action bars
- **Edit MOTD** - Customize server list messages (line 1 & line 2)
- **Edit First Join** - Configure messages for new players
- **Toggle Settings** - Enable/disable features with click
- **Type "cancel"** in chat to exit editing and return to the GUI

## Permissions

### Admin Permission
- `kwelcome.admin` - Grants all permissions (default: op)

### Basic Permissions
- `kwelcome.view` - View welcome messages (default: true)
- `kwelcome.edit` - Edit configuration values (default: op)
- `kwelcome.reload` - Reload plugin configuration (default: op)

### Command Permissions
- `kwelcome.command` - Use the base /kwelcome command (default: true)
- `kwelcome.command.gui` - Use /kwelcome gui (default: op)
- `kwelcome.command.reload` - Use /kwelcome reload (default: op)
- `kwelcome.command.set` - Use /kwelcome set (default: op)
- `kwelcome.command.preview` - Use /kwelcome preview (default: true)

### GUI Permissions
- `kwelcome.gui` - Open the configuration GUI (default: op)
- `kwelcome.gui.edit` - Edit settings through GUI (default: op)

### Group Permissions
Create custom welcome messages for specific groups:
- `kwelcome.group.vip` - VIP welcome messages (default: false)
- `kwelcome.group.staff` - Staff welcome messages (default: false)
- `kwelcome.group.donor` - Donor welcome messages (default: false)

Configure these in `config.yml` under `permission-groups`

## Gradient Examples

### Pre-built Presets
```yaml
# Modern Clean Gradients:
<gradient:blue-purple>Blue Purple Text</gradient>    # #3b82f6 → #8b5cf6
<gradient:cyan-blue>Cyan Blue Text</gradient>        # #06b6d4 → #3b82f6
<gradient:purple-pink>Purple Pink Text</gradient>    # #8b5cf6 → #ec4899
<gradient:green-teal>Green Teal Text</gradient>      # #10b981 → #14b8a6
<gradient:gold-amber>Gold Amber Text</gradient>      # #fbbf24 → #f59e0b
<gradient:red-crimson>Red Crimson Text</gradient>    # #ef4444 → #dc2626

# Classic Gradients:
<gradient:rainbow>Rainbow Text</gradient>
<gradient:fire>Fire Text</gradient>
<gradient:ocean>Ocean Text</gradient>
<gradient:sunset>Sunset Text</gradient>
<gradient:lava>Lava Text</gradient>
<gradient:ice>Ice Text</gradient>
```

### Custom Gradients
```yaml
# Two colors:
<gradient:#FF0000:#0000FF>Red to Blue</gradient>

# Multiple colors:
<gradient:#FF0000:#00FF00:#0000FF>Red to Green to Blue</gradient>
```

### Mixed Formatting
```yaml
# Combine gradients with other MiniMessage tags:
<gradient:rainbow><bold>Bold Rainbow Text</bold></gradient>
<gradient:fire><italic>Italic Fire Text</italic></gradient>
```

## Configuration

The plugin creates a comprehensive `config.yml` with sections for:
- **Welcome messages** - Chat, title, subtitle, and actionbar variants
- **First-join messages** - Special messages for new players with broadcast
- **MOTD configuration** - Multi-line server list messages with rotation
- **Permission-based messages** - Custom messages for VIP, Staff, Donor groups
- **Gradient presets** - 15+ pre-built color schemes (modern + classic)
- **Sound effects** - Customizable sounds for join events
- **Display settings** - Control where messages appear
- **Selection modes** - Random, sequential, or first-only message selection

### Quick Start
1. Install the plugin in your `plugins/` folder
2. Start the server to generate the default config
3. Use `/kwelcome gui` to open the in-game editor
4. Click "Edit Messages" to customize your welcome messages
5. Use `/kwelcome reload` to apply changes

See `config.yml` for detailed configuration options and MiniMessage formatting guide.

## Building

```bash
./gradlew build
```

The compiled JAR will be in `build/libs/KaizenWelcome-1.0.jar`

## Testing

Run a test server with the plugin loaded:
```bash
./gradlew runServer
```

## Requirements

- **Minecraft**: 1.21+
- **Server**: Paper 1.21.8+ (or compatible fork)
- **Java**: 21+

## Support

For issues, questions, or suggestions, please contact the author: **Timiliris_420**

## License

Created by Timiliris_420
