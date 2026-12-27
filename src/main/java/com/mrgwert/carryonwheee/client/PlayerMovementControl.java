package com.mrgwert.carryonwheee.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Reduces local airborne movement input to the configured fraction while launched. */
@Mod.EventBusSubscriber(modid = "carryon_wheee", value = Dist.CLIENT)
public final class PlayerMovementControl {
    private PlayerMovementControl() {
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null
                || event.getEntity() != minecraft.player
                || !ClientPlayerFlightState.isLaunched()) {
            return;
        }

        if (minecraft.player.isFallFlying() && ClientPlayerFlightState.isElytraAllowed()) {
            return;
        }

        float control = ClientPlayerFlightState.getAirControl();
        Input input = event.getInput();
        input.forwardImpulse *= control;
        input.leftImpulse *= control;
    }
}
