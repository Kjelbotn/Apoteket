package com.kjelbotn.apoteket.client;

import com.kjelbotn.apoteket.block.VentilationBlock;
import com.kjelbotn.apoteket.block.VentilationBlockEntity;
import com.kjelbotn.apoteket.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;
import com.kjelbotn.apoteket.util.LaboratoryMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Smooth, client-side fan animation. The rotor only spins while the ventilation
 * unit is switched on; partial ticks keep it fluid between game ticks.
 */
public final class VentilationRenderer implements BlockEntityRenderer<VentilationBlockEntity> {
    private static final ItemStack ROTOR_MODEL = new ItemStack(ModItems.VENTILATION_ROTOR.get());

    public VentilationRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(VentilationBlockEntity fan, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (fan.getLevel() == null || !fan.getBlockState().getValue(VentilationBlock.ACTIVE)) return;

        long gameTime = fan.getLevel().getGameTime();
        float angle = LaboratoryMath.ventilationRotationDegrees(gameTime, partialTick);

        poseStack.pushPose();
        // The fan rotor sits on the north-facing front panel of the casing.
        Direction facing = fan.getBlockState().getValue(VentilationBlock.FACING);
        float facingAngle = switch (facing) {
            case EAST -> 90.0F;
            case SOUTH -> 180.0F;
            case WEST -> 270.0F;
            default -> 0.0F;
        };

        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingAngle));
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        // Keep the rotor hub four model units inside the front opening. The
        // rear shaft (z=5..7 in the rotor model) then remains inside the casing
        // instead of protruding through its front face.
        poseStack.translate(0.0D, 0.0D, -0.25D);
        poseStack.translate(-0.5D, -0.5D, -0.5D);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                ROTOR_MODEL, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                poseStack, buffers, fan.getLevel(), 0
        );
        poseStack.popPose();
    }
}
