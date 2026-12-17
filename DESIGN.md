# Apoteket – Design Specification

## Project goals

- Minecraft 1.21.1, NeoForge, Java 21.
- Keep crop growing vanilla-like: farmland, light, random ticks, bonemeal, ordinary harvesting.
- Give each crop its own seeds, block states/models, growth stages, drops, and loot behavior.
- Make processing recipes discoverable through JEI and EMI when installed.
- Support vanilla furnace-family processing where appropriate.
- Keep Mekanism optional through a compatibility layer; never require it to load the base mod.
- Keep the mod lightweight, data-driven, configurable, and multiplayer-safe.
- Use original 16x16 pixel-art textures consistent with Minecraft.

## Scope

The mod uses fictional game mechanics. It does not reproduce real-world drug extraction or synthesis procedures. Production chains use abstract ingredients and game recipes.

Out of scope: NPCs, police, gangs, crime systems, economies, quests, structures, and custom irrigation, temperature, humidity, grow-light, or nutrient simulation.

## Initial crop concepts

- Cannabis crop: harvest material used by fictional game recipes.
- Coca-like crop: fictional botanical crop with a unique harvest item.
- Poppy crop: seed-pod harvest.
- Khat-like crop: leaf harvest.
- Mycology crop: fictional cultivated fungus, only if it fits vanilla crop rules.
- Alchemical herb: fictional ingredient for abstract synthetic-style products.

Each crop should:
- Be planted on farmland using vanilla-like placement rules.
- Use the normal crop age property and random-tick growth.
- Be bonemealable using vanilla crop behavior.
- Have a clear visual progression, targeting 5–7 ages (age 0–7 preferred for consistency).
- Drop harvest items and seeds at balanced chances when mature.
- Use loot tables and tags where practical.
- Avoid custom ticking logic unless vanilla crop mechanics cannot satisfy a documented requirement.

## Items and processing

Separate item groups:
- Seeds.
- Fresh plant harvests.
- Dried/prepared botanical ingredients.
- Fictional finished products.
- Packaging and utility items.

Each finished product should have:
- A registered item and translation.
- A consistent inventory icon and model.
- A balanced recipe and output count.
- Consumable behavior only where intended.
- An effect profile with duration, amplifier, and side effects documented.

Processing is abstract and game-oriented. No real-world chemistry instructions.

## Machines and compatibility

Base mod:
- Vanilla crafting recipes.
- Furnace recipes when a simple cooking/drying step makes sense.
- Smoker/blast-furnace recipes only when semantically appropriate; do not register every recipe in every machine.

Optional integrations:
- JEI: display items and recipes when installed.
- EMI: display items and recipes when installed.
- Mekanism: optional compatibility for supported recipe types such as crushing, enriching, and smelting. No hard dependency.
- Avoid duplicate recipe paths that bypass intended progression. Keep outputs consistent across equivalent machines.

## Effects design principles

Effects are fictional gameplay effects, not real pharmacology:
- Distinct positive and negative effects per consumable.
- No permanent player changes.
- Prevent stacking exploits; define whether repeat use refreshes, extends, or replaces duration.
- Apply effects server-side and synchronize correctly.
- Provide tooltips describing gameplay effects.
- Prefer vanilla effects; add custom effects only when they add real value.

Candidate effect vocabulary:
- Speed, Slowness, Nausea, Blindness, Night Vision, Jump Boost, Hunger, and brief visual disorientation.
- Avoid making the first release depend on complicated shaders or client-only visuals.

## Visual direction

- Minecraft Vanilla style, 16x16 item and block textures.
- Readable silhouettes and distinct palettes.
- Plants should be botanically recognizable but stylized and blocky.
- Each crop age should have a deliberate model/texture progression; avoid a recolored wheat clone.
- Modest machine blocks consistent with vanilla workstations.
- Use original or properly licensed assets.

## Technical baseline

- Minecraft: 1.21.1
- Mod loader: NeoForge
- Java: version required by the selected NeoForge 1.21.1 MDK (Java 21).
- Mod ID: apoteket
- Display name: Apoteket
- Centralized, deterministic registries.
- Prefer data-driven recipes, loot tables, tags, models, blockstates, and language files.
- Add dedicated-server smoke tests and a repeatable Gradle build.
- Pin dependency versions and document optional integrations.

## Suggested package layout

src/main/java/<package>/apoteket/
- Apoteket.java
- registry/ModBlocks.java, ModItems.java, ModEffects.java, ModCreativeTabs.java
- block/crop/
- item/
- effect/
- recipe/
- compat/jei/
- compat/emi/
- compat/mekanism/
- config/

src/main/resources/
- META-INF/neoforge.mods.toml
- assets/apoteket/blockstates/
- assets/apoteket/models/block/
- assets/apoteket/models/item/
- assets/apoteket/textures/block/
- assets/apoteket/textures/item/
- assets/apoteket/lang/en_us.json
- assets/apoteket/lang/nb_no.json
- data/apoteket/loot_table/
- data/apoteket/recipe/
- data/apoteket/tags/

## Milestones

1. Foundation — Gradle/NeoForge project, metadata, registries, creative tab, language files, CI build.
2. Crops — seed items, farmland crops, age models, bonemeal behavior, loot tables.
3. Items and recipes — harvested ingredients, abstract processing chains, vanilla furnace recipes, balance.
4. Consumables and effects — server-authoritative consumption, effect profiles, tooltips, multiplayer validation.
5. JEI/EMI — optional integration and recipe visibility.
6. Mekanism compatibility — separate optional integration with recipe type validation and balanced outputs.
7. Polish — original pixel art, localization, config, dedicated-server test, release build, installation guide.

## Definition of done for first playable build

- Client and dedicated server start without errors.
- All crops plant on farmland, grow through vanilla random ticks, respond to bonemeal, and drop expected loot.
- Every registered item has a model and translation.
- Recipes appear in supported recipe viewers when installed.
- Optional integrations do not crash when their target mod is absent.
- Consumables apply effects on the server and synchronize correctly.
- Machine compatibility introduces no duplicate or overpowered recipe path.
- Gradle build succeeds and the JAR is tested in a clean 1.21.1 NeoForge instance.
