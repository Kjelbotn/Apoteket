package com.kjelbotn.apoteket.registry;

import com.kjelbotn.apoteket.Apoteket;
import com.kjelbotn.apoteket.block.DryingRackBlockEntity;
import com.kjelbotn.apoteket.block.SprinklerBlockEntity;
import com.kjelbotn.apoteket.block.VentilationBlockEntity;
import com.kjelbotn.apoteket.block.WaterPumpBlockEntity;
import com.kjelbotn.apoteket.block.WaterTankBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Apoteket.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VentilationBlockEntity>> VENTILATION = BLOCK_ENTITY_TYPES.register("ventilation", () -> BlockEntityType.Builder.of(VentilationBlockEntity::new, ModBlocks.VENTILATION_UNIT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterTankBlockEntity>> WATER_TANK = BLOCK_ENTITY_TYPES.register("water_tank", () -> BlockEntityType.Builder.of(WaterTankBlockEntity::new, ModBlocks.WATER_TANK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterPumpBlockEntity>> WATER_PUMP = BLOCK_ENTITY_TYPES.register("water_pump", () -> BlockEntityType.Builder.of(WaterPumpBlockEntity::new, ModBlocks.WATER_PUMP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SprinklerBlockEntity>> SPRINKLER = BLOCK_ENTITY_TYPES.register("sprinkler", () -> BlockEntityType.Builder.of(SprinklerBlockEntity::new, ModBlocks.SPRINKLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DryingRackBlockEntity>> DRYING_RACK = BLOCK_ENTITY_TYPES.register("drying_rack", () -> BlockEntityType.Builder.of(DryingRackBlockEntity::new, ModBlocks.DRYING_RACK.get()).build(null));

    private ModBlockEntities() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WATER_TANK.get(), (be, side) -> be.getFluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WATER_PUMP.get(), (be, side) -> be.getFluidHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SPRINKLER.get(), (be, side) -> be.getFluidHandler());
    }
}