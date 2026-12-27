package com.mrgwert.carryonwheee.client;

import com.mrgwert.carryonwheee.config.WheeeConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Minimal five-segment charge indicator rendered immediately above the XP bar. */
@Mod.EventBusSubscriber(modid = "carryon_wheee", value = Dist.CLIENT)
public final class ChargeHudRenderer {
    private static final int EMPTY = 0xAA252525;
    private static final int[] SEGMENT_COLORS = {
            0xFF42C66B,
            0xFF42C66B,
            0xFFE5C443,
            0xFFE5C443,
            0xFFE85B4F
    };

    private ChargeHudRenderer() {
    }

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().equals(VanillaGuiOverlay.EXPERIENCE_BAR.type())
                || !WheeeConfig.SHOW_CHARGE_INDICATOR.get()
                || !ClientChargeInput.isCharging()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }

        int segments = WheeeConfig.INDICATOR_SEGMENTS.get();
        int segmentWidth = 7;
        int segmentHeight = 4;
        int gap = 2;
        int totalWidth = segments * segmentWidth + (segments - 1) * gap;
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int x = screenWidth / 2 - totalWidth / 2;
        int y = screenHeight - 29 - WheeeConfig.INDICATOR_OFFSET.get() - segmentHeight;
        float progress = ClientChargeInput.getChargeProgress();

        PoseStack poseStack = event.getPoseStack();
        for (int i = 0; i < segments; i++) {
            int left = x + i * (segmentWidth + gap);
            GuiComponent.fill(poseStack, left, y, left + segmentWidth, y + segmentHeight, EMPTY);

            float segmentProgress = Math.max(0.0F,
                    Math.min(1.0F, progress * segments - i));
            int fillWidth = Math.round(segmentWidth * segmentProgress);
            if (fillWidth > 0) {
                int color = SEGMENT_COLORS[Math.min(
                        SEGMENT_COLORS.length - 1,
                        (int) ((long) i * SEGMENT_COLORS.length / Math.max(1, segments))
                )];
                GuiComponent.fill(poseStack, left, y, left + fillWidth, y + segmentHeight, color);
            }
        }
    }
}
