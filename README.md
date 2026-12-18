# RockThatDrugs

RockThatDrugs is a Minecraft 1.21.1 NeoForge mod with botanical crops, a modular indoor laboratory, abstract processing chains, fictional consumables, and custom gameplay status effects.

## Current status

**Version 1.2.5.** CI runs the Gradle build, automated unit tests, resource JSON validation and machine loot-table checks. Full in-game testing remains a separate step.

## Target platform

- Minecraft 1.21.1
- NeoForge 21.1.x (developed against 21.1.235)
- Java 21
- Mod ID: `apoteket` (retained for existing-world compatibility)

## Farming and laboratory systems

- Six plantable crops with vanilla farmland support and moisture-aware Laboratory Planters.
- Laboratory Planters use an open-top, reinforced 3D trough with a recessed soil bed, drain fittings and corner brackets; they show dry/wet states, match farmland crop height, accept water buckets, and receive gradual irrigation pulses from sprinklers.
- Laboratory Grow Light with a framed, multi-strip 3D diffuser, side cooling fins and mounting hardware; a separate Laboratory Bench has a dedicated 3×3 crafting interaction and modeled drawers, handles, feet and lower shelf.
- Ventilation Unit with visible directional airflow. Drying Rack receives its speed bonus only when it is inside the active fan's forward airflow corridor.
- Environmental Controller has a raised physical display bezel, tactile controls, status lamps, side cooling louvers, a rotary selector and rear cable gland. It reports nearby equipment, wet and dry planters, vanilla farmland moisture, enabled pumps, pressurised sprinklers, and stored water against total installed capacity.
- Water Tank stores exactly 16,000 mB (16 standard buckets). Its eight visual bands advance only after each complete 2,000 mB segment; right-click reports exact mB and percentage. Breaking the tank preserves its fluid contents in the dropped block item.
- Water Pump has a 4,000 mB buffer and transfers 250 mB every 10 ticks. Its rear-facing port accepts water from FluidHandlers, or consumes a full 1,000 mB vanilla water source every 40 ticks when no handler is connected. Its front-facing port only allows water extraction; the other sides are closed. The buffer is preserved when picked up.
- Sprinkler has a modeled pressure gauge, metal fasteners and rear water inlet; it stores 2,000 mB, consumes up to 50 mB every 80 ticks, rotates its two-nozzle head smoothly at 270 RPM while water remains, and waters vanilla farmland or Laboratory Planters in a four-block circular radius. Both the horizontal spray and falling water path must be unobstructed. Its stored water is preserved when picked up.
- Four-slot Drying Rack visibly transitions harvested items from wet to dry, suspends them from four metal hanging cords, and smoothly scales them down as they dry. Its frame includes levelling feet, reinforced collars, stabilizer rails and a detailed hanger bar. Base drying time is 2,400 ticks (2 minutes); an active, correctly directed nearby Ventilation Unit halves it to 1,200 ticks (1 minute).
- Furnace drying recipes remain available as an alternative.

## Compatibility

- Water tanks, pumps, and sprinklers expose NeoForge `Capabilities.FluidHandler.BLOCK`.
- Mekanism Mechanical Pipes can connect to these standard handlers; Mekanism is optional and is not a required dependency.
- Mekanism Energized Smelter can use standard vanilla smelting recipes.
- JEI and EMI can read the standard Minecraft recipe types; neither is a hard dependency.

## Items and effects

- Eight fictional consumables with vanilla and custom signature status effects.
- Eight custom status effects with localized names/descriptions, individual icons, attribute modifiers, and client-side screen treatments.
- Norwegian and English translations.

All processing recipes and drug effects are game abstractions, not real-world production instructions or medical simulations.

## Visual direction

- 32×32 transparent pixel-art textures for crops, item icons, and lab machinery.
- Four growth-stage textures for each plant.
- Machinery uses industrial metal, glass, water windows, status LEDs, vents, and mechanical fittings in a restrained Minecraft palette.

## Verification

Run Java 21 and:

```bash
./gradlew test
./gradlew build
```

The build task includes the automated unit tests. The built JAR is written to `build/libs/`.
