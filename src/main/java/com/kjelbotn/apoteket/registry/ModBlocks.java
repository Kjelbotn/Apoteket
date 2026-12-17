package com.kjelbotn.apoteket.registry;

import com.kjelbotn.apoteket.Apoteket;
import com.kjelbotn.apoteket.block.ApoteketCropBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Apoteket.MOD_ID);

    public static final DeferredBlock<ApoteketCropBlock> CANNABIS_CROP = crop("cannabis_crop");
    public static final DeferredBlock<ApoteketCropBlock> COCA_CROP = crop("coca_crop");
    public static final DeferredBlock<ApoteketCropBlock> POPPY_CROP = crop("poppy_crop");
    public static final DeferredBlock<ApoteketCropBlock> KHAT_CROP = crop("khat_crop");
    public static final DeferredBlock<ApoteketCropBlock> DREAMLEAF_CROP = crop("dreamleaf_crop");
    public static final DeferredBlock<ApoteketCropBlock> MOONCAP_CROP = crop("mooncap_crop");

    // A level-15 light source lets standard crops grow in enclosed laboratory rooms.
    public static final DeferredBlock<Block> LAB_GROW_LIGHT = BLOCKS.registerBlock(
            "lab_grow_light",
            Block::new,
            BlockBehaviour.Properties.of()
                    .strength(1.5F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 15)
    );

    // Opens the familiar 3x3 crafting interface, styled as a laboratory work surface.
    public static final DeferredBlock<CraftingTableBlock> LAB_BENCH = BLOCKS.registerBlock(
            "lab_bench",
            CraftingTableBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(2.5F)
                    .sound(SoundType.METAL)
    );

    private ModBlocks() {
    }

    private static DeferredBlock<ApoteketCropBlock> crop(String name) {
        return BLOCKS.registerBlock(
                name,
                ApoteketCropBlock::new,
                BlockBehaviour.Properties.of()
                        .noCollission()
                        .randomTicks()
                        .instabreak()
                        .sound(SoundType.CROP)
        );
    }
}
