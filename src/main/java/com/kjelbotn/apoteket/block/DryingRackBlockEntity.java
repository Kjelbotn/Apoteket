package com.kjelbotn.apoteket.block;

import com.kjelbotn.apoteket.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.NonNullList;

public final class DryingRackBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 4;
    public static final int DRYING_TICKS = 1200;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final int[] progress = new int[SLOT_COUNT];

    public DryingRackBlockEntity(BlockPos pos, BlockState state) { super(com.kjelbotn.apoteket.registry.ModBlockEntities.DRYING_RACK.get(), pos, state); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DryingRackBlockEntity rack) {
        if (level.isClientSide) return;
        boolean changed = false;
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = rack.items.get(i);
            if (stack.isEmpty() || !accepts(stack)) continue;
            rack.progress[i]++;
            if (rack.progress[i] >= DRYING_TICKS) {
                rack.items.set(i, driedResult(stack));
                rack.progress[i] = DRYING_TICKS;
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.WOOL_HIT, net.minecraft.sounds.SoundSource.BLOCKS, 0.35F, 1.2F);
                changed = true;
            } else if (rack.progress[i] % 20 == 0) {
                changed = true;
            }
        }
        if (changed) rack.sync();
    }

    public static boolean accepts(ItemStack stack) {
        return stack.is(ModItems.FRESH_CANNABIS_BUDS.get()) || stack.is(ModItems.COCA_LEAVES.get()) ||
                stack.is(ModItems.POPPY_PODS.get()) || stack.is(ModItems.KHAT_LEAVES.get()) ||
                stack.is(ModItems.DREAMLEAF.get()) || stack.is(ModItems.MOONCAP.get());
    }

    private static ItemStack driedResult(ItemStack input) {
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
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (items.get(i).isEmpty()) { items.set(i, stack.copyWithCount(1)); progress[i] = 0; sync(); return true; }
        }
        return false;
    }

    public ItemStack takeFinished() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (!items.get(i).isEmpty() && progress[i] >= DRYING_TICKS) {
                ItemStack result = items.get(i).copy(); items.set(i, ItemStack.EMPTY); progress[i] = 0; sync(); return result;
            }
        }
        return ItemStack.EMPTY;
    }

    public ItemStack getItem(int slot) { return items.get(slot); }
    public int getProgress(int slot) { return progress[slot]; }
    public Component getStatusMessage() {
        int occupied = 0, drying = 0;
        for (int i = 0; i < SLOT_COUNT; i++) { if (!items.get(i).isEmpty()) { occupied++; if (progress[i] >= DRYING_TICKS) drying++; } }
        return Component.translatable("message.apoteket.rack_status", occupied, SLOT_COUNT, drying);
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (!items.get(i).isEmpty()) tag.put("Item" + i, items.get(i).save(registries));
            tag.putInt("Progress" + i, progress[i]);
        }
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int i = 0; i < SLOT_COUNT; i++) {
            items.set(i, tag.contains("Item" + i) ? ItemStack.parse(registries, tag.getCompound("Item" + i)).orElse(ItemStack.EMPTY) : ItemStack.EMPTY);
            progress[i] = Math.max(0, Math.min(DRYING_TICKS, tag.getInt("Progress" + i)));
        }
    }
}