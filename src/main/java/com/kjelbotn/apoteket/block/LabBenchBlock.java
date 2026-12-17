package com.kjelbotn.apoteket.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class LabBenchBlock extends CraftingTableBlock {
    public static final MapCodec<LabBenchBlock> CODEC = simpleCodec(LabBenchBlock::new);

    private static final VoxelShape SHAPE = createShape();

    public LabBenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CraftingTableBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        // Run the bench interaction first, even when the player is holding an item.
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        player.openMenu(getMenuProvider(state, level, pos));
        return InteractionResult.CONSUME;
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider(
                (containerId, inventory, menuPlayer) ->
                        new CraftingMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)),
                Component.translatable("container.apoteket.lab_bench")
        );
    }

    private static VoxelShape createShape() {
        VoxelShape shape = Block.box(1, 0, 1, 3, 10, 3);
        shape = Shapes.or(shape, Block.box(13, 0, 1, 15, 10, 3));
        shape = Shapes.or(shape, Block.box(1, 0, 13, 3, 10, 15));
        shape = Shapes.or(shape, Block.box(13, 0, 13, 15, 10, 15));
        shape = Shapes.or(shape, Block.box(3, 3, 1, 13, 9, 15));
        shape = Shapes.or(shape, Block.box(0, 10, 0, 16, 13, 16));
        shape = Shapes.or(shape, Block.box(4, 13, 11, 12, 16, 15));
        return shape;
    }
}
