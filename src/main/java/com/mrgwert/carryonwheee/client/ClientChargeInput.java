package com.mrgwert.carryonwheee.client;

import com.mrgwert.carryonwheee.compat.CarryOnAccess;
import com.mrgwert.carryonwheee.config.WheeeConfig;
import com.mrgwert.carryonwheee.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Detects left-click charging and forwards limited airborne steering input. */
@Mod.EventBusSubscriber(modid = "carryon_wheee", value = Dist.CLIENT)
public final class ClientChargeInput {
    private static boolean wasCharging;
    private static int chargeTicks;

    private ClientChargeInput() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            wasCharging = false;
            chargeTicks = 0;
            return;
        }

        boolean carryingLaunchable =
                CarryOnAccess.isCarrying(minecraft.player, "ENTITY")
                        || CarryOnAccess.isCarrying(minecraft.player, "PLAYER");
        boolean attackDown = minecraft.options.keyAttack.isDown() && carryingLaunchable;

        if (attackDown && !wasCharging) {
            chargeTicks = 0;
            NetworkHandler.sendStart();
        } else if (!attackDown && wasCharging) {
            NetworkHandler.sendRelease();
            chargeTicks = 0;
        }

        if (attackDown) {
            chargeTicks++;
        }
        wasCharging = attackDown;

        // Only send input while airborne. The server ignores packets unless
        // this player is currently marked as launched by Carry On: Wheee!.
        if (!minecraft.player.isOnGround() && !minecraft.player.isFallFlying()) {
            float strafe = (minecraft.options.keyRight.isDown() ? 1.0F : 0.0F)
                    - (minecraft.options.keyLeft.isDown() ? 1.0F : 0.0F);
            float forward = (minecraft.options.keyUp.isDown() ? 1.0F : 0.0F)
                    - (minecraft.options.keyDown.isDown() ? 1.0F : 0.0F);
            if (strafe != 0.0F || forward != 0.0F) {
                NetworkHandler.sendSteering(strafe, forward);
            }
        }
    }

    public static boolean isCharging() {
        return wasCharging;
    }

    public static float getChargeProgress() {
        float totalTicks = (float) Math.max(1.0D, WheeeConfig.CHARGE_TIME.get() * 20.0D);
        return Math.min(1.0F, chargeTicks / totalTicks);
    }
}
