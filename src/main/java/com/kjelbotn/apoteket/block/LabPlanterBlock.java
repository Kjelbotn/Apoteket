package com.kjelbotn.apoteket.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.server.level.ServerLevel;

public final class LabPlanterBlock extends Block {
    public static final MapCodec<LabPlanterBlock> CODEC = simpleCodec(LabPlanterBlock::new);
    public static final IntegerProperty MOISTURE = IntegerProperty.create("moisture", 0, 7);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 4, 16);

    public LabPlanterBlock(Properties properties) {
        super(properties.randomTicks().sound(SoundType.METAL));
        registerDefaultState(stateDefinition.any().setValue(MOISTURE, 0));
    }

    @Override public MapCodec<? extends LabPlanterBlock> codec() { return CODEC; }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MOISTURE);
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int moisture = state.getValue(MOISTURE);
        if (moisture > 0 && random.nextInt(5) == 0) {
            level.setBlock(pos, state.setValue(MOISTURE, moisture - 1), 2);
        }
    }

    public static void water(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof LabPlanterBlock && state.getValue(MOISTURE) < 7) {
            level.setBlock(pos, state.setValue(MOISTURE, 7), 3);
        }
    }
}