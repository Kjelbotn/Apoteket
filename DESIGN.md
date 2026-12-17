# Apoteket – Design and Implementation

## Core direction

Apoteket is a small Minecraft 1.21.1 NeoForge mod. It is intentionally limited to crops, items, recipes, and consumable status effects.

No NPCs, police, gangs, crime systems, economy, quests, or custom farming simulation.

## Farming

All six crops extend Minecraft's vanilla `CropBlock`:
- Cannabis
- Coca
- Opium Poppy
- Khat
- Dreamleaf (fictional)
- Mooncap (fictional)

They use normal farmland placement, vanilla random-tick growth, vanilla light checks, and bonemeal. No irrigation, temperature, humidity, nutrient, or grow-light mechanics are added. Each crop has the normal 0–7 age property and drops its matching seed item when broken; mature crops also drop the harvest item. Each seed type also has a simple shapeless recipe using vanilla items, so Survival players can obtain the first seeds.

## Processing

Each harvested ingredient has a furnace smelting recipe that turns it into a dried ingredient. These are standard `minecraft:smelting` recipes.

- Vanilla Furnace works.
- Mekanism Energized Smelter reads vanilla furnace recipes; Mekanism is not required by Apoteket.
- JEI and EMI can display the standard recipe types without Apoteket linking against their APIs.

Crafting recipes combine dried ingredients with ordinary Minecraft items to create finished products. These are abstract gameplay recipes, not real-world procedures.

## Items and effects

Initial consumable items:
- Marijuana Joint
- Hashish
- Cocaine
- Opium
- Khat Bundle
- Ecstasy
- LSD

They use vanilla food-consumption support and vanilla MobEffects only. The effect combinations and durations are gameplay balancing values, not statements about real pharmacology.

Current effect profile:
- Marijuana Joint: Nausea and Slowness.
- Hashish: Nausea and Resistance.
- Cocaine: Speed II, Hunger, and Weakness.
- Opium: Slowness II and Nausea.
- Khat Bundle: Speed and Hunger.
- Ecstasy: Speed, Jump Boost II, and Nausea.
- LSD: Night Vision, Nausea, and brief Blindness.

Durations can be balanced after in-game testing.

## Visual design

The first visual pass now includes original 16x16 Apoteket pixel-art textures: four crop growth stages for each of the six crops, plus separate icons for seeds, fresh harvests, dried ingredients, and all seven finished products. The art uses distinct silhouettes and palettes and is intentionally vanilla-compatible. Models use Minecraft's cross-crop geometry for the plants. The icons should still be reviewed in-game and refined for readability before a public release.

## Compatibility policy

- No required dependencies beyond NeoForge.
- JEI and EMI are supported through standard Minecraft recipe registration.
- Mekanism is optional. Standard furnace recipes are readable by the Energized Smelter.
- Crusher and Enrichment Chamber recipes are deferred until a dedicated optional integration can be validated against a specific Mekanism build.

## Implemented in 0.1.0

- NeoForge workspace and mod metadata.
- Six crop blocks and six plantable seed items, with six starter-seed crafting recipes.
- Fresh and dried harvest items.
- Six furnace recipes.
- Seven shapeless crafting recipes.
- Seven consumable items with vanilla effect combinations.
- Creative tab and Norwegian / English translations.
- Crop loot tables and age-specific blockstate/model definitions.

## Next milestones

1. Replace temporary vanilla texture references with original Apoteket pixel art.
2. Build on CI and fix any NeoForge / Gradle API mismatches.
3. Test crops, bonemeal, harvesting, item consumption, and recipe loading in client and dedicated server.
4. Check recipes in JEI and EMI and confirm Energized Smelter behavior in Mekanism.
5. Tune durations, icons, and recipe balance from gameplay tests.
