package com.kjelbotn.apoteket.block;

import com.kjelbotn.apoteket.util.LaboratoryMath;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class SprinklerBlockEntity extends BlockEntity {
    public static final int CAPACITY = 2_000;
    public static final int WATER_PER_CYCLE = 50;
    public static final int CYCLE_TICKS = 80;
    public static final int WATERING_RADIUS = 4;
    public static final int WATERING_DEPTH = 4;
    public static final double ROTATION_DEGREES_PER_TICK = 0.9D;
    public static final double SPRAY_HALF_ANGLE_DEGREES = 26.0D;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            sync();
        }
    };

    private int lastWateredBlocks;

    public SprinklerBlockEntity(BlockPos pos, BlockState state) {
        super(com.kjelbotn.apoteket.registry.ModBlockEntities.SPRINKLER.get(), pos, state);
    }

    public IFluidHandler getFluidHandler() { return tank; }
    public int getAmount() { return tank.getFluidAmount(); }
    public int getCapacity() { return tank.getCapacity(); }
    public int getFillPercent() { return LaboratoryMath.percent(getAmount(), getCapacity()); }
    public boolean isPressurized() { return tank.getFluidAmount() > 0; }
    public int getLastWateredBlocks() { return lastWateredBlocks; }

    public Component getStatusMessage() {
        return Component.translatable(
                "message.apoteket.sprinkler_status",
                getAmount(),
                getCapacity(),
                getFillPercent(),
                Component.translatable(isPressurized()
                        ? "message.apoteket.sprinkler_spraying"
                        : "message.apoteket.sprinkler_stopped"),
                WATERING_RADIUS,
                lastWateredBlocks
        );
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SprinklerBlockEntity sprinkler) {
        if (!(level instanceof ServerLevel serverLevel) || !sprinkler.isPressurized()) return;

        long gameTime = level.getGameTime();
        double angle = LaboratoryMath.sprinklerRotationRadians(gameTime, 0.0F);

        // The visual rotor and the server-side spray use the same game-time angle.
        // This keeps the visible nozzles aligned with the area that receives water.
        if (gameTime % 4L == 0L) {
            spawnSprayParticles(serverLevel, pos, angle);
        }

        if (gameTime % CYCLE_TICKS == 0L) {
            sprinkler.lastWateredBlocks = waterNearbySoil(level, pos, angle);
            int consumed = Math.min(WATER_PER_CYCLE, sprinkler.tank.getFluidAmount());
            // FluidTank.onContentsChanged also syncs lastWateredBlocks, which is
            // assigned above. Avoid a second redundant block update here.
            sprinkler.tank.drain(consumed, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private static void spawnSprayParticles(ServerLevel level, BlockPos pos, double angle) {
        for (int nozzle = 0; nozzle < 2; nozzle++) {
            double nozzleAngle = angle + nozzle * Math.PI;
            double dx = Math.cos(nozzleAngle);
            double dz = Math.sin(nozzleAngle);
            double x = pos.getX() + 0.5 + dx * 0.43;
            double y = pos.getY() + 0.82;
            double z = pos.getZ() + 0.5 + dz * 0.43;

            level.sendParticles(ParticleTypes.SPLASH, x, y, z, 0,
                    dx * 0.075, 0.018, dz * 0.075, 1.0);
            level.sendParticles(ParticleTypes.FALLING_WATER, x, y, z, 0,
                    dx * 0.055, -0.012, dz * 0.055, 1.0);
        }
    }

    /**
     * The two opposing nozzles sweep the four-block watering radius. Only soil
     * inside the current spray sector is irrigated during this pulse.
     */
    private static int waterNearbySoil(Level level, BlockPos sprinklerPos, double sprayAngle) {
        int watered = 0;
        double halfAngle = Math.toRadians(SPRAY_HALF_ANGLE_DEGREES);

        for (int dx = -WATERING_RADIUS; dx <= WATERING_RADIUS; dx++) {
            for (int dz = -WATERING_RADIUS; dz <= WATERING_RADIUS; dz++) {
                if (!LaboratoryMath.isWithinSprinklerRadius(dx, dz, WATERING_RADIUS)
                        || !LaboratoryMath.isInsideSprayArc(dx, dz, sprayAngle, halfAngle)) {
                    continue;
                }

                if (!hasClearSprayPath(level, sprinklerPos, dx, dz)) continue;

                for (int depth = 1; depth <= WATERING_DEPTH; depth++) {
                    BlockPos target = sprinklerPos.offset(dx, -depth, dz);
                    if (!level.hasChunkAt(target) || !hasClearWaterPath(level, sprinklerPos, target)) {
                        continue;
                    }

                    BlockState targetState = level.getBlockState(target);
                    if (targetState.getBlock() instanceof LabPlanterBlock) {
                        int before = targetState.getValue(LabPlanterBlock.MOISTURE);
                        if (before < 7) {
                            LabPlanterBlock.addMoisture(level, target, 2);
                            watered++;
                        }
                        break;
                    }

                    if (targetState.getBlock() instanceof FarmBlock) {
                        int before = targetState.getValue(FarmBlock.MOISTURE);
                        if (before < 7) {
                            level.setBlock(target,
                                    targetState.setValue(FarmBlock.MOISTURE, Math.min(7, before + 2)), 3);
                            watered++;
                        }
                        break;
                    }
                }
            }
        }
        return watered;
    }

    private static boolean hasClearSprayPath(Level level, BlockPos origin, int dx, int dz) {
        int steps = Math.max(Math.abs(dx), Math.abs(dz)) * 2;
        if (steps <= 1) return true;

        for (int step = 1; step < steps; step++) {
            double fraction = step / (double) steps;
            int x = (int) Math.floor(origin.getX() + 0.5D + dx * fraction);
            int z = (int) Math.floor(origin.getZ() + 0.5D + dz * fraction);
            BlockPos check = new BlockPos(x, origin.getY(), z);
            if (!level.hasChunkAt(check) || level.getBlockState(check).blocksMotion()) {
                return false;
            }
        }
        return true;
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
        setChanged();
        if (level != null && !level.isClientSide && !isRemoved()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Water", tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("LastWateredBlocks", lastWateredBlocks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Water")) {
            tank.readFromNBT(registries, tag.getCompound("Water"));
        }
        lastWateredBlocks = Math.max(0, tag.getInt("LastWateredBlocks"));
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
