package com.kjelbotn.apoteket.block;

import com.kjelbotn.apoteket.util.LaboratoryMath;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class WaterTankBlockEntity extends BlockEntity {
    public static final int CAPACITY = 16_000;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            updateLevelState();
            sync();
        }
    };

    public WaterTankBlockEntity(BlockPos pos, BlockState state) {
        super(com.kjelbotn.apoteket.registry.ModBlockEntities.WATER_TANK.get(), pos, state);
    }

    public IFluidHandler getFluidHandler() { return tank; }
    public int getAmount() { return tank.getFluidAmount(); }
    public int getCapacity() { return tank.getCapacity(); }
    public int getFillPercent() { return LaboratoryMath.percent(getAmount(), getCapacity()); }

    /**
     * The client only needs a block update when the visible 2,000 mB band
     * changes. The exact amount is still saved in the block entity every time.
     */
    private void updateLevelState() {
        if (level == null || level.isClientSide || isRemoved()) return;

        int fillLevel = LaboratoryMath.tankFillLevel(tank.getFluidAmount(), CAPACITY);
        BlockState current = level.getBlockState(worldPosition);

        if (current.hasProperty(WaterTankBlock.FILL_LEVEL)
                && current.getValue(WaterTankBlock.FILL_LEVEL) != fillLevel) {
            level.setBlock(worldPosition, current.setValue(WaterTankBlock.FILL_LEVEL, fillLevel), 2);
        }
    }

    /**
     * The fill-level block state only changes every 2,000 mB, but fluid-container
     * interactions also need the exact client-side amount between those bands.
     */
    private void sync() {
        if (level != null && !level.isClientSide && !isRemoved()) {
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
        updateLevelState();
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
