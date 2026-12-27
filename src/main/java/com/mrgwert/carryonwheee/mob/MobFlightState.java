package com.mrgwert.carryonwheee.mob;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Restores mob AI and clears the relaunch marker after flight has ended. */
@Mod.EventBusSubscriber(modid = "carryon_wheee")
public final class MobFlightState {
    private static final String LAUNCHED_TAG = "carryon_wheee_launched";
    private static final String LAUNCHED_AT_TAG = "carryon_wheee_launched_at";
    private static final String PREVIOUS_NO_AI_TAG = "carryon_wheee_previous_no_ai";
    private static final long MAX_MARKER_TICKS = 1200L;

    private MobFlightState() {
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level.isClientSide) {
            return;
        }

        CompoundTag data = entity.getPersistentData();
        boolean relaunchLocked = data.getBoolean(LAUNCHED_TAG);
        boolean aiPaused = data.contains(PREVIOUS_NO_AI_TAG);
        if (!relaunchLocked && !aiPaused) {
            return;
        }

        long age = entity.level.getGameTime() - data.getLong(LAUNCHED_AT_TAG);
        if (entity.isOnGround() || entity.isInWater() || age > MAX_MARKER_TICKS) {
            if (entity instanceof Mob mob && aiPaused) {
                mob.setNoAi(data.getBoolean(PREVIOUS_NO_AI_TAG));
            }
            data.remove(LAUNCHED_TAG);
            data.remove(LAUNCHED_AT_TAG);
            data.remove(PREVIOUS_NO_AI_TAG);
        }
    }
}
