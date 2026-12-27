package com.mrgwert.carryonwheee.mob;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Clears the no-relaunch marker once the mob has landed or settled in water. */
@Mod.EventBusSubscriber(modid = "carryon_wheee")
public final class MobFlightState {
    private static final String LAUNCHED_TAG = "carryon_wheee_launched";
    private static final String LAUNCHED_AT_TAG = "carryon_wheee_launched_at";
    private static final long MAX_MARKER_TICKS = 1200L;

    private MobFlightState() {
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level.isClientSide || !entity.getPersistentData().getBoolean(LAUNCHED_TAG)) {
            return;
        }

        long launchedAt = entity.getPersistentData().getLong(LAUNCHED_AT_TAG);
        long age = entity.level.getGameTime() - launchedAt;

        if (entity.onGround() || entity.isInWater() || age > MAX_MARKER_TICKS) {
            entity.getPersistentData().remove(LAUNCHED_TAG);
            entity.getPersistentData().remove(LAUNCHED_AT_TAG);
        }
    }
}
