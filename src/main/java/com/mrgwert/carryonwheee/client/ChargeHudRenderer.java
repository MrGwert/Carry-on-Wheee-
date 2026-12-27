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

/**
 * Five horizontal charge lines forming a triangle.
 * Each line starts at the same left edge and grows by 10 pixels.
 */
@Mod.EventBusSubscriber(modid = "carryon_wheee", value = Dist.CLIENT)
public final class ChargeHudRenderer {
    private static final int EMPTY = 0xAA252525;
    private static final int LINE_COUNT = 5;
    private static final int FIRST_LINE_WIDTH = 7;
    private static final int LINE_WIDTH_STEP = 10;
    private static final int[] LINE_COLORS = {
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

        int maxLineWidth = FIRST_LINE_WIDTH + (LINE_COUNT - 1) * LINE_WIDTH_STEP;
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int x = screenWidth / 2 - maxLineWidth / 2;
        // Keep the previously approved vertical placement unchanged.
        int y = screenHeight - 29 - WheeeConfig.INDICATOR_OFFSET.get() - 4 - 5;
        float progress = ClientChargeInput.getChargeProgress();

        PoseStack poseStack = event.getPoseStack();
        for (int i = 0; i < LINE_COUNT; i++) {
            int lineWidth = FIRST_LINE_WIDTH + i * LINE_WIDTH_STEP;
            int lineY = y + i;

            GuiComponent.fill(poseStack, x, lineY, x + lineWidth, lineY + 1, EMPTY);

            float lineProgress = Math.max(0.0F,
                    Math.min(1.0F, progress * LINE_COUNT - i));
            int fillWidth = Math.round(lineWidth * lineProgress);
            if (fillWidth > 0) {
                GuiComponent.fill(poseStack, x, lineY, x + fillWidth, lineY + 1, LINE_COLORS[i]);
            }
        }
    }
}
