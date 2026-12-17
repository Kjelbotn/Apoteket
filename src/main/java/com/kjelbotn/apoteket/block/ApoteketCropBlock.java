package com.kjelbotn.apoteket.block;

import com.kjelbotn.apoteket.Apoteket;
import com.kjelbotn.apoteket.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Standard crops with an optional moisture-aware laboratory substrate. */
public final class ApoteketCropBlock extends CropBlock {
    public static final MapCodec<ApoteketCropBlock> CODEC = simpleCodec(ApoteketCropBlock::new);
    public ApoteketCropBlock(Properties properties) { super(properties); }
    @Override public MapCodec<? extends CropBlock> codec() { return CODEC; }

    @Override protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.FARMLAND) || state.is(ModBlocks.LAB_PLANTER.get()) || super.mayPlaceOn(state, level, pos);
    }

    @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState soil = level.getBlockState(pos.below());
        if (soil.getBlock() instanceof LabPlanterBlock && soil.getValue(LabPlanterBlock.MOISTURE) == 0) {
            return;
        }
        super.randomTick(state, level, pos, random);
    }

    @Override protected ItemLike getBaseSeedId() {
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(this);
        String seedPath = blockId.getPath().replace("_crop", "_seeds");
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(Apoteket.MOD_ID, seedPath));
    }
}
