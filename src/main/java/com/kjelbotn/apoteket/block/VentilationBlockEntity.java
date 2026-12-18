package com.kjelbotn.apoteket.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class VentilationBlockEntity extends BlockEntity {
    public VentilationBlockEntity(BlockPos pos, BlockState state) {
        super(com.kjelbotn.apoteket.registry.ModBlockEntities.VENTILATION.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, VentilationBlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel)
                || !state.getValue(VentilationBlock.ACTIVE)
                || level.getGameTime() % 5 != 0) {
            return;
        }

        Direction facing = state.getValue(VentilationBlock.FACING);
        double px = -facing.getStepZ();
        double pz = facing.getStepX();
        double baseX = pos.getX() + 0.5 + facing.getStepX() * 0.58;
        double baseY = pos.getY() + 0.54;
        double baseZ = pos.getZ() + 0.5 + facing.getStepZ() * 0.58;

        // Three narrow streams make the airflow read as a directed fan current.
        for (int lane = -1; lane <= 1; lane++) {
            double x = baseX + px * lane * 0.13;
            double z = baseZ + pz * lane * 0.13;
            double driftX = facing.getStepX() * 0.075 + px * lane * 0.008;
            double driftZ = facing.getStepZ() * 0.075 + pz * lane * 0.008;
            serverLevel.sendParticles(ParticleTypes.CLOUD, x, baseY, z, 0, driftX, 0.006, driftZ, 1.0);
        }

        // A very light dust trail appears farther out, not as a constant smoke plume.
        if (level.getGameTime() % 20 == 0) {
            double x = baseX + facing.getStepX() * 0.55;
            double z = baseZ + facing.getStepZ() * 0.55;
            serverLevel.sendParticles(ParticleTypes.SMOKE, x, baseY, z, 1, 0.025, 0.015, 0.025, 0.003);
        }
    }
}
