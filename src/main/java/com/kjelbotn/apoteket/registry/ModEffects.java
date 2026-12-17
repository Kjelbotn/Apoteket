package com.kjelbotn.apoteket.registry;

import com.kjelbotn.apoteket.Apoteket;
import com.kjelbotn.apoteket.effect.RockThatDrugsEffect;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Game-focused signature effects for RockThatDrugs consumables. */
public final class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, Apoteket.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> MELLOW_DRIFT = MOB_EFFECTS.register(
            "mellow_drift",
            () -> new RockThatDrugsEffect(MobEffectCategory.NEUTRAL, 0x7EA16D)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("mellow_drift_movement"), -0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_SPEED, id("mellow_drift_attack"), -0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    );

    public static final DeferredHolder<MobEffect, MobEffect> VERDANT_WARD = MOB_EFFECTS.register(
            "verdant_ward",
            () -> new RockThatDrugsEffect(MobEffectCategory.BENEFICIAL, 0x4C9B48)
                    .addAttributeModifier(Attributes.ARMOR, id("verdant_ward_armor"), 4.0, AttributeModifier.Operation.ADD_VALUE)
                    .addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, id("verdant_ward_knockback"), 0.15, AttributeModifier.Operation.ADD_VALUE)
    );

    public static final DeferredHolder<MobEffect, MobEffect> OVERDRIVE = MOB_EFFECTS.register(
            "overdrive",
            () -> new RockThatDrugsEffect(MobEffectCategory.NEUTRAL, 0xE36B37)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("overdrive_movement"), 0.12, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_SPEED, id("overdrive_attack"), 0.18, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    );

    public static final DeferredHolder<MobEffect, MobEffect> DREAMWEIGHT = MOB_EFFECTS.register(
            "dreamweight",
            () -> new RockThatDrugsEffect(MobEffectCategory.HARMFUL, 0x59627F)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("dreamweight_movement"), -0.18, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_SPEED, id("dreamweight_attack"), -0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    );

    public static final DeferredHolder<MobEffect, MobEffect> HEAVY_VEIL = MOB_EFFECTS.register(
            "heavy_veil",
            () -> new RockThatDrugsEffect(MobEffectCategory.HARMFUL, 0x4D475A)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("heavy_veil_movement"), -0.28, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_SPEED, id("heavy_veil_attack"), -0.22, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    );

    public static final DeferredHolder<MobEffect, MobEffect> KHAT_FOCUS = MOB_EFFECTS.register(
            "khat_focus",
            () -> new RockThatDrugsEffect(MobEffectCategory.BENEFICIAL, 0xB4C85A)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("khat_focus_movement"), 0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_SPEED, id("khat_focus_attack"), 0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    );

    public static final DeferredHolder<MobEffect, MobEffect> EUPHORIA = MOB_EFFECTS.register(
            "euphoria",
            () -> new RockThatDrugsEffect(MobEffectCategory.NEUTRAL, 0xDA6C9E)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("euphoria_movement"), 0.08, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_SPEED, id("euphoria_attack"), 0.08, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    );

    public static final DeferredHolder<MobEffect, MobEffect> PRISMATIC_DRIFT = MOB_EFFECTS.register(
            "prismatic_drift",
            () -> new RockThatDrugsEffect(MobEffectCategory.NEUTRAL, 0x9B66C7)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("prismatic_drift_movement"), -0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_SPEED, id("prismatic_drift_attack"), -0.08, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
    );

    private ModEffects() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Apoteket.MOD_ID, path);
    }
}
