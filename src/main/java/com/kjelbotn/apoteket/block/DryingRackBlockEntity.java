package com.kjelbotn.apoteket.block;

import com.kjelbotn.apoteket.registry.ModItems;
import com.kjelbotn.apoteket.util.LaboratoryMath;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.state.BlockState;

public final class DryingRackBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 4;
    public static final int DRYING_TICKS = 2_400;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final int[] progress = new int[SLOT_COUNT];
    // Rendering asks for the visual item every frame. Cache the dried preview
    // after the halfway point instead of allocating a new ItemStack per frame.
    private final ItemStack[] driedVisualCache = {
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY
    };
    private boolean ventilationBoost;

    public DryingRackBlockEntity(BlockPos pos, BlockState state) {
        super(com.kjelbotn.apoteket.registry.ModBlockEntities.DRYING_RACK.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DryingRackBlockEntity rack) {
        if (level.isClientSide) return;

        // Airflow is a service relationship: the fan must point toward the rack.
        if (level.getGameTime() % 20 == 0) {
            rack.ventilationBoost = hasActiveVentilation(level, pos);
        }

        boolean changed = false;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack stack = rack.items.get(slot);
            if (stack.isEmpty() || !accepts(stack)) continue;

            int rate = LaboratoryMath.dryingRate(rack.ventilationBoost);
            int previous = rack.progress[slot];
            rack.progress[slot] = Math.min(DRYING_TICKS, previous + rate);

            if (rack.progress[slot] >= DRYING_TICKS) {
                rack.items.set(slot, driedResult(stack));
                rack.driedVisualCache[slot] = ItemStack.EMPTY;
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.WOOL_HIT,
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.35F, 1.2F);
                changed = true;
            } else if (rack.progress[slot] / 10 != previous / 10) {
                changed = true;
            }
        }

        if (changed) rack.sync();
    }

    private static boolean hasActiveVentilation(Level level, BlockPos origin) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!level.hasChunkAt(cursor)) continue;

                    BlockState state = level.getBlockState(cursor);
                    if (!(state.getBlock() instanceof VentilationBlock)
                            || !state.getValue(VentilationBlock.ACTIVE)) {
                        continue;
                    }

                    Direction facing = state.getValue(VentilationBlock.FACING);
                    int relativeX = origin.getX() - cursor.getX();
                    int relativeY = origin.getY() - cursor.getY();
                    int relativeZ = origin.getZ() - cursor.getZ();
                    if (LaboratoryMath.isInsideAirflow(relativeX, relativeY, relativeZ,
                            facing.getStepX(), facing.getStepZ())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean accepts(ItemStack stack) {
        return stack.is(ModItems.FRESH_CANNABIS_BUDS.get())
                || stack.is(ModItems.COCA_LEAVES.get())
                || stack.is(ModItems.POPPY_PODS.get())
                || stack.is(ModItems.KHAT_LEAVES.get())
                || stack.is(ModItems.DREAMLEAF.get())
                || stack.is(ModItems.MOONCAP.get());
    }

    public static ItemStack driedResult(ItemStack input) {
        if (input.is(ModItems.FRESH_CANNABIS_BUDS.get())) return new ItemStack(ModItems.DRIED_CANNABIS.get());
        if (input.is(ModItems.COCA_LEAVES.get())) return new ItemStack(ModItems.DRIED_COCA.get());
        if (input.is(ModItems.POPPY_PODS.get())) return new ItemStack(ModItems.DRIED_POPPY.get());
        if (input.is(ModItems.KHAT_LEAVES.get())) return new ItemStack(ModItems.DRIED_KHAT.get());
        if (input.is(ModItems.DREAMLEAF.get())) return new ItemStack(ModItems.DRIED_DREAMLEAF.get());
        if (input.is(ModItems.MOONCAP.get())) return new ItemStack(ModItems.DRIED_MOONCAP.get());
        return ItemStack.EMPTY;
    }

    public boolean insert(ItemStack stack) {
        if (!accepts(stack)) return false;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (items.get(slot).isEmpty()) {
                items.set(slot, stack.copyWithCount(1));
                progress[slot] = 0;
                driedVisualCache[slot] = ItemStack.EMPTY;
                sync();
                return true;
            }
        }
        return false;
    }

    public ItemStack takeFinished() {
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (!items.get(slot).isEmpty() && progress[slot] >= DRYING_TICKS) {
                ItemStack result = items.get(slot).copy();
                items.set(slot, ItemStack.EMPTY);
                progress[slot] = 0;
                driedVisualCache[slot] = ItemStack.EMPTY;
                sync();
                return result;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Drops every stored item when the rack itself is broken or replaced. */
    public void dropContents() {
        if (level == null || level.isClientSide) return;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack stack = items.get(slot);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(),
                        worldPosition.getZ(), stack);
                items.set(slot, ItemStack.EMPTY);
                progress[slot] = 0;
                driedVisualCache[slot] = ItemStack.EMPTY;
            }
        }
    }

    public ItemStack getItem(int slot) { return items.get(slot); }

    /**
     * The displayed harvest changes to its dried counterpart halfway through
     * the cycle, matching the visible loss of moisture from the item.
     */
    public ItemStack getVisualItem(int slot) {
        ItemStack stack = items.get(slot);
        if (stack.isEmpty()) return ItemStack.EMPTY;
        if (progress[slot] < DRYING_TICKS / 2) return stack;

        ItemStack cached = driedVisualCache[slot];
        if (cached.isEmpty()) {
            cached = driedResult(stack);
            if (cached.isEmpty()) return stack;
            driedVisualCache[slot] = cached;
        }
        return cached;
    }

    public int getProgress(int slot) { return progress[slot]; }
    public boolean isVentilationBoosted() { return ventilationBoost; }

    public Component getStatusMessage() {
        int occupied = 0;
        int finished = 0;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (!items.get(slot).isEmpty()) {
                occupied++;
                if (progress[slot] >= DRYING_TICKS) finished++;
            }
        }
        return Component.translatable("message.apoteket.rack_status", occupied, SLOT_COUNT, finished,
                ventilationBoost ? Component.translatable("message.apoteket.rack_ventilated") : Component.translatable("message.apoteket.rack_normal"));
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (!items.get(slot).isEmpty()) tag.put("Item" + slot, items.get(slot).save(registries));
            tag.putInt("Progress" + slot, progress[slot]);
        }
        tag.putBoolean("VentilationBoost", ventilationBoost);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            items.set(slot, tag.contains("Item" + slot)
                    ? ItemStack.parse(registries, tag.getCompound("Item" + slot)).orElse(ItemStack.EMPTY)
                    : ItemStack.EMPTY);
            progress[slot] = Math.max(0, Math.min(DRYING_TICKS, tag.getInt("Progress" + slot)));
            driedVisualCache[slot] = ItemStack.EMPTY;
        }
        ventilationBoost = tag.getBoolean("VentilationBoost");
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
