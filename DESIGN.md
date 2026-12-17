# RockThatDrugs – Design and Implementation

## Core direction

RockThatDrugs is a small Minecraft 1.21.1 NeoForge mod. It is intentionally limited to crops, items, recipes, and consumable status effects.

No NPCs, police, gangs, crime systems, economy, quests, or custom farming simulation.

## Farming

All six crops extend Minecraft's vanilla `CropBlock`:
- Cannabis
- Coca
- Opium Poppy
- Khat
- Dreamleaf (fictional)
- Mooncap (fictional)

They use normal farmland placement, vanilla random-tick growth, vanilla light checks, and bonemeal. The laboratory grow light supplies block light indoors; growth still follows vanilla crop rules. Custom humidity, temperature, nutrient, and accelerated-growth systems are not implemented yet. Each crop has the normal 0–7 age property and drops its matching seed item when broken; mature crops also drop the harvest item. Each seed type has a simple shapeless recipe using vanilla items, so Survival players can obtain the first seeds. Crops can also be planted directly on Laboratory Planter trays. Tray moisture slowly drains; crops on a fully dry tray pause growth until water is restored with a water bucket or sprinkler.

## Laboratory equipment

- Laboratory Grow Light: a custom low-profile LED panel with a bright diffuser, metal heat-sink housing, red/blue spectrum details, level-15 light emission, and a reduced collision shape. It supplies the light required by standard crops in indoor rooms; it does not accelerate growth beyond vanilla rules.
- Laboratory Bench: a custom multi-part workbench model with metal legs, drawers, a stainless work surface, and an integrated status display. It opens the standard 3×3 crafting menu through an explicit server-side interaction and uses a dedicated menu title. Its collision shape follows the visible table rather than occupying the full block.
- Both blocks retain their existing registry IDs, can be crafted in Survival, drop themselves when broken, and are available in the RockThatDrugs creative tab.

Laboratory systems:
- Laboratory Planter: a farmland-height metal grow tray with a framed soil bed, a 0–7 moisture reserve, and distinct dry/wet soil textures. Its top collision surface is 15/16 of a block high, matching vanilla farmland so crops do not float. RockThatDrugs crops can be planted directly on it; moisture slowly drains, and crops pause when a tray reaches zero. A water bucket or sprinkler spray restores moisture.
- Ventilation Unit: toggleable fan that emits visible cloud and smoke airflow particles in its facing direction.
- Environmental Controller: scans a 9×5×9 room envelope and reports local block light, grow lights, ventilation units, sprinklers, water tanks, and planters.
- Water Tank: 16,000 mB water storage exposed through NeoForge's standard block fluid capability. Its standard baked model is explicitly rendered.
- Water Pump: 4,000 mB buffer, pulls from the block behind it and pushes toward the block in front. It also exposes a standard fluid handler and explicitly renders its directional block model.
- Sprinkler: 2,000 mB water buffer; every four seconds it consumes 50 mB, emits visible splash particles, and restores nearby planter moisture. Its stand and radial sprinkler head render through the block model.
- Drying Rack: four hanging slots for fresh harvest items. Items dry over 1,200 ticks (60 seconds) and can be collected as the matching dried ingredient. The Furnace recipes remain available as a faster alternative.

Water tanks, pumps, and sprinklers expose NeoForge `Capabilities.FluidHandler.BLOCK`. Mekanism Mechanical Pipes can connect to these standard handlers; Mekanism remains optional. No Mekanism API or dependency is bundled.

## Visual system

The first art pass has been replaced with a more botanically grounded 32×32 pixel-art direction.

- Cannabis: hand-shaped, serrated leaf clusters and denser mature foliage.
- Coca: smoother, broader oval leaves on a branching shrub silhouette.
- Opium poppy: lobed foliage, pink flower stage, and a distinctive mature seed capsule.
- Khat: a woody branching silhouette with narrower oval leaves and reddish stems.
- Dreamleaf: a fictional flowering herb with muted blue-violet foliage.
- Mooncap: a small mushroom crop with separate cap and stem silhouettes.

All plants use four 32×32 transparent sprite textures mapped across the vanilla CropBlock age states. The item art is also 32×32, with separate icons for seeds, raw harvests, dried materials, intermediate mixture, and finished products. The palette is restrained and shaded to look natural while staying compatible with Minecraft's pixel-art style.

Plant models continue to use Minecraft cross-crop geometry. Vanilla farmland retains normal growth behavior; crops on a Lab Planter additionally require a non-zero moisture reserve.

## Processing

Each fresh harvest has a standard `minecraft:smelting` recipe that turns it into a dried ingredient.

The cannabis-to-hashish game chain has an additional furnace step:
1. Fresh cannabis buds are dried into dried cannabis.
2. Dried cannabis plus a vanilla ingredient makes a Hashish Mixture item (an abstract game recipe).
3. Hashish Mixture is dried in a Furnace to create the final Hashish consumable.

These are ordinary Minecraft smelting recipes. Vanilla Furnace works, and Mekanism Energized Smelter can use the same furnace recipes. Mekanism is not a required dependency. JEI and EMI can display these standard recipe types without RockThatDrugs linking against their APIs.

Other crafting recipes create the remaining finished products using abstract game ingredients. They are fictional gameplay recipes, not real-world procedures.

## Items and effects

Initial consumable items:
- Marijuana Joint
- Hashish
- Cocaine
- Opium
- Heroin
- Khat Bundle
- Ecstasy
- LSD

They use vanilla food-consumption support, vanilla MobEffects, and eight custom signature effects. All custom effects are game abstractions using temporary attribute modifiers; they are not simulations of real pharmacology.

Signature effect profiles (simplified gameplay analogies):
- Marijuana Joint: Mellow Drift reduces movement and attack speed; brief Nausea and Hunger are secondary effects.
- Hashish: Verdant Ward grants +4 armor and +0.15 knockback resistance; brief Slowness balances the defensive effect.
- Cocaine: Overdrive increases movement speed by 12% and attack speed by 18%, with brief Nausea and Weakness as drawbacks.
- Opium: Dreamweight reduces movement speed by 18% and attack speed by 15%, with brief Nausea.
- Heroin: Heavy Veil reduces movement speed by 28% and attack speed by 22%; Weakness II and brief Darkness are additional debuffs. This does not model respiratory depression or overdose.
- Khat Bundle: Khat Focus increases movement speed by 5% and attack speed by 10%; Haste and Hunger are secondary effects.
- Ecstasy: Euphoria increases movement and attack speed by 8%; Jump Boost and Nausea add a short-lived secondary profile.
- LSD: Prismatic Drift slightly reduces movement and attack speed; Night Vision, Nausea, and brief Blindness provide the visual/sensory gameplay theme.

These are broad game abstractions. Effects, amplifiers, and durations are balance values and not claims about pharmacology.

Durations can be balanced after in-game testing.

## Compatibility policy

- No required dependencies beyond NeoForge.
- JEI and EMI are supported through standard Minecraft recipe registration.
- Mekanism is optional. Standard furnace recipes are usable by the Energized Smelter.
- Crusher and Enrichment Chamber recipes are deferred until a dedicated optional integration can be validated against a specific Mekanism build.

## Implemented in 1.1.2

- NeoForge workspace and mod metadata.
- Six crop blocks and six plantable seed items with six starter-seed crafting recipes.
- Fresh and dried harvest items.
- Seven furnace recipes, including the final hashish drying step.
- Fourteen shapeless crafting recipes: six starter-seed recipes and eight product recipes.
- Eight consumable items with individual mixes of vanilla effects and original named status effects.
- Eight custom MobEffects registered through NeoForge, each with an individual icon, localized name/description, and attribute modifiers.
- Client-side effect visuals: green Verdant Ward tint, violet Dreamweight/Heavy Veil haze, warm Overdrive pulse, amber Khat Focus, pink Euphoria, muted Mellow Drift, and slow non-strobing Prismatic Drift.
- Creative tab and Norwegian / English translations.
- Custom laboratory block geometry, dedicated 32×32 pixel textures, block/item models, and Survival recipes.
- Moisture-aware Laboratory Planter support for all six crops.
- Ventilation Unit with active/inactive control and visible airflow particles.
- Environmental Controller room status readout.
- Water Tank, directional Water Pump, and Sprinkler using standard NeoForge fluid capabilities.
- Four-slot Drying Rack with block-entity item rendering, an explicitly rendered rack model, and timed fresh-to-dried item conversion.
- Explicit `RenderShape.MODEL` on every model-based `BaseEntityBlock` used by the laboratory, preventing the base entity block's invisible default from hiding equipment.
- Explicit Laboratory Bench menu interaction and dedicated menu title.
- Crop loot tables, age-specific blockstate/model definitions, and original 32×32 PNG textures.

## Remaining checks

1. Launch the mod in a clean 1.21.1 NeoForge client and dedicated server.
2. Test planting, bonemeal, growth, maturity drops, and item consumption.
3. Confirm recipes in JEI and EMI.
4. Confirm Energized Smelter behavior in Mekanism.
5. Review texture readability in-game and tune the sprites where needed.
