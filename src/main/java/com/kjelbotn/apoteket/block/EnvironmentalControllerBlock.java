package com.kjelbotn.apoteket.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class EnvironmentalControllerBlock extends Block {
    public static final MapCodec<EnvironmentalControllerBlock> CODEC = simpleCodec(EnvironmentalControllerBlock::new);
    public EnvironmentalControllerBlock(Properties properties) { super(properties); }
    @Override public MapCodec<? extends EnvironmentalControllerBlock> codec() { return CODEC; }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        int planters = 0, vents = 0, lights = 0, sprinklers = 0, tanks = 0;
        int blockLight = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos.above());
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -4; dx <= 4; dx++) for (int dy = -2; dy <= 2; dy++) for (int dz = -4; dz <= 4; dz++) {
            cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
            if (!level.hasChunkAt(cursor)) continue;
            BlockState nearby = level.getBlockState(cursor);
            if (nearby.is(com.kjelbotn.apoteket.registry.ModBlocks.LAB_PLANTER.get())) planters++;
            if (nearby.is(com.kjelbotn.apoteket.registry.ModBlocks.VENTILATION_UNIT.get())) vents++;
            if (nearby.is(com.kjelbotn.apoteket.registry.ModBlocks.LAB_GROW_LIGHT.get())) lights++;
            if (nearby.is(com.kjelbotn.apoteket.registry.ModBlocks.SPRINKLER.get())) sprinklers++;
            if (nearby.is(com.kjelbotn.apoteket.registry.ModBlocks.WATER_TANK.get())) tanks++;
        }
        player.displayClientMessage(Component.translatable("message.apoteket.environment_report", blockLight, lights, vents, sprinklers, tanks, planters), false);
        return InteractionResult.CONSUME;
    }
}