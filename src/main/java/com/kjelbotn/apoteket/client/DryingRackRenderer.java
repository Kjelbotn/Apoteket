package com.kjelbotn.apoteket.client;

import com.kjelbotn.apoteket.block.DryingRackBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.vertex.PoseStack;

public final class DryingRackRenderer implements BlockEntityRenderer<DryingRackBlockEntity> {
    public DryingRackRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(DryingRackBlockEntity rack, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (rack.getLevel() == null) return;
        for (int i = 0; i < DryingRackBlockEntity.SLOT_COUNT; i++) {
            ItemStack item = rack.getItem(i);
            if (item.isEmpty()) continue;
            poseStack.pushPose();
            poseStack.translate(0.20 + i * 0.20, 0.53, 0.50);
            poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.42F, 0.42F, 0.42F);
            Minecraft.getInstance().getItemRenderer().renderStatic(item, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffers, rack.getLevel(), i);
            poseStack.popPose();
        }
    }
}