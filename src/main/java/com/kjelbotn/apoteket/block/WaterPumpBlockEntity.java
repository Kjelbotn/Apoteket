package com.kjelbotn.apoteket.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.kjelbotn.apoteket.util.LaboratoryMath;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class WaterPumpBlockEntity extends BlockEntity {
    public static final int CAPACITY = 4_000;
    public static final int TRANSFER_PER_CYCLE = 250;
    public static final int CYCLE_TICKS = 10;
    public static final int SOURCE_EXTRACTION_TICKS = 40;
    public static final int SOURCE_BLOCK_VOLUME = 1_000;

    private boolean batchingFluidChanges;
    private boolean fluidSyncPending;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            if (batchingFluidChanges) {
                fluidSyncPending = true;
                setChanged();
            } else {
                sync();
            }
        }
    };

    public WaterPumpBlockEntity(BlockPos pos, BlockState state) {
        super(com.kjelbotn.apoteket.registry.ModBlockEntities.WATER_PUMP.get(), pos, state);
    }

    private final IFluidHandler intakeHandler = new IFluidHandler() {
        @Override public int getTanks() { return tank.getTanks(); }
        @Override public FluidStack getFluidInTank(int tankIndex) { return tank.getFluidInTank(tankIndex); }
        @Override public int getTankCapacity(int tankIndex) { return tank.getTankCapacity(tankIndex); }
        @Override public boolean isFluidValid(int tankIndex, FluidStack stack) { return tank.isFluidValid(tankIndex, stack); }
        @Override public int fill(FluidStack resource, FluidAction action) { return tank.fill(resource, action); }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }
        @Override public FluidStack drain(int maxDrain, FluidAction action) { return FluidStack.EMPTY; }
    };

    private final IFluidHandler dischargeHandler = new IFluidHandler() {
        @Override public int getTanks() { return tank.getTanks(); }
        @Override public FluidStack getFluidInTank(int tankIndex) { return tank.getFluidInTank(tankIndex); }
        @Override public int getTankCapacity(int tankIndex) { return tank.getTankCapacity(tankIndex); }
        @Override public boolean isFluidValid(int tankIndex, FluidStack stack) { return false; }
        @Override public int fill(FluidStack resource, FluidAction action) { return 0; }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return tank.drain(resource, action); }
        @Override public FluidStack drain(int maxDrain, FluidAction action) { return tank.drain(maxDrain, action); }
    };

    /** The rear face accepts water; the front face only exposes water for extraction. */
    public IFluidHandler getFluidHandler(Direction side) {
        if (side == null) return null;
        Direction facing = getBlockState().getValue(WaterPumpBlock.FACING);
        if (LaboratoryMath.isPumpInputSide(facing, side)) return intakeHandler;
        if (LaboratoryMath.isPumpOutputSide(facing, side)) return dischargeHandler;
        return null;
    }
    public int getAmount() { return tank.getFluidAmount(); }
    public int getCapacity() { return tank.getCapacity(); }
    public int getFillPercent() {
        if (getCapacity() <= 0) return 0;
        return (int) Math.round(getAmount() * 100.0D / getCapacity());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WaterPumpBlockEntity pump) {
        if (level.isClientSide
                || !state.getValue(WaterPumpBlock.ACTIVE)
                || level.getGameTime() % CYCLE_TICKS != 0) {
            return;
        }

        Direction facing = state.getValue(WaterPumpBlock.FACING);
        BlockPos inputPos = pos.relative(facing.getOpposite());
        BlockPos outputPos = pos.relative(facing);

        // The capability face is the face looking toward the pump.
        IFluidHandler input = level.getCapability(
                Capabilities.FluidHandler.BLOCK, inputPos, facing);
        IFluidHandler output = level.getCapability(
                Capabilities.FluidHandler.BLOCK, outputPos, facing.getOpposite());

        // Pull and push are one logical pump cycle. Batch tank callbacks so a
        // pass-through transfer produces one client update instead of two.
        pump.batchingFluidChanges = true;
        try {
            if (input != null && pump.tank.getFluidAmount() < CAPACITY) {
                FluidUtil.tryFluidTransfer(pump.tank, input, TRANSFER_PER_CYCLE, true);
            } else if (input == null
                    && level.getGameTime() % SOURCE_EXTRACTION_TICKS == 0
                    && pump.tank.getFluidAmount() <= CAPACITY - SOURCE_BLOCK_VOLUME) {
                pump.pullWorldWaterSource(level, inputPos);
            }

            if (output != null && pump.tank.getFluidAmount() > 0) {
                FluidUtil.tryFluidTransfer(output, pump.tank, TRANSFER_PER_CYCLE, true);
            }
        } finally {
            pump.batchingFluidChanges = false;
            if (pump.fluidSyncPending) {
                pump.fluidSyncPending = false;
                pump.sync();
            }
        }
    }

    /**
     * A mechanical intake can draw a full source block from the world when no
     * FluidHandler is attached at the rear. Flowing water and waterlogged blocks
     * are intentionally left untouched; only a real source block is consumed.
     */
    private void pullWorldWaterSource(Level level, BlockPos inputPos) {
        if (!level.hasChunkAt(inputPos) || !level.getBlockState(inputPos).is(Blocks.WATER)
                || !level.getFluidState(inputPos).isSource()) {
            return;
        }

        FluidStack sourceWater = new FluidStack(Fluids.WATER, SOURCE_BLOCK_VOLUME);
        if (tank.fill(sourceWater, IFluidHandler.FluidAction.SIMULATE) != SOURCE_BLOCK_VOLUME) {
            return;
        }

        level.setBlock(inputPos, Blocks.AIR.defaultBlockState(), 3);
        tank.fill(sourceWater, IFluidHandler.FluidAction.EXECUTE);
    }

    private void sync() {
        setChanged();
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
