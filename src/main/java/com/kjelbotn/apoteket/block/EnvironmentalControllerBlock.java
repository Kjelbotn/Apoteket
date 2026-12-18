package com.kjelbotn.apoteket.block;

import com.kjelbotn.apoteket.registry.ModBlocks;
import com.kjelbotn.apoteket.util.LaboratoryMath;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class EnvironmentalControllerBlock extends Block {
    public static final MapCodec<EnvironmentalControllerBlock> CODEC = simpleCodec(EnvironmentalControllerBlock::new);

    public EnvironmentalControllerBlock(Properties properties) { super(properties); }
    @Override public MapCodec<? extends EnvironmentalControllerBlock> codec() { return CODEC; }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        int planters = 0;
        int wetPlanters = 0;
        int farmland = 0;
        int moistFarmland = 0;
        int vents = 0;
        int activeVents = 0;
        int lights = 0;
        int sprinklers = 0;
        int readySprinklers = 0;
        int pumps = 0;
        int activePumps = 0;
        int tanks = 0;
        int dryingRacks = 0;
        int storedWater = 0;
        int totalCapacity = 0;
        int blockLight = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos.above());

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (!level.hasChunkAt(cursor)) continue;

                    BlockState nearby = level.getBlockState(cursor);

                    if (nearby.is(ModBlocks.LAB_PLANTER.get())) {
                        planters++;
                        if (nearby.getValue(LabPlanterBlock.MOISTURE) > 0) wetPlanters++;
                    }
                    if (nearby.getBlock() instanceof FarmBlock) {
                        farmland++;
                        if (nearby.getValue(FarmBlock.MOISTURE) > 0) moistFarmland++;
                    }
                    if (nearby.is(ModBlocks.VENTILATION_UNIT.get())) {
                        vents++;
                        if (nearby.getValue(VentilationBlock.ACTIVE)) activeVents++;
                    }
                    if (nearby.is(ModBlocks.LAB_GROW_LIGHT.get())) lights++;
                    if (nearby.is(ModBlocks.WATER_TANK.get())) {
                        tanks++;
                        if (level.getBlockEntity(cursor) instanceof WaterTankBlockEntity tank) {
                            storedWater += tank.getAmount();
                            totalCapacity += tank.getCapacity();
                        }
                    }
                    if (nearby.is(ModBlocks.WATER_PUMP.get())) {
                        pumps++;
                        if (nearby.getValue(WaterPumpBlock.ACTIVE)) activePumps++;
                        if (level.getBlockEntity(cursor) instanceof WaterPumpBlockEntity pump) {
                            storedWater += pump.getAmount();
                            totalCapacity += pump.getCapacity();
                        }
                    }
                    if (nearby.is(ModBlocks.SPRINKLER.get())) {
                        sprinklers++;
                        if (level.getBlockEntity(cursor) instanceof SprinklerBlockEntity sprinkler) {
                            if (sprinkler.isPressurized()) readySprinklers++;
                            storedWater += sprinkler.getAmount();
                            totalCapacity += sprinkler.getCapacity();
                        }
                    }
                    if (nearby.is(ModBlocks.DRYING_RACK.get())) dryingRacks++;
                }
            }
        }

        int dryPlanters = planters - wetPlanters;
        int dryFarmland = farmland - moistFarmland;
        int waterPercent = LaboratoryMath.percent(storedWater, totalCapacity);
        player.displayClientMessage(Component.translatable(
                "message.apoteket.environment_report",
                blockLight, lights, activeVents, vents,
                planters, wetPlanters, dryPlanters,
                farmland, moistFarmland, dryFarmland,
                sprinklers, readySprinklers,
                pumps, activePumps, tanks,
                storedWater, totalCapacity, waterPercent, dryingRacks
        ), false);
        return InteractionResult.CONSUME;
    }
}
