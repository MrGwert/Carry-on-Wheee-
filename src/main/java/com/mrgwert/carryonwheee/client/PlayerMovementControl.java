package com.mrgwert.carryonwheee.client;

import com.mrgwert.carryonwheee.config.WheeeConfig;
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

        if (minecraft.player.isFallFlying() && WheeeConfig.ALLOW_ELYTRA_WHILE_FLYING.get()) {
            return;
        }

        float control = (float) Math.max(0.0D,
                Math.min(1.0D, WheeeConfig.PLAYER_AIR_CONTROL.get()));
        Input input = event.getInput();
        input.forwardImpulse *= control;
        input.leftImpulse *= control;
    }
}
