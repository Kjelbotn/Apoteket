package com.kjelbotn.apoteket.registry;

import com.kjelbotn.apoteket.Apoteket;
import com.kjelbotn.apoteket.block.ApoteketCropBlock;
import com.kjelbotn.apoteket.block.DryingRackBlock;
import com.kjelbotn.apoteket.block.EnvironmentalControllerBlock;
import com.kjelbotn.apoteket.block.LabBenchBlock;
import com.kjelbotn.apoteket.block.LabGrowLightBlock;
import com.kjelbotn.apoteket.block.LabPlanterBlock;
import com.kjelbotn.apoteket.block.SprinklerBlock;
import com.kjelbotn.apoteket.block.VentilationBlock;
import com.kjelbotn.apoteket.block.WaterPumpBlock;
import com.kjelbotn.apoteket.block.WaterTankBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;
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

    public static final DeferredBlock<LabGrowLightBlock> LAB_GROW_LIGHT = BLOCKS.registerBlock(
            "lab_grow_light", LabGrowLightBlock::new,
            BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.METAL).noOcclusion().lightLevel(state -> 15));
    public static final DeferredBlock<LabBenchBlock> LAB_BENCH = BLOCKS.registerBlock(
            "lab_bench", LabBenchBlock::new,
            BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<LabPlanterBlock> LAB_PLANTER = BLOCKS.registerBlock(
            "lab_planter", LabPlanterBlock::new,
            BlockBehaviour.Properties.of().strength(2.0F).noOcclusion().randomTicks());
    public static final DeferredBlock<VentilationBlock> VENTILATION_UNIT = BLOCKS.registerBlock(
            "ventilation_unit", VentilationBlock::new,
            BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.METAL).noOcclusion());
    public static final DeferredBlock<EnvironmentalControllerBlock> ENVIRONMENTAL_CONTROLLER = BLOCKS.registerBlock(
            "environmental_controller", EnvironmentalControllerBlock::new,
            BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.METAL).noOcclusion().lightLevel(state -> 3));
    public static final DeferredBlock<WaterTankBlock> WATER_TANK = BLOCKS.registerBlock(
            "water_tank", WaterTankBlock::new,
            BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.METAL).noOcclusion());
    public static final DeferredBlock<WaterPumpBlock> WATER_PUMP = BLOCKS.registerBlock(
            "water_pump", WaterPumpBlock::new,
            BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.METAL).noOcclusion());
    public static final DeferredBlock<SprinklerBlock> SPRINKLER = BLOCKS.registerBlock(
            "sprinkler", SprinklerBlock::new,
            BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.METAL).noOcclusion());
    public static final DeferredBlock<DryingRackBlock> DRYING_RACK = BLOCKS.registerBlock(
            "drying_rack", DryingRackBlock::new,
            BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.WOOD).noOcclusion());

    private ModBlocks() {}

    private static DeferredBlock<ApoteketCropBlock> crop(String name) {
        return BLOCKS.registerBlock(name, ApoteketCropBlock::new,
                BlockBehaviour.Properties.of().noCollission().randomTicks().instabreak().sound(SoundType.CROP));
    }
}