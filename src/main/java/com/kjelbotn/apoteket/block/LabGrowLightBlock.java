package com.kjelbotn.apoteket.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class LabGrowLightBlock extends Block {
    public static final MapCodec<LabGrowLightBlock> CODEC = simpleCodec(LabGrowLightBlock::new);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 10, 0, 16, 16, 16),
            Block.box(1, 9, 1, 15, 10, 15)
    );

    public LabGrowLightBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<LabGrowLightBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
