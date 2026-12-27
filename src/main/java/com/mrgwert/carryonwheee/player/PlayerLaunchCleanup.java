package com.mrgwert.carryonwheee.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Removes a pending charge if its carrier disconnects. */
@Mod.EventBusSubscriber(modid = "carryon_wheee")
public final class PlayerLaunchCleanup {
    private PlayerLaunchCleanup() {
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerLaunchHandler.clearCharge(player.getUUID());
        }
    }
}
