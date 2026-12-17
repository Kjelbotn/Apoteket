package com.kjelbotn.apoteket.registry;

import com.kjelbotn.apoteket.Apoteket;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Apoteket.MOD_ID);

    public static final Supplier<CreativeModeTab> MAIN = CREATIVE_TABS.register(
            "main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.apoteket"))
                    .icon(() -> new ItemStack(ModItems.CANNABIS_SEEDS.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.CANNABIS_SEEDS.get());
                        output.accept(ModItems.COCA_SEEDS.get());
                        output.accept(ModItems.POPPY_SEEDS.get());
                        output.accept(ModItems.KHAT_SEEDS.get());
                        output.accept(ModItems.DREAMLEAF_SEEDS.get());
                        output.accept(ModItems.MOONCAP_SEEDS.get());
                        output.accept(ModItems.LAB_GROW_LIGHT.get());
                        output.accept(ModItems.LAB_BENCH.get());
                        output.accept(ModItems.LAB_PLANTER.get());
                        output.accept(ModItems.VENTILATION_UNIT.get());
                        output.accept(ModItems.ENVIRONMENTAL_CONTROLLER.get());
                        output.accept(ModItems.WATER_TANK.get());
                        output.accept(ModItems.WATER_PUMP.get());
                        output.accept(ModItems.SPRINKLER.get());
                        output.accept(ModItems.DRYING_RACK.get());

                        output.accept(ModItems.FRESH_CANNABIS_BUDS.get());
                        output.accept(ModItems.COCA_LEAVES.get());
                        output.accept(ModItems.POPPY_PODS.get());
                        output.accept(ModItems.KHAT_LEAVES.get());
                        output.accept(ModItems.DREAMLEAF.get());
                        output.accept(ModItems.MOONCAP.get());

                        output.accept(ModItems.DRIED_CANNABIS.get());
                        output.accept(ModItems.DRIED_COCA.get());
                        output.accept(ModItems.DRIED_POPPY.get());
                        output.accept(ModItems.DRIED_KHAT.get());
                        output.accept(ModItems.DRIED_DREAMLEAF.get());
                        output.accept(ModItems.DRIED_MOONCAP.get());
                        output.accept(ModItems.HASHISH_MIX.get());

                        output.accept(ModItems.MARIJUANA_JOINT.get());
                        output.accept(ModItems.HASHISH.get());
                        output.accept(ModItems.COCAINE.get());
                        output.accept(ModItems.OPIUM.get());
                        output.accept(ModItems.HEROIN.get());
                        output.accept(ModItems.KHAT_BUNDLE.get());
                        output.accept(ModItems.ECSTASY.get());
                        output.accept(ModItems.LSD.get());
                    })
                    .build()
    );

    private ModCreativeTabs() {
    }
}
