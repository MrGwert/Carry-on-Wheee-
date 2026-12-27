package com.mrgwert.carryonwheee.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.mrgwert.carryonwheee.compat.CarryOnAccess;
import com.mrgwert.carryonwheee.config.WheeeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.Deque;

/** Applies a subtle charge-dependent sway to Carry On's first-person carried mob. */
@Mod.EventBusSubscriber(modid = "carryon_wheee", value = Dist.CLIENT)
public final class ChargeSwayHandler {
    private static final ThreadLocal<Deque<PoseStack>> PUSHED_POSES =
            ThreadLocal.withInitial(ArrayDeque::new);

    private ChargeSwayHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void pushSway(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null
                || !WheeeConfig.ENABLE_ENTITY_SWAY.get()
                || !ClientChargeInput.isCharging()
                || !CarryOnAccess.isCarrying(minecraft.player, "ENTITY")) {
            return;
        }

        float progress = ClientChargeInput.getChargeProgress();
        float strength = WheeeConfig.ENTITY_SWAY_STRENGTH.get().floatValue();
        // Increase oscillation frequency continuously with charge: slow at first, brisk at full charge.\n        float frequency = 0.45F + 2.4F * progress;\n        float phase = (minecraft.gui.getGuiTicks() + event.getPartialTick()) * frequency;
        float roll = Mth.sin(phase) * 2.5F * progress * strength;
        float pitch = Mth.sin(phase * 0.73F) * 0.8F * progress * strength;
        float bob = (1.0F - Mth.cos(phase * 1.15F)) * 0.006F * progress * strength;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0.0D, bob, 0.0D);
        pose.mulPose(Vector3f.ZP.rotationDegrees(roll));
        pose.mulPose(Vector3f.XP.rotationDegrees(pitch));
        PUSHED_POSES.get().push(pose);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void popSway(RenderHandEvent event) {
        Deque<PoseStack> stack = PUSHED_POSES.get();
        if (!stack.isEmpty() && stack.peek() == event.getPoseStack()) {
            stack.pop().popPose();
        }
        if (stack.isEmpty()) {
            PUSHED_POSES.remove();
        }
    }
}
