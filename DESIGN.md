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

They use normal farmland placement, vanilla random-tick growth, vanilla light checks, and bonemeal. No irrigation, temperature, humidity, nutrient, or grow-light mechanics are added. Each crop has the normal 0–7 age property and drops its matching seed item when broken; mature crops also drop the harvest item. Each seed type has a simple shapeless recipe using vanilla items, so Survival players can obtain the first seeds.

## Processing

Each fresh harvest has a standard `minecraft:smelting` recipe that turns it into a dried ingredient.

The cannabis-to-hashish game chain has an additional furnace step:
1. Fresh cannabis buds are dried into dried cannabis.
2. Dried cannabis plus a vanilla ingredient makes a Hashish Mixture item (an abstract game recipe).
3. Hashish Mixture is dried in a Furnace to create the final Hashish consumable.

These are ordinary Minecraft smelting recipes. Vanilla Furnace works, and Mekanism Energized Smelter can use the same furnace recipes. Mekanism is not a required dependency. JEI and EMI can display these standard recipe types without Apoteket linking against their APIs.

Other crafting recipes create the remaining finished products using abstract game ingredients. They are fictional gameplay recipes, not real-world procedures.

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

The first visual pass includes original 16×16 Apoteket pixel-art textures: four crop growth stages for each of the six crops, plus separate icons for seeds, fresh harvests, dried ingredients, intermediate hashish mixture, and all seven finished products. The art uses distinct silhouettes and palettes and is intentionally vanilla-compatible. Plant models use Minecraft's cross-crop geometry. Icons should still be reviewed in-game and refined for readability before public release.

## Compatibility policy

- No required dependencies beyond NeoForge.
- JEI and EMI are supported through standard Minecraft recipe registration.
- Mekanism is optional. Standard furnace recipes are usable by the Energized Smelter.
- Crusher and Enrichment Chamber recipes are deferred until a dedicated optional integration can be validated against a specific Mekanism build.

## Implemented in 0.1.0

- NeoForge workspace and mod metadata.
- Six crop blocks and six plantable seed items with six starter-seed crafting recipes.
- Fresh and dried harvest items.
- Seven furnace recipes, including the final hashish drying step.
- Thirteen shapeless crafting recipes: six starter-seed recipes and seven processing recipes.
- Seven consumable items with vanilla effect combinations.
- Creative tab and Norwegian / English translations.
- Crop loot tables, age-specific blockstate/model definitions, and original 16×16 PNG textures.

## Remaining checks

1. Launch the mod in a clean 1.21.1 NeoForge client and dedicated server.
2. Test planting, bonemeal, growth, maturity drops, and item consumption.
3. Confirm recipes in JEI and EMI.
4. Confirm Energized Smelter behavior in Mekanism.
5. Tune durations, icons, and recipe balance from gameplay tests.
