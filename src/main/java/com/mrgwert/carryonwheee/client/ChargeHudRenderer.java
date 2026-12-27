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

/** Five stepped vertical charge bars with client-configurable position and dimensions. */
@Mod.EventBusSubscriber(modid = "carryon_wheee", value = Dist.CLIENT)
public final class ChargeHudRenderer {
    private static final int MAX_BAR_COUNT = 5;
    private static final int BASE_BAR_WIDTH = 16;
    private static final int BASE_BAR_GAP = 5;
    private static final int BASE_TOTAL_WIDTH =
            MAX_BAR_COUNT * BASE_BAR_WIDTH + (MAX_BAR_COUNT - 1) * BASE_BAR_GAP;
    private static final int[] BAR_HEIGHTS = {10, 17, 26, 34, 42};
    private static final int[] BAR_COLORS = {
            0xFF42C66B, 0xFF42C66B, 0xFF42C66B, 0xFFE5C443, 0xFFE85B4F
    };
    private static final int EMPTY = 0xAA252525;
    private static final int BASE_HEIGHT = BAR_HEIGHTS[MAX_BAR_COUNT - 1];

    private ChargeHudRenderer() {}

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().equals(VanillaGuiOverlay.EXPERIENCE_BAR.type())
                || !WheeeConfig.CHARGE_INDICATOR_ENABLED.get()
                || !ClientChargeInput.isCharging()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }

        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();

        // Position is configurable in GUI-scaled pixels. X is relative to centre;
        // Y is the distance upward from the bottom edge.
        float centerX = screenWidth / 2.0F + WheeeConfig.CHARGE_INDICATOR_X_OFFSET.get();
        float centerY = screenHeight - WheeeConfig.CHARGE_INDICATOR_Y_OFFSET_FROM_BOTTOM.get();
        float scaleX = WheeeConfig.CHARGE_INDICATOR_WIDTH.get() / (float) BASE_TOTAL_WIDTH;
        float scaleY = WheeeConfig.CHARGE_INDICATOR_HEIGHT.get() / (float) BASE_HEIGHT;

        int barCount = Math.max(1, Math.min(MAX_BAR_COUNT, WheeeConfig.CHARGE_INDICATOR_SEGMENTS.get()));
        int totalWidth = barCount * BASE_BAR_WIDTH + (barCount - 1) * BASE_BAR_GAP;
        float progress = ClientChargeInput.getChargeProgress();

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(centerX, centerY, 0.0D);
        pose.scale(scaleX, scaleY, 1.0F);

        int left = -totalWidth / 2;
        int localBaseline = BASE_HEIGHT / 2;
        for (int i = 0; i < barCount; i++) {
            int barX = left + i * (BASE_BAR_WIDTH + BASE_BAR_GAP);
            int barY = localBaseline - BAR_HEIGHTS[i];
            GuiComponent.fill(pose, barX, barY,
                    barX + BASE_BAR_WIDTH, localBaseline, EMPTY);

            float barProgress = Math.max(0.0F, Math.min(1.0F, progress * barCount - i));
            int filledHeight = Math.round(BAR_HEIGHTS[i] * barProgress);
            if (filledHeight > 0) {
                GuiComponent.fill(pose, barX, localBaseline - filledHeight,
                        barX + BASE_BAR_WIDTH, localBaseline, BAR_COLORS[i]);
            }
        }
        pose.popPose();
    }
}
