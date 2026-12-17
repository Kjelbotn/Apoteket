package com.kjelbotn.apoteket.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class WaterTankBlockEntity extends BlockEntity {
    public static final int CAPACITY = 16000;
    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.is(Fluids.WATER)) {
        @Override protected void onContentsChanged() {
            setChanged();
            updateLevelState();
        }
    };

    public WaterTankBlockEntity(BlockPos pos, BlockState state) { super(com.kjelbotn.apoteket.registry.ModBlockEntities.WATER_TANK.get(), pos, state); }
    public IFluidHandler getFluidHandler() { return tank; }
    public int getAmount() { return tank.getFluidAmount(); }
    public int getCapacity() { return tank.getCapacity(); }

    private void updateLevelState() {
        if (level == null || level.isClientSide) return;
        int amount = tank.getFluidAmount();
        int fillLevel = amount <= 0 ? 0 : Math.min(4, (amount * 4 + CAPACITY - 1) / CAPACITY);
        BlockState state = getBlockState();
        if (state.hasProperty(WaterTankBlock.FILL_LEVEL) && state.getValue(WaterTankBlock.FILL_LEVEL) != fillLevel) {
            level.setBlock(worldPosition, state.setValue(WaterTankBlock.FILL_LEVEL, fillLevel), 3);
        } else {
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Water", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Water")) tank.readFromNBT(registries, tag.getCompound("Water"));
    }
}