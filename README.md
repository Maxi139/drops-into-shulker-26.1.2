# Drops Into Shulker for Fabric 26.1.2

This repository contains a Fabric `26.1.2` port of **Drops Into Shulker**.

## Origin

This project is based on the original mod by **1bacon**:

- Original repository: https://github.com/1bacon/drops-into-shulker
- Original idea: collected drops go directly into a shulker box held in the offhand

This repository is an independent port for newer Fabric / Minecraft versions so the mod can still be used on current setups.

## What This Port Changes

- Ported the mod to Fabric `26.1.2`
- Updated the project to current Fabric Loom and Java `25`
- Migrated the codebase from Yarn-based names to Mojang mappings
- Adjusted the shulker inventory logic to current component-based item container APIs

The gameplay goal stays the same:

- if the player holds a shulker box in the offhand, picked up items are inserted into that shulker
- stacked shulker boxes in the offhand are rejected to avoid dupe issues

## Build Output

The built mod jar is:

- `build/libs/drops-into-shulker-1.5.jar`

## Development

Requirements:

- Java `25`
- Gradle wrapper included in this repository

Build command:

```powershell
.\gradlew.bat build
```

## License

The original project is licensed under **GNU GPLv3**. This port is distributed under the same license. See [LICENSE](LICENSE).

## Notes

This is not the original upstream repository. If you want the original source or older supported versions, use the upstream project from `1bacon`.
