# RockThatDrugs

RockThatDrugs is a Minecraft 1.21.1 NeoForge mod with botanical crops, a modular indoor laboratory, abstract processing chains, fictional consumables, and custom gameplay status effects.

## Current status

**Version 1.2.1.** CI build and resource validation are required before release. Full in-game testing remains a separate step.

## Target platform

- Minecraft 1.21.1
- NeoForge 21.1.x (developed against 21.1.235)
- Java 21
- Mod ID: `apoteket` (retained for existing-world compatibility)

## Farming and laboratory systems

- Six plantable crops with vanilla farmland support and moisture-aware Laboratory Planters.
- Laboratory Planters show dry/wet states, match farmland crop height, accept water buckets, and receive gradual irrigation pulses from sprinklers.
- Laboratory Grow Light and a separate Laboratory Bench with a dedicated 3×3 crafting interaction.
- Ventilation Unit with visible directional airflow. Active ventilation doubles Drying Rack drying speed within its local service radius.
- Environmental Controller reports local light, grow lights, active fans, planters/moisture, sprinklers, tanks, stored mB, and drying racks.
- Water Tank stores exactly 16,000 mB (16 standard buckets) and shows eight visual fill bands (2,000 mB per band); right-click reports exact mB and percentage.
- Water Pump has a 4,000 mB buffer, pumps 250 mB every 10 ticks from its intake side toward its discharge side, and exposes a normal NeoForge fluid handler.
- Sprinkler stores 2,000 mB, consumes 50 mB every 80 ticks, rotates its twin-nozzle head, sends directional water droplets, and gradually increases moisture in nearby planters.
- Four-slot Drying Rack visibly transitions harvested items from wet to dry. Base drying time is 2,400 ticks (2 minutes); an active nearby Ventilation Unit halves it to 1,200 ticks (1 minute).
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

## Build

Use Java 21 and run:

```bash
./gradlew build
```

The built JAR is written to `build/libs/`.
