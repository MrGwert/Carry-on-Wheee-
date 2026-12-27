package com.mrgwert.carryonwheee.player;

import com.mrgwert.carryonwheee.config.WheeeConfig;
import com.mrgwert.carryonwheee.network.NetworkHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-side lifetime management for the launched-player state. */
@Mod.EventBusSubscriber(modid = "carryon_wheee")
public final class PlayerFlightControl {
    private static final String LAUNCHED_TAG = "carryon_wheee_player_launched";
    private static final String LAUNCHED_AT_TAG = "carryon_wheee_player_launched_at";
    private static final long MAX_MARKER_TICKS = 1200L;

    private PlayerFlightControl() {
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

        if (player.isFallFlying() && !WheeeConfig.ALLOW_ELYTRA_WHILE_FLYING.get()) {
            player.stopFallFlying();
        }

        long age = player.getLevel().getGameTime()
                - player.getPersistentData().getLong(LAUNCHED_AT_TAG);
        if (player.isPassenger() || player.isOnGround() || player.isInWater() || age > MAX_MARKER_TICKS) {
            player.getPersistentData().remove(LAUNCHED_TAG);
            player.getPersistentData().remove(LAUNCHED_AT_TAG);
            NetworkHandler.sendPlayerFlightState(player, false);
        }
    }
}
