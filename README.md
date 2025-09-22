# ResourcePackDirectory

A multi-platform mod that allows you to customize the location of your Minecraft resource pack directory.

## 🎯 Features

- **Custom Resource Pack Directory**: Place your resource packs anywhere you want
- **Cross-Platform Support**: Compatible with Fabric, NeoForge, and Forge
- **Easy Configuration**: Simple in-game settings interface for directory management
- **Real-time Application**: Change directory location without restarting the game

## 📋 Requirements

- **Minecraft Version**: 1.21
- **Java Version**: 21 or higher
- **Supported Mod Loaders**:
  - Fabric
  - NeoForge
  - Forge

## 🚀 Installation

1. Ensure you have installed a supported mod loader (Fabric/NeoForge/Forge)
2. Download the mod version corresponding to your mod loader
3. Place the mod file in your `mods` folder
4. Launch the game

## ⚙️ Usage

### Through In-Game Settings

1. Install [Mod Menu](https://modrinth.com/mod/modmenu)  (Fabric only)
2. Click "Mods" in the main menu
3. Find "ResourcePackDirectory" and click the settings button
4. Use the following options:
   - **Path Input Field**: Directly enter the new resource pack directory path
   - **Browse Button**: Open file browser to select directory
   - **Reset Button**: Restore to default directory (`./resourcepacks/`)
   - **Confirm**: Apply changes
   - **Cancel**: Discard changes

### Through Configuration File

Configuration file location: `config/resourcepackdirectory.json`

```json
{
  "resourcepackdirectory": "./resourcepacks/"
}
```

## 📄 License

This project is licensed under All Rights Reserved.

## 👤 Author

**Gahaha**


---

*Make your resource pack management more flexible!*
