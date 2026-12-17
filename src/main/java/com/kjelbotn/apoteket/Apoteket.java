package com.kjelbotn.apoteket;

import com.kjelbotn.apoteket.registry.ModBlocks;
import com.kjelbotn.apoteket.registry.ModBlockEntities;
import com.kjelbotn.apoteket.registry.ModCreativeTabs;
import com.kjelbotn.apoteket.registry.ModEffects;
import com.kjelbotn.apoteket.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(Apoteket.MOD_ID)
public final class Apoteket {
    public static final String MOD_ID = "apoteket";

    public Apoteket(IEventBus modEventBus, ModContainer modContainer) {
        ModEffects.MOB_EFFECTS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(ModBlockEntities::registerCapabilities);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);
    }
}
