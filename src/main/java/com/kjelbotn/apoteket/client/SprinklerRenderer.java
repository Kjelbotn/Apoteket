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
 * rotates only while the tank contains water, and stops immediately when empty.
 */
public final class SprinklerRenderer implements BlockEntityRenderer<SprinklerBlockEntity> {
    private static final ItemStack ROTOR_MODEL = new ItemStack(ModItems.SPRINKLER_ROTOR.get());

    public SprinklerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(SprinklerBlockEntity sprinkler, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (sprinkler.getLevel() == null || !sprinkler.isPressurized()) return;

        long gameTime = sprinkler.getLevel().getGameTime();
        // 81° per tick = 4.5 complete turns per second at 20 ticks per second.
        // The rotor is rendered only while pressurized; no water means no rotation.
        float angle = (float) Math.toDegrees(
                LaboratoryMath.sprinklerRotationRadians(gameTime, partialTick)
        );

        poseStack.pushPose();
        // The rotor hub is centred at y=12/16 in the base model.
        // Rotating around the block's bottom made the entire head orbit outside
        // the machine instead of spinning on its fixed vertical shaft.
        final double pivotY = 12.0D / 16.0D;
        poseStack.translate(0.5D, pivotY, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        poseStack.translate(-0.5D, -pivotY, -0.5D);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                ROTOR_MODEL, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                poseStack, buffers, sprinkler.getLevel(), 0
        );
        poseStack.popPose();
    }
}
