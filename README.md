# Apoteket

A lightweight Minecraft 1.21.1 NeoForge mod with vanilla-style crops, simple processing chains, fictional consumables, and gameplay status effects.

## Current status

**Version 0.1.0 – early playable build.** The code compiles and packages successfully in GitHub Actions. Resource JSON and 16×16 PNG assets have been checked. A full in-game client and dedicated-server playtest is still pending.

## Target platform

- Minecraft 1.21.1
- NeoForge 21.1.x (developed against 21.1.235)
- Java 21
- Mod ID: `apoteket`

## Features

- Six plantable crops with standard Minecraft farmland, light, random-tick, and bonemeal behavior.
- Six seed recipes so Survival players can obtain starter seeds.
- Fresh and dried harvest items.
- Furnace-based drying recipes.
- Seven fictional consumables with vanilla status effects.
- Norwegian and English translations.
- JEI/EMI recipe visibility through standard Minecraft recipe types (no hard dependency).
- Mekanism Energized Smelter compatibility through standard vanilla smelting recipes; Mekanism is optional.

All processing recipes are abstract game mechanics, not real-world chemical procedures.

## Build

Use Java 21 and run:

```bash
./gradlew build
```

The built JAR is written to `build/libs/`.
