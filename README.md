# RockThatDrugs

RockThatDrugs is a lightweight Minecraft 1.21.1 NeoForge mod with vanilla-style crops, simple processing chains, fictional consumables, and gameplay status effects.

## Current status

**Version 1.1.0.** The project builds and packages through GitHub Actions. It includes original 32×32 transparent PNG textures for all six crop families and registered seed, harvest, dried-material, intermediate, and finished-product items. Full in-game client and dedicated-server verification is still pending.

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
- Custom laboratory workbench with its own 3×3 crafting interaction and dedicated menu title.
- LED-spectrum grow-light panel with a custom 3D model, light diffuser, level-15 light emission, and a reduced physical profile.
- Eight fictional consumables with vanilla and eight original signature status effects.
- Laboratory Planter, ventilator with visible airflow, Environmental Controller, water tank, pump, and sprinkler.
- Four-slot Drying Rack with visible hanging items and timed drying.
- Standard NeoForge fluid capabilities so Mekanism Mechanical Pipes can connect without Mekanism being required.
- Client-side visual treatments for custom effects, including emerald tint, deep-violet haze, warm overdrive pulse, and slow prismatic hue drift.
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
