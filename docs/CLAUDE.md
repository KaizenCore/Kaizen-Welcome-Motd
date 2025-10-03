# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

KaizenWelcome is a Paper/Spigot Minecraft plugin that provides advanced welcome message customization with full gradient support, MOTD management, and an interactive GUI. It targets Minecraft 1.21 and uses Paper API 1.21.8-R0.1-SNAPSHOT with Adventure API for text formatting.

## Build System

This project uses Gradle with the Gradle wrapper. Java 21 is required.

### Common Commands

- **Build the plugin**: `./gradlew build`
- **Run a test server**: `./gradlew runServer`
  - Uses the `xyz.jpenilla.run-paper` plugin to spin up a local Minecraft 1.21 server with the plugin loaded
- **Clean build artifacts**: `./gradlew clean`
- **Compile Java sources**: `./gradlew compileJava`

The built plugin JAR will be located in `build/libs/` after running the build command.

## Project Structure

### Package Organization
```
kaizen.core.kaizenWelcome/
├── KaizenWelcome.java          # Main plugin class
├── commands/                    # Command handlers
│   └── KWelcomeCommand.java    # Main /kwelcome command
├── config/                      # Configuration management
│   └── ConfigManager.java      # Config access and validation
├── listeners/                   # Event handlers
│   ├── PlayerJoinListener.java # Welcome message handling
│   └── ServerListPingListener.java # MOTD handling
├── gui/                         # Inventory-based GUIs
│   ├── MainGUI.java            # Main configuration menu
│   └── GradientGUI.java        # Gradient preset browser
├── formatters/                  # Message formatting
│   ├── MessageFormatter.java   # MiniMessage integration
│   └── GradientPresets.java    # Gradient preset manager
└── utils/                       # Utility classes
    ├── Permissions.java        # Permission constants
    └── PlaceholderUtil.java    # Placeholder replacement
```

### Key Components

1. **ConfigManager** (`config/ConfigManager.java`)
   - Handles loading and accessing `config.yml`
   - Provides getter methods for all configuration values
   - Supports hot-reloading

2. **MessageFormatter** (`formatters/MessageFormatter.java`)
   - Integrates Adventure API's MiniMessage for text formatting
   - Supports gradients, colors, and rich text
   - Handles placeholder replacement via PlaceholderUtil

3. **GradientPresets** (`formatters/GradientPresets.java`)
   - Manages 10+ built-in gradient presets (rainbow, fire, ocean, etc.)
   - Loads custom presets from config
   - Provides gradient application utilities

4. **PlayerJoinListener** (`listeners/PlayerJoinListener.java`)
   - Handles welcome messages on player join
   - Supports multiple display modes (chat, title, subtitle, actionbar)
   - Implements message rotation (random/sequential)
   - Handles first-join detection and permission-based messages

5. **GUI System** (`gui/MainGUI.java`, `gui/GradientGUI.java`)
   - Inventory-based configuration interface
   - Live gradient preview system
   - Visual preset browser

## Architecture Notes

### Text Formatting
- Uses **Adventure API** (MiniMessage) for all text formatting
- MiniMessage format: `<gradient:color1:color2>text</gradient>`
- Supports multiple gradients per message
- Hex color support: `#RRGGBB`

### Configuration
- Main config: `src/main/resources/config.yml`
- Sections: welcome, first-join, motd, permission-groups, gradient-presets
- All messages support placeholders and MiniMessage formatting

### Event Flow
1. Player joins → `PlayerJoinListener.onPlayerJoin()`
2. Check first-join → Load appropriate message set
3. Check permission groups → Apply group-specific messages
4. Apply delay → Schedule message send
5. Format with MiniMessage → Send to player

### Permission System
- Base permission: `kwelcome`
- Admin permission: `kwelcome.admin` (grants all)
- Group permissions: `kwelcome.group.<name>`
- All permissions defined in `plugin.yml`

### Dependencies
- Paper API 1.21.8-R0.1-SNAPSHOT (compile only)
- Adventure API 4.17.0 (included in Paper, added explicitly for IDE support)
- Adventure MiniMessage 4.17.0

## Development Notes

- This is a Paper plugin using the Paper API (not Bukkit/Spigot)
- Plugin loads at STARTUP phase (before worlds)
- Version interpolation in `plugin.yml` handled by Gradle's `processResources` task
- GUI listeners use static registration for proper event handling
- Sound.valueOf() shows deprecation warnings but works correctly in Paper 1.21
