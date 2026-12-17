package com.kjelbotn.apoteket.block;

import com.kjelbotn.apoteket.Apoteket;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

/**
 * Standard Minecraft crop behavior. The matching seed item is resolved from
 * the registered block id (for example cannabis_crop -> cannabis_seeds).
 */
public final class ApoteketCropBlock extends CropBlock {
    public static final MapCodec<ApoteketCropBlock> CODEC = simpleCodec(ApoteketCropBlock::new);

    public ApoteketCropBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(this);
        String seedPath = blockId.getPath().replace("_crop", "_seeds");
        return BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath(Apoteket.MOD_ID, seedPath)
        );
    }
}
