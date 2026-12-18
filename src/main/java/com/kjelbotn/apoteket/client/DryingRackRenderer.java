package com.kjelbotn.apoteket.client;

import com.kjelbotn.apoteket.block.DryingRackBlockEntity;
import com.kjelbotn.apoteket.util.LaboratoryMath;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class DryingRackRenderer implements BlockEntityRenderer<DryingRackBlockEntity> {
    public DryingRackRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(DryingRackBlockEntity rack, float partialTick, PoseStack poseStack,
                      MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (rack.getLevel() == null) return;

        long tick = rack.getLevel().getGameTime();
        boolean firstFrameOfTick = partialTick < 0.12F;

        for (int slot = 0; slot < DryingRackBlockEntity.SLOT_COUNT; slot++) {
            ItemStack item = rack.getVisualItem(slot);
            if (item.isEmpty()) continue;

            float progress = rack.getProgress(slot) / (float) DryingRackBlockEntity.DRYING_TICKS;
            double x = 0.20 + slot * 0.20;
            double y = 0.33;
            double z = 0.50;

            poseStack.pushPose();
            double animationTime = tick + partialTick;
            double gentleBob = Math.sin(animationTime * 0.075D + slot * 1.7D) * 0.006D;
            float gentleSway = (float) Math.sin(animationTime * 0.045D + slot * 1.3D) * 1.5F;
            poseStack.translate(x, y + gentleBob, z);
            poseStack.mulPose(Axis.ZP.rotationDegrees(gentleSway));
            float scale = LaboratoryMath.dryingItemScale(progress);
            poseStack.scale(scale, scale, scale);
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    item, ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY,
                    poseStack, buffers, rack.getLevel(), slot
            );
            poseStack.popPose();

            // Emit each effect once per game tick, not once per rendered frame.
            if (!rack.getLevel().isClientSide || !firstFrameOfTick || (tick + slot * 3L) % 12L != 0L) {
                continue;
            }

            if (progress < 0.34F) {
                // Fresh harvest still carries visible droplets.
                rack.getLevel().addParticle(ParticleTypes.DRIPPING_WATER,
                        rack.getBlockPos().getX() + x,
                        rack.getBlockPos().getY() + y - 0.08,
                        rack.getBlockPos().getZ() + z,
                        0.0, -0.025, 0.0);
            } else if (progress < 0.82F) {
                // Mid-cycle moisture vapour fades as the item approaches its dry state.
                rack.getLevel().addParticle(ParticleTypes.CLOUD,
                        rack.getBlockPos().getX() + x,
                        rack.getBlockPos().getY() + y + 0.10,
                        rack.getBlockPos().getZ() + z,
                        0.0, 0.006, 0.0);
            }
        }
    }
}
