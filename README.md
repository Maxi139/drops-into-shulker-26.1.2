# Drops Into Shulker for Fabric 26.1.2

This repository contains a Fabric `26.1.2` port of **Drops Into Shulker**.

Collected items can be inserted directly into a shulker box in the offhand, with optional local notifications, filtering rules, and Mod Menu configuration.

## Origin

This project is based on the original mod by **1bacon**:

- Original repository: https://github.com/1bacon/drops-into-shulker
- Original idea: collected drops go directly into a shulker box held in the offhand

This repository is an independent port for newer Fabric / Minecraft versions so the mod can still be used on current setups.

## Features

- Picked up items are inserted into a shulker box held in the offhand.
- Stacked shulker boxes in the offhand are rejected to avoid dupe issues.
- Fill-level notifications can be configured with custom thresholds such as `25, 50, 75, 100`.
- `25/50/75` notifications trigger once when reached; `100%` can notify again when a full shulker becomes relevant again.
- Chat, actionbar, and sound feedback can be configured locally.
- Pickup hints can be disabled or shown as summary updates every `16`, `32`, or `64` inserted items.
- A Mod Menu config screen is included for thresholds, notification style, pickup hints, filter rules, and target shulker rules.
- Optional local rules include:
  - whitelist / blacklist filters using item IDs and tags
  - only auto-insert when the normal inventory is full
  - only allow named shulkers
  - only allow selected shulker colors
- A hotkey can temporarily toggle auto-insert for the current session.

## What This Port Changes

- Ported the mod to Fabric `26.1.2`
- Updated the project to current Fabric Loom and Java `25`
- Migrated the codebase from Yarn-based names to Mojang mappings
- Adjusted the shulker inventory logic to current component-based item container APIs
- Added local notifications, Mod Menu integration, and opt-in quality-of-life controls

## Requirements

### Runtime

- Minecraft / Fabric target: `26.1.2`
- Fabric Loader `0.19.2+`
- Fabric API
- Java `25`
- Mod Menu is optional, but recommended if you want the in-game config screen

### Development

- Java `25`
- Gradle wrapper included in this repository

## Configuration

- Main config file: `config/drops-into-shulker.json`
- In-game config screen: available through Mod Menu
- Filter entries accept:
  - item IDs like `minecraft:cobblestone`
  - tag IDs like `#minecraft:logs`
- Allowed shulker colors accept dye names like `red`, `light_blue`, or `uncolored`

## Build Output

The built mod jar is:

- `build/libs/drops-into-shulker-1.5.jar`

## Development

Build command:

```powershell
.\gradlew.bat build
```

## License

The original project is licensed under **GNU GPLv3**. This port is distributed under the same license. See [LICENSE](LICENSE).

## Notes

This is not the original upstream repository. If you want the original source or older supported versions, use the upstream project from `1bacon`.
