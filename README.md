# RockThatDrugs

RockThatDrugs is a Minecraft 1.21.1 NeoForge mod with botanical crops, a modular indoor laboratory, abstract processing chains, fictional consumables, and custom gameplay status effects.

## Current status

**Version 1.1.2.** The project builds and packages through GitHub Actions. Full playtesting in a Minecraft client and dedicated server remains a separate verification step.

## Target platform

- Minecraft 1.21.1
- NeoForge 21.1.x (developed against 21.1.235)
- Java 21
- Mod ID: `apoteket` (kept as the internal registry namespace for existing-world compatibility)

## Features

- Six plantable crops with vanilla farmland support.
- Six starter-seed recipes, harvest items, and dried ingredients.
- Full-height Laboratory Planter trays with metal rim, visible soil bed, and dry/wet states; crops sit at the same surface height as vanilla farmland. Water them with a water bucket or automatic sprinkler; crops on a fully dry tray pause growth until watered.
- Laboratory Grow Light and a separate Laboratory Bench with its own 3×3 crafting interaction.
- Ventilation Unit with toggleable fan and visible airflow particles.
- Environmental Controller that scans and reports nearby laboratory equipment and block light.
- Water Tanks, directional Water Pumps, and Sprinklers using standard NeoForge fluid capabilities; all block-entity blocks explicitly render their block models.
- Mekanism Mechanical Pipes can connect to the fluid handlers; Mekanism is optional and is not a required dependency.
- Four-slot Drying Rack with visible hanging items and timed drying. Furnace recipes remain available as an alternative.
- Eight fictional consumables with vanilla and eight original signature status effects.
- Client-side visual treatments for signature effects, including emerald tint, deep-violet haze, warm overdrive pulse, and slow prismatic hue drift.
- Norwegian and English translations.
- JEI/EMI recipe visibility through standard Minecraft recipe types (no hard dependency).
- Mekanism Energized Smelter compatibility through standard vanilla smelting recipes; Mekanism is optional.

## Visual direction

- 32×32 transparent pixel-art textures designed for Minecraft scale.
- Four growth-stage textures for each plant.
- Botanical silhouettes distinguish cannabis, coca, poppy, and khat; Dreamleaf and Mooncap are fictional plants with the same grounded art direction.
- Individual item icons for seeds, raw harvests, dried ingredients, intermediate products, finished products, and laboratory equipment.

All processing recipes are abstract game mechanics, not real-world chemical procedures.

## Build

Use Java 21 and run:

```bash
./gradlew build
```

The built JAR is written to `build/libs/`.
