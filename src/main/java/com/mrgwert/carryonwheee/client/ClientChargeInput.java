package com.mrgwert.carryonwheee.client;

import com.mrgwert.carryonwheee.compat.CarryOnAccess;
import com.mrgwert.carryonwheee.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Detects a left-mouse hold only while Carry On holds an entity or a player. */
@Mod.EventBusSubscriber(modid = "carryon_wheee", value = Dist.CLIENT)
public final class ClientChargeInput {
    private static boolean wasCharging;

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
            return;
        }

        boolean carryingLaunchable =
                CarryOnAccess.isCarrying(minecraft.player, "ENTITY")
                        || CarryOnAccess.isCarrying(minecraft.player, "PLAYER");
        boolean attackDown = minecraft.options.keyAttack.isDown() && carryingLaunchable;

        if (attackDown && !wasCharging) {
            NetworkHandler.sendStart();
        } else if (!attackDown && wasCharging) {
            NetworkHandler.sendRelease();
        }

        wasCharging = attackDown;
    }
}
