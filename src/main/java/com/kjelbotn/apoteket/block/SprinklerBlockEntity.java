package com.kjelbotn.apoteket.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class SprinklerBlockEntity extends BlockEntity {
    private final FluidTank tank = new FluidTank(2000, stack -> stack.is(Fluids.WATER)) {
        @Override protected void onContentsChanged() { setChanged(); }
    };

    public SprinklerBlockEntity(BlockPos pos, BlockState state) { super(com.kjelbotn.apoteket.registry.ModBlockEntities.SPRINKLER.get(), pos, state); }
    public IFluidHandler getFluidHandler() { return tank; }
    public int getAmount() { return tank.getFluidAmount(); }
    public int getCapacity() { return tank.getCapacity(); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SprinklerBlockEntity sprinkler) {
        if (!(level instanceof ServerLevel serverLevel) || level.getGameTime() % 80 != 0 || sprinkler.tank.getFluidAmount() < 50) return;
        sprinkler.tank.drain(50, IFluidHandler.FluidAction.EXECUTE);
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (dx * dx + dz * dz > 12) continue;
            BlockPos planterPos = pos.offset(dx, -1, dz);
            if (level.getBlockState(planterPos).getBlock() instanceof LabPlanterBlock) {
                LabPlanterBlock.water(level, planterPos);
            }
            double x = pos.getX() + 0.5 + dx * 0.28;
            double z = pos.getZ() + 0.5 + dz * 0.28;
            serverLevel.sendParticles(ParticleTypes.SPLASH, x, pos.getY() + 1.05, z, 2, 0.08, 0.06, 0.08, 0.02);
        }
        sprinkler.setChanged();
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) { super.saveAdditional(tag, registries); tag.put("Water", tank.writeToNBT(registries, new CompoundTag())); }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) { super.loadAdditional(tag, registries); if (tag.contains("Water")) tank.readFromNBT(registries, tag.getCompound("Water")); }
}