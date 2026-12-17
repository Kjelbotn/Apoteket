package com.kjelbotn.apoteket.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class VentilationBlockEntity extends BlockEntity {
    public VentilationBlockEntity(BlockPos pos, BlockState state) { super(com.kjelbotn.apoteket.registry.ModBlockEntities.VENTILATION.get(), pos, state); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, VentilationBlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel) || !state.getValue(VentilationBlock.ACTIVE) || level.getGameTime() % 5 != 0) return;
        Direction facing = state.getValue(VentilationBlock.FACING);
        double x = pos.getX() + 0.5 + facing.getStepX() * 0.58;
        double y = pos.getY() + 0.62;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.58;
        double vx = facing.getStepX() * 0.12;
        double vz = facing.getStepZ() * 0.12;
        serverLevel.sendParticles(ParticleTypes.CLOUD, x, y, z, 2, 0.04, 0.04, 0.04, 0.03);
        serverLevel.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.02, 0.02, 0.02, 0.01);
        serverLevel.sendParticles(ParticleTypes.CLOUD, x + vx * 2, y, z + vz * 2, 1, 0.025, 0.025, 0.025, 0.02);
    }
}