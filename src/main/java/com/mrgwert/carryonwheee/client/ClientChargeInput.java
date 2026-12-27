package com.mrgwert.carryonwheee.client;

import com.mrgwert.carryonwheee.compat.CarryOnAccess;
import com.mrgwert.carryonwheee.config.WheeeConfig;
import com.mrgwert.carryonwheee.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Detects left-click charging while Carry On holds an entity or a player. */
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
            ClientPlayerFlightState.setState(false, 0.0F, false);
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

    }

    public static boolean isCharging() {
        return wasCharging;
    }

    public static float getChargeProgress() {
        float totalTicks = (float) Math.max(1.0D, WheeeConfig.CHARGE_TIME.get() * 20.0D);
        return Math.min(1.0F, chargeTicks / totalTicks);
    }
}
