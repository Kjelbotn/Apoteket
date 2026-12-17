# RockThatDrugs

RockThatDrugs is a lightweight Minecraft 1.21.1 NeoForge mod with vanilla-style crops, simple processing chains, fictional consumables, and gameplay status effects.

## Current status

**Version 0.1.0 – early playable build.** The code compiles and packages successfully in GitHub Actions. The visual rework now includes original 32×32 transparent PNG textures for all six crop families and all registered seed, harvest, dried-material, intermediate, and finished-product items. A full in-game client and dedicated-server playtest is still pending.

## Target platform

- Minecraft 1.21.1
- NeoForge 21.1.x (developed against 21.1.235)
- Java 21
- Mod ID: `apoteket` (kept as the internal registry namespace for existing-world compatibility)

## Features

- Six plantable crops with standard Minecraft farmland, light, random-tick, and bonemeal behavior.
- Six seed recipes so Survival players can obtain starter seeds.
- Fresh and dried harvest items.
- Furnace-based drying recipes.
- Seven fictional consumables with vanilla status effects.
- Norwegian and English translations.
- JEI/EMI recipe visibility through standard Minecraft recipe types (no hard dependency).
- Mekanism Energized Smelter compatibility through standard vanilla smelting recipes; Mekanism is optional.

## Visual rework

- 32×32 transparent pixel-art textures, designed to remain crisp at Minecraft scale.
- Four distinct growth-stage textures for each plant.
- Plant silhouettes take cues from real botanical features: cannabis' serrated leaf clusters, coca's smoother oval leaves, poppy flowers and seed capsules, and khat's woody stems and oval foliage.
- Dreamleaf and Mooncap remain fictional species, but share the same grounded botanical art direction.
- Seeds, fresh harvests, dried ingredients, intermediate items, and finished products have individual icons.

All processing recipes are abstract game mechanics, not real-world chemical procedures.

## Build

Use Java 21 and run:

```bash
./gradlew build
```

The built JAR is written to `build/libs/`.
