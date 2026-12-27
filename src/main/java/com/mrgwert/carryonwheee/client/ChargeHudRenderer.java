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

/** Five bottom-aligned vertical charge bars, matching the stepped reference icon. */
@Mod.EventBusSubscriber(modid = "carryon_wheee", value = Dist.CLIENT)
public final class ChargeHudRenderer {
    private static final int BAR_COUNT = 5;
    private static final int BAR_WIDTH = 16;
    private static final int BAR_GAP = 5;
    private static final int[] BAR_HEIGHTS = {10, 17, 26, 34, 42};
    private static final int[] BAR_COLORS = {
            0xFF42C66B,
            0xFF42C66B,
            0xFF42C66B,
            0xFFE5C443,
            0xFFE85B4F
    };
    private static final int EMPTY = 0xAA252525;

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

        int totalWidth = BAR_COUNT * BAR_WIDTH + (BAR_COUNT - 1) * BAR_GAP;
        int maxHeight = BAR_HEIGHTS[BAR_COUNT - 1];
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int x = screenWidth / 2 - totalWidth / 2;
        // Preserve the approved indicator height/offset; align every bar to one baseline.
        int baseline = screenHeight - 29 - WheeeConfig.INDICATOR_OFFSET.get() - 4;
        float progress = ClientChargeInput.getChargeProgress();

        PoseStack poseStack = event.getPoseStack();
        for (int i = 0; i < BAR_COUNT; i++) {
            int barX = x + i * (BAR_WIDTH + BAR_GAP);
            int barY = baseline - BAR_HEIGHTS[i];
            GuiComponent.fill(poseStack, barX, barY, barX + BAR_WIDTH,
                    baseline, EMPTY);

            float barProgress = Math.max(0.0F, Math.min(1.0F, progress * BAR_COUNT - i));
            int filledHeight = Math.round(BAR_HEIGHTS[i] * barProgress);
            if (filledHeight > 0) {
                GuiComponent.fill(poseStack, barX, baseline - filledHeight,
                        barX + BAR_WIDTH, baseline, BAR_COLORS[i]);
            }
        }
    }
}
