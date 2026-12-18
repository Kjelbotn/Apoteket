package com.kjelbotn.apoteket.client;

import com.kjelbotn.apoteket.registry.ModItems;
import com.kjelbotn.apoteket.util.LaboratoryMath;
import com.kjelbotn.apoteket.block.SprinklerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Client-only rotor animation. The sprinkler head is a mechanical part and
 * continues to rotate even while the water supply is empty.
 */
public final class SprinklerRenderer implements BlockEntityRenderer<SprinklerBlockEntity> {
    private static final ItemStack ROTOR_MODEL = new ItemStack(ModItems.SPRINKLER_ROTOR.get());

    public SprinklerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(SprinklerBlockEntity sprinkler, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (sprinkler.getLevel() == null) return;

        long gameTime = sprinkler.getLevel().getGameTime();
        // 81° per tick = 4.5 complete turns per second at 20 ticks per second.
        // Deliberately independent of tank pressure: the rotor never freezes.
        float angle = (float) Math.toDegrees(
                LaboratoryMath.sprinklerRotationRadians(gameTime, partialTick)
        );

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        poseStack.translate(-0.5D, 0.0D, -0.5D);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                ROTOR_MODEL, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                poseStack, buffers, sprinkler.getLevel(), 0
        );
        poseStack.popPose();
    }
}
