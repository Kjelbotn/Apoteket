package com.kjelbotn.apoteket.client;

import com.kjelbotn.apoteket.Apoteket;
import com.kjelbotn.apoteket.registry.ModEffects;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * Applies subtle client-side colour treatments while signature effects are active.
 * Only the strongest active treatment is drawn to avoid stacking opaque overlays.
 */
@EventBusSubscriber(modid = Apoteket.MOD_ID, value = Dist.CLIENT)
public final class ClientVisualEffects {
    private ClientVisualEffects() {}

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        // Do not tint menus, loading screens, or the title screen.
        if (player == null || minecraft.level == null || minecraft.screen != null) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        long time = Util.getMillis();

        if (player.hasEffect(ModEffects.HEAVY_VEIL.get())) {
            // Deep violet shadow, with a slow breathing pulse.
            float pulse = wave(time, 2400L);
            fill(graphics, width, height, 0x34251D35 + (int) (pulse * 0x08000000L));
            fillEdges(graphics, width, height, 0x3020182A);
        } else if (player.hasEffect(ModEffects.PRISMATIC_DRIFT.get())) {
            // Slowly drifting hue instead of a harsh flashing/strobe effect.
            float phase = (time % 9000L) / 9000.0F;
            int red = (int) (120 + 75 * Math.sin(phase * Math.PI * 2.0));
            int green = (int) (105 + 80 * Math.sin((phase + 0.33F) * Math.PI * 2.0));
            int blue = (int) (145 + 75 * Math.sin((phase + 0.66F) * Math.PI * 2.0));
            fill(graphics, width, height, argb(34, red, green, blue));
            fillEdges(graphics, width, height, 0x181A0E24);
        } else if (player.hasEffect(ModEffects.DREAMWEIGHT.get())) {
            fill(graphics, width, height, 0x30233355);
            fillEdges(graphics, width, height, 0x20202A48);
        } else if (player.hasEffect(ModEffects.VERDANT_WARD.get())) {
            // Signature hasj effect: a clear but translucent emerald-green cast.
            fill(graphics, width, height, 0x30368A43);
            fillEdges(graphics, width, height, 0x18305220);
        } else if (player.hasEffect(ModEffects.OVERDRIVE.get())) {
            float pulse = wave(time, 1000L);
            fill(graphics, width, height, argb(18 + (int) (pulse * 12), 224, 72, 34));
            fillEdges(graphics, width, height, 0x22A52F1B);
        } else if (player.hasEffect(ModEffects.EUPHORIA.get())) {
            float pulse = wave(time, 3200L);
            fill(graphics, width, height, argb(14 + (int) (pulse * 8), 210, 82, 150));
        } else if (player.hasEffect(ModEffects.KHAT_FOCUS.get())) {
            fill(graphics, width, height, 0x1C9A873A);
        } else if (player.hasEffect(ModEffects.MELLOW_DRIFT.get())) {
            fill(graphics, width, height, 0x1C527B45);
        }
    }

    private static void fill(GuiGraphics graphics, int width, int height, int color) {
        graphics.fill(0, 0, width, height, color);
    }

    private static void fillEdges(GuiGraphics graphics, int width, int height, int color) {
        int edgeX = Math.max(18, width / 16);
        int edgeY = Math.max(14, height / 14);
        graphics.fill(0, 0, width, edgeY, color);
        graphics.fill(0, height - edgeY, width, height, color);
        graphics.fill(0, edgeY, edgeX, height - edgeY, color);
        graphics.fill(width - edgeX, edgeY, width, height - edgeY, color);
    }

    private static int argb(int alpha, int red, int green, int blue) {
        return (clamp(alpha) << 24) | (clamp(red) << 16) | (clamp(green) << 8) | clamp(blue);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static float wave(long time, long period) {
        return (float) (0.5 + 0.5 * Math.sin((time % period) / (double) period * Math.PI * 2.0));
    }
}
