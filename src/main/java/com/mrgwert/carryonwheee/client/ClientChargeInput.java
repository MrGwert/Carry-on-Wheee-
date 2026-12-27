package com.mrgwert.carryonwheee.client;

import com.mrgwert.carryonwheee.compat.CarryOnAccess;
import com.mrgwert.carryonwheee.config.WheeeConfig;
import com.mrgwert.carryonwheee.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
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

        boolean attackDown = minecraft.options.keyAttack.isDown() && isCarryingLaunchable(minecraft);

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

    /**
     * Prevents Minecraft's normal left-click attack/mining action while the
     * player is using that same button to charge a carried entity.
     */
    @SubscribeEvent
    public static void preventBlockBreakingWhileCarrying(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || !isCarryingLaunchable(minecraft)) {
            return;
        }

        event.setSwingHand(false);
        event.setCanceled(true);
    }

    private static boolean isCarryingLaunchable(Minecraft minecraft) {
        return CarryOnAccess.isCarrying(minecraft.player, "ENTITY")
                || CarryOnAccess.isCarrying(minecraft.player, "PLAYER");
    }

    public static boolean isCharging() {
        return wasCharging;
    }

    public static float getChargeProgress() {
        float totalTicks = (float) Math.max(1.0D, WheeeConfig.CHARGE_TIME.get() * 20.0D);
        return Math.min(1.0F, chargeTicks / totalTicks);
    }
}
