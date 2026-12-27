package com.mrgwert.carryonwheee.player;

import com.mrgwert.carryonwheee.config.WheeeConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Applies limited steering and clears the no-relaunch marker after landing. */
@Mod.EventBusSubscriber(modid = "carryon_wheee")
public final class PlayerFlightControl {
    private static final String LAUNCHED_TAG = "carryon_wheee_player_launched";
    private static final String LAUNCHED_AT_TAG = "carryon_wheee_player_launched_at";
    private static final long MAX_MARKER_TICKS = 1200L;

    private PlayerFlightControl() {
    }

    @SubscribeEvent
    public static void onSteering(PlayerSteeringEvent event) {
        ServerPlayer player = event.getPlayer();
        if (!player.getPersistentData().getBoolean(LAUNCHED_TAG)) {
            return;
        }

        if (player.isFallFlying()) {
            if (!WheeeConfig.ALLOW_ELYTRA_WHILE_FLYING.get()) {
                player.stopFallFlying();
            }
            return;
        }

        double control = 0.02D * WheeeConfig.PLAYER_AIR_CONTROL.get();
        if (control <= 0.0D) {
            return;
        }

        Vec3 input = new Vec3(event.getStrafe(), 0.0D, event.getForward())
                .yRot(-player.getYRot() * Mth.DEG_TO_RAD);
        if (input.lengthSqr() > 1.0D) {
            input = input.normalize();
        }
        if (input.lengthSqr() < 1.0E-6D) {
            return;
        }

        Vec3 velocity = player.getDeltaMovement();
        player.setDeltaMovement(
                velocity.x + input.x * control,
                velocity.y,
                velocity.z + input.z * control
        );
        player.hurtMarked = true;
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(player));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }

        if (!player.getPersistentData().getBoolean(LAUNCHED_TAG)) {
            return;
        }

        long age = player.serverLevel().getGameTime()
                - player.getPersistentData().getLong(LAUNCHED_AT_TAG);
        if (player.onGround() || player.isInWater() || age > MAX_MARKER_TICKS) {
            player.getPersistentData().remove(LAUNCHED_TAG);
            player.getPersistentData().remove(LAUNCHED_AT_TAG);
        }
    }
}
