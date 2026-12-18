package com.kjelbotn.apoteket.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class SprinklerBlockEntity extends BlockEntity {
    public static final int CAPACITY = 2_000;
    public static final int WATER_PER_CYCLE = 50;
    public static final int CYCLE_TICKS = 80;
    /** A quarter-turn every five seconds gives a calm, approximately 3 RPM sweep. */
    public static final int ROTATION_STEP_TICKS = 100;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            sync();
        }
    };

    public SprinklerBlockEntity(BlockPos pos, BlockState state) {
        super(com.kjelbotn.apoteket.registry.ModBlockEntities.SPRINKLER.get(), pos, state);
    }

    public IFluidHandler getFluidHandler() { return tank; }
    public int getAmount() { return tank.getFluidAmount(); }
    public int getCapacity() { return tank.getCapacity(); }
    public int getFillPercent() {
        return getCapacity() <= 0 ? 0 : (int) Math.round(getAmount() * 100.0D / getCapacity());
    }
    public boolean isPressurized() { return tank.getFluidAmount() >= WATER_PER_CYCLE; }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SprinklerBlockEntity sprinkler) {
        if (!(level instanceof ServerLevel serverLevel) || !sprinkler.isPressurized()) return;

        long time = level.getGameTime();

        // The two-nozzle rotor moves slowly instead of snapping around several times a second.
        if (time % ROTATION_STEP_TICKS == 0) {
            int nextRotation = (state.getValue(SprinklerBlock.ROTATION) + 1) & 3;
            level.setBlock(pos, state.setValue(SprinklerBlock.ROTATION, nextRotation), 3);
            state = level.getBlockState(pos);
        }

        // Fine droplets leave the rotating nozzles on a small upward arc, then fall.
        if (time % 4 == 0) {
            double baseAngle = state.getValue(SprinklerBlock.ROTATION) * (Math.PI / 2.0);
            for (int nozzle = 0; nozzle < 2; nozzle++) {
                double angle = baseAngle + nozzle * Math.PI;
                double nx = Math.cos(angle);
                double nz = Math.sin(angle);
                double x = pos.getX() + 0.5 + nx * 0.38;
                double y = pos.getY() + 0.82;
                double z = pos.getZ() + 0.5 + nz * 0.38;
                serverLevel.sendParticles(ParticleTypes.SPLASH, x, y, z, 0,
                        nx * 0.11, 0.075, nz * 0.11, 1.0);
                serverLevel.sendParticles(ParticleTypes.FALLING_WATER, x, y, z, 1,
                        0.015, 0.015, 0.015, 0.015);
            }
        }

        // One measured irrigation pulse per four seconds.
        if (time % CYCLE_TICKS == 0) {
            sprinkler.tank.drain(WATER_PER_CYCLE, IFluidHandler.FluidAction.EXECUTE);
            waterNearbyPlanters(level, pos);
        }
    }

    private static void waterNearbyPlanters(Level level, BlockPos sprinklerPos) {
        // A ceiling-mounted sprinkler waters planters up to four blocks below it.
        // Solid blocks between the nozzles and a planter stop the water.
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 13) continue;
                for (int dy = 1; dy <= 4; dy++) {
                    BlockPos target = sprinklerPos.offset(dx, -dy, dz);
                    if (!level.hasChunkAt(target) || !hasClearWaterPath(level, sprinklerPos, target)) {
                        continue;
                    }
                    if (level.getBlockState(target).getBlock() instanceof LabPlanterBlock) {
                        LabPlanterBlock.addMoisture(level, target, 2);
                    }
                }
            }
        }
    }

    private static boolean hasClearWaterPath(Level level, BlockPos sprinklerPos, BlockPos target) {
        for (int y = sprinklerPos.getY() - 1; y > target.getY(); y--) {
            BlockPos between = new BlockPos(target.getX(), y, target.getZ());
            if (!level.hasChunkAt(between) || level.getBlockState(between).blocksMotion()) {
                return false;
            }
        }
        return true;
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Water", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Water")) {
            tank.readFromNBT(registries, tag.getCompound("Water"));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
