package com.kjelbotn.apoteket.registry;

import com.kjelbotn.apoteket.Apoteket;
import com.kjelbotn.apoteket.registry.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Apoteket.MOD_ID);

    // Each seed is also the placeable BlockItem for its crop.
    public static final DeferredItem<BlockItem> CANNABIS_SEEDS = ITEMS.registerSimpleBlockItem("cannabis_seeds", ModBlocks.CANNABIS_CROP);
    public static final DeferredItem<BlockItem> COCA_SEEDS = ITEMS.registerSimpleBlockItem("coca_seeds", ModBlocks.COCA_CROP);
    public static final DeferredItem<BlockItem> POPPY_SEEDS = ITEMS.registerSimpleBlockItem("poppy_seeds", ModBlocks.POPPY_CROP);
    public static final DeferredItem<BlockItem> KHAT_SEEDS = ITEMS.registerSimpleBlockItem("khat_seeds", ModBlocks.KHAT_CROP);
    public static final DeferredItem<BlockItem> DREAMLEAF_SEEDS = ITEMS.registerSimpleBlockItem("dreamleaf_seeds", ModBlocks.DREAMLEAF_CROP);
    public static final DeferredItem<BlockItem> MOONCAP_SEEDS = ITEMS.registerSimpleBlockItem("mooncap_seeds", ModBlocks.MOONCAP_CROP);

    public static final DeferredItem<BlockItem> LAB_GROW_LIGHT = ITEMS.registerSimpleBlockItem("lab_grow_light", ModBlocks.LAB_GROW_LIGHT);
    public static final DeferredItem<BlockItem> LAB_BENCH = ITEMS.registerSimpleBlockItem("lab_bench", ModBlocks.LAB_BENCH);
    public static final DeferredItem<BlockItem> LAB_PLANTER = ITEMS.registerSimpleBlockItem("lab_planter", ModBlocks.LAB_PLANTER);
    public static final DeferredItem<BlockItem> VENTILATION_UNIT = ITEMS.registerSimpleBlockItem("ventilation_unit", ModBlocks.VENTILATION_UNIT);
    public static final DeferredItem<BlockItem> ENVIRONMENTAL_CONTROLLER = ITEMS.registerSimpleBlockItem("environmental_controller", ModBlocks.ENVIRONMENTAL_CONTROLLER);
    public static final DeferredItem<BlockItem> WATER_TANK = ITEMS.registerSimpleBlockItem("water_tank", ModBlocks.WATER_TANK);
    public static final DeferredItem<BlockItem> WATER_PUMP = ITEMS.registerSimpleBlockItem("water_pump", ModBlocks.WATER_PUMP);
    public static final DeferredItem<BlockItem> SPRINKLER = ITEMS.registerSimpleBlockItem("sprinkler", ModBlocks.SPRINKLER);
    public static final DeferredItem<BlockItem> DRYING_RACK = ITEMS.registerSimpleBlockItem("drying_rack", ModBlocks.DRYING_RACK);

    // Renderer-only 3D model used for the sprinkler's independently animated rotor.
    // Intentionally omitted from the creative tab: it is a visual component, not a craftable item.
    public static final DeferredItem<Item> SPRINKLER_ROTOR = simple("sprinkler_rotor");
    // Renderer-only fan hub and blades; intentionally hidden from the creative tab.
    public static final DeferredItem<Item> VENTILATION_ROTOR = simple("ventilation_rotor");

    public static final DeferredItem<Item> FRESH_CANNABIS_BUDS = simple("fresh_cannabis_buds");
    public static final DeferredItem<Item> COCA_LEAVES = simple("coca_leaves");
    public static final DeferredItem<Item> POPPY_PODS = simple("poppy_pods");
    public static final DeferredItem<Item> KHAT_LEAVES = simple("khat_leaves");
    public static final DeferredItem<Item> DREAMLEAF = simple("dreamleaf");
    public static final DeferredItem<Item> MOONCAP = simple("mooncap");

    public static final DeferredItem<Item> DRIED_CANNABIS = simple("dried_cannabis");
    public static final DeferredItem<Item> DRIED_COCA = simple("dried_coca");
    public static final DeferredItem<Item> DRIED_POPPY = simple("dried_poppy");
    public static final DeferredItem<Item> DRIED_KHAT = simple("dried_khat");
    public static final DeferredItem<Item> DRIED_DREAMLEAF = simple("dried_dreamleaf");
    public static final DeferredItem<Item> DRIED_MOONCAP = simple("dried_mooncap");

    // Intermediate game item: it must be dried in a furnace before it becomes hashish.
    public static final DeferredItem<Item> HASHISH_MIX = simple("hashish_mix");

    public static final DeferredItem<Item> MARIJUANA_JOINT = ITEMS.registerItem(
            "marijuana_joint", Item::new,
            new Item.Properties().stacksTo(16).food(food(
                    () -> new MobEffectInstance(ModEffects.MELLOW_DRIFT, 20 * 35, 0),
                    () -> new MobEffectInstance(MobEffects.CONFUSION, 20 * 10, 0),
                    () -> new MobEffectInstance(MobEffects.HUNGER, 20 * 30, 0)
            ))
    );

    public static final DeferredItem<Item> HASHISH = ITEMS.registerItem(
            "hashish", Item::new,
            new Item.Properties().stacksTo(16).food(food(
                    () -> new MobEffectInstance(ModEffects.VERDANT_WARD, 20 * 45, 0),
                    () -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20 * 12, 0)
            ))
    );

    public static final DeferredItem<Item> COCAINE = ITEMS.registerItem(
            "cocaine", Item::new,
            new Item.Properties().stacksTo(16).food(food(
                    () -> new MobEffectInstance(ModEffects.OVERDRIVE, 20 * 25, 0),
                    () -> new MobEffectInstance(MobEffects.CONFUSION, 20 * 6, 0),
                    () -> new MobEffectInstance(MobEffects.WEAKNESS, 20 * 8, 0)
            ))
    );

    public static final DeferredItem<Item> OPIUM = ITEMS.registerItem(
            "opium", Item::new,
            new Item.Properties().stacksTo(16).food(food(
                    () -> new MobEffectInstance(ModEffects.DREAMWEIGHT, 20 * 40, 0),
                    () -> new MobEffectInstance(MobEffects.CONFUSION, 20 * 8, 0)
            ))
    );

    // Heroin is represented as a strongly sedating fictional gameplay item.
    // Vanilla effects cannot directly model respiratory depression or overdose.
    public static final DeferredItem<Item> HEROIN = ITEMS.registerItem(
            "heroin", Item::new,
            new Item.Properties().stacksTo(16).food(food(
                    () -> new MobEffectInstance(ModEffects.HEAVY_VEIL, 20 * 50, 0),
                    () -> new MobEffectInstance(MobEffects.WEAKNESS, 20 * 30, 1),
                    () -> new MobEffectInstance(MobEffects.DARKNESS, 20 * 8, 0)
            ))
    );

    public static final DeferredItem<Item> KHAT_BUNDLE = ITEMS.registerItem(
            "khat_bundle", Item::new,
            new Item.Properties().stacksTo(16).food(food(
                    () -> new MobEffectInstance(ModEffects.KHAT_FOCUS, 20 * 30, 0),
                    () -> new MobEffectInstance(MobEffects.DIG_SPEED, 20 * 25, 0),
                    () -> new MobEffectInstance(MobEffects.HUNGER, 20 * 15, 0)
            ))
    );

    public static final DeferredItem<Item> ECSTASY = ITEMS.registerItem(
            "ecstasy", Item::new,
            new Item.Properties().stacksTo(16).food(food(
                    () -> new MobEffectInstance(ModEffects.EUPHORIA, 20 * 35, 0),
                    () -> new MobEffectInstance(MobEffects.JUMP, 20 * 20, 0),
                    () -> new MobEffectInstance(MobEffects.CONFUSION, 20 * 15, 0)
            ))
    );

    public static final DeferredItem<Item> LSD = ITEMS.registerItem(
            "lsd", Item::new,
            new Item.Properties().stacksTo(16).food(food(
                    () -> new MobEffectInstance(ModEffects.PRISMATIC_DRIFT, 20 * 40, 0),
                    () -> new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 35, 0),
                    () -> new MobEffectInstance(MobEffects.CONFUSION, 20 * 18, 0),
                    () -> new MobEffectInstance(MobEffects.BLINDNESS, 20 * 3, 0)
            ))
    );

    private ModItems() {
    }

    private static DeferredItem<Item> simple(String name) {
        return ITEMS.registerSimpleItem(name);
    }

    @SafeVarargs
    private static FoodProperties food(Supplier<MobEffectInstance>... effects) {
        FoodProperties.Builder builder = new FoodProperties.Builder()
                .nutrition(0)
                .saturationModifier(0.0F)
                .alwaysEdible();
        for (Supplier<MobEffectInstance> effect : effects) {
            builder.effect(effect, 1.0F);
        }
        return builder.build();
    }
}
