package com.kjelbotn.apoteket.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class LabPlanterBlock extends Block {
    public static final MapCodec<LabPlanterBlock> CODEC = simpleCodec(LabPlanterBlock::new);
    public static final IntegerProperty MOISTURE = IntegerProperty.create("moisture", 0, 7);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);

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

    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.WATER_BUCKET) || state.getValue(MOISTURE) >= 7) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(MOISTURE, 7), 3);
            if (!player.getAbilities().instabuild) player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.9F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Adds a measured irrigation pulse without instantly saturating a large farm. */
    public static void addMoisture(Level level, BlockPos pos, int amount) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof LabPlanterBlock) {
            int current = state.getValue(MOISTURE);
            int next = Math.min(7, current + Math.max(0, amount));
            if (next != current) level.setBlock(pos, state.setValue(MOISTURE, next), 3);
        }
    }

    public static void water(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof LabPlanterBlock && state.getValue(MOISTURE) < 7) {
            level.setBlock(pos, state.setValue(MOISTURE, 7), 3);
        }
    }
}
