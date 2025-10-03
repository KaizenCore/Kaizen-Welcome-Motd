# KaizenWelcome

A feature-rich Paper/Spigot Minecraft plugin for customizing welcome messages and server MOTD with full gradient support.

## Features

### 🎨 Full Gradient Support
- **Multiple gradients** in a single message
- **10+ pre-built gradient presets** (rainbow, fire, ocean, sunset, purple-pink, forest, lava, ice, cherry, emerald)
- **Custom gradient creation** with any hex colors
- **MiniMessage formatting** for rich text styling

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
- **Easy configuration** through in-game menus
- **Gradient preview** system
- **Visual preset browser**
- **No file editing required**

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
| `/kwelcome reload` | Reload configuration | `kwelcome.reload` | - |
| `/kwelcome gui` | Open GUI menu | `kwelcome.gui` | - |
| `/kwelcome preview <text>` | Preview formatted message | `kwelcome.command.preview` | - |

## Permissions

### Main Permissions
- `kwelcome.admin` - Grants all permissions (default: op)
- `kwelcome.view` - See welcome messages (default: true)
- `kwelcome.edit` - Edit configuration (default: op)
- `kwelcome.gui` - Open GUI menu (default: op)
- `kwelcome.reload` - Reload config (default: op)

### Group Permissions
- `kwelcome.group.vip` - VIP welcome messages
- `kwelcome.group.staff` - Staff welcome messages

## Gradient Examples

### Pre-built Presets
```yaml
# Use presets in config.yml:
<gradient:rainbow>Rainbow Text</gradient>
<gradient:fire>Fire Text</gradient>
<gradient:ocean>Ocean Text</gradient>
<gradient:sunset>Sunset Text</gradient>
<gradient:purple-pink>Purple Pink Text</gradient>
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
- Welcome messages (chat, title, subtitle, actionbar)
- First-join messages
- MOTD configuration
- Permission-based messages
- Gradient presets
- Sound effects
- Placeholder settings

See `config.yml` for detailed configuration options.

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
