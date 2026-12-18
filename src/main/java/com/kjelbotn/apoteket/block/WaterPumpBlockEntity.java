package com.kjelbotn.apoteket.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class WaterPumpBlockEntity extends BlockEntity {
    private final FluidTank tank = new FluidTank(4000, stack -> stack.is(Fluids.WATER)) {
        @Override protected void onContentsChanged() { setChanged(); }
    };

    public WaterPumpBlockEntity(BlockPos pos, BlockState state) { super(com.kjelbotn.apoteket.registry.ModBlockEntities.WATER_PUMP.get(), pos, state); }
    public IFluidHandler getFluidHandler() { return tank; }
    public int getAmount() { return tank.getFluidAmount(); }
    public int getCapacity() { return tank.getCapacity(); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WaterPumpBlockEntity pump) {
        if (level.isClientSide || !state.getValue(WaterPumpBlock.ACTIVE) || level.getGameTime() % 10 != 0) return;
        Direction facing = state.getValue(WaterPumpBlock.FACING);
        BlockPos inputPos = pos.relative(facing.getOpposite());
        BlockPos outputPos = pos.relative(facing);
        IFluidHandler input = level.getCapability(Capabilities.FluidHandler.BLOCK, inputPos, facing);
        if (input != null && pump.tank.getFluidAmount() < pump.tank.getCapacity()) {
            FluidUtil.tryFluidTransfer(pump.tank, input, 250, true);
        }
        IFluidHandler output = level.getCapability(Capabilities.FluidHandler.BLOCK, outputPos, facing.getOpposite());
        if (output != null && pump.tank.getFluidAmount() > 0) {
            FluidUtil.tryFluidTransfer(output, pump.tank, 250, true);
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) { super.saveAdditional(tag, registries); tag.put("Water", tank.writeToNBT(registries, new CompoundTag())); }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) { super.loadAdditional(tag, registries); if (tag.contains("Water")) tank.readFromNBT(registries, tag.getCompound("Water")); }
}