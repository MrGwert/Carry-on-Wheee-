package com.mrgwert.carryonwheee.mob;

import com.mrgwert.carryonwheee.compat.CarryOnAccess;
import com.mrgwert.carryonwheee.config.WheeeConfig;
import com.mrgwert.carryonwheee.network.WheeeChargeEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Independent mob-launch implementation for the feature/mob-launch branch.
 * All charge timing and launch decisions are performed on the logical server.
 */
@Mod.EventBusSubscriber(modid = "carryon_wheee")
public final class MobLaunchHandler {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<UUID, Integer> CHARGE_START_TICK = new ConcurrentHashMap<>();
    private static final String LAUNCHED_TAG = "carryon_wheee_launched";
    private static final String LAUNCHED_AT_TAG = "carryon_wheee_launched_at";
    private static final String PREVIOUS_NO_AI_TAG = "carryon_wheee_previous_no_ai";
    public static final String CHARGE_PROGRESS_TAG = "carryon_wheee_charge_progress";

    private MobLaunchHandler() {
    }

    @SubscribeEvent
    public static void onCharge(WheeeChargeEvent event) {
        ServerPlayer player = event.getPlayer();

        if (event.getAction() == WheeeChargeEvent.Action.START) {
            startCharge(player);
        } else {
            releaseCharge(player);
        }
    }

    @SubscribeEvent
    public static void onCarrierLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        CHARGE_START_TICK.remove(event.getEntity().getUUID());
    }

    private static void startCharge(ServerPlayer player) {
        if (!WheeeConfig.ALLOW_MOB_LAUNCH.get()
                || !CarryOnAccess.isCarrying(player, "ENTITY")) {
            return;
        }

        Entity carried = CarryOnAccess.getCarriedEntity(player);
        if (!(carried instanceof LivingEntity living) || !living.isAlive() || isBlacklisted(living)) {
            return;
        }

        // Do not allow repeated START packets to reset a charge already in progress.
        CHARGE_START_TICK.putIfAbsent(player.getUUID(), player.tickCount);
    }

    private static void releaseCharge(ServerPlayer player) {
        Integer startedAt = CHARGE_START_TICK.remove(player.getUUID());
        if (startedAt == null || !WheeeConfig.ALLOW_MOB_LAUNCH.get()
                || !CarryOnAccess.isCarrying(player, "ENTITY")) {
            return;
        }

        int chargeTicks = Math.max(0, player.tickCount - startedAt);
        double minChargeTicks = WheeeConfig.MIN_CHARGE_TIME.get() * 20.0D;
        if (chargeTicks < minChargeTicks) {
            return;
        }

        Entity carried = CarryOnAccess.getCarriedEntity(player);
        if (!(carried instanceof LivingEntity living) || !living.isAlive() || isBlacklisted(living)) {
            return;
        }

        double chargeTimeTicks = Math.max(minChargeTicks + 1.0D, WheeeConfig.CHARGE_TIME.get() * 20.0D);
        double progress = Math.max(0.0D,
                Math.min(1.0D, (chargeTicks - minChargeTicks) / (chargeTimeTicks - minChargeTicks)));
        double minSpeed = WheeeConfig.MIN_LAUNCH_SPEED.get();
        double maxSpeed = Math.max(minSpeed, WheeeConfig.MAX_LAUNCH_SPEED.get());
        double blocksPerSecond = minSpeed + (maxSpeed - minSpeed) * progress;

        launch(player, living, blocksPerSecond / 20.0D, progress);
    }

    private static boolean launch(ServerPlayer player, LivingEntity entity, double blocksPerTick, double chargeProgress) {
        // Use the player's full yaw + pitch so looking down/up affects the initial impulse.
        float yaw = player.getYRot() * ((float) Math.PI / 180.0F);
        float pitch = player.getXRot() * ((float) Math.PI / 180.0F);
        Vec3 direction = new Vec3(
                -Mth.sin(yaw) * Mth.cos(pitch),
                -Mth.sin(pitch),
                Mth.cos(yaw) * Mth.cos(pitch)
        ).normalize();
        Vec3 spawnPosition = findSpawnPosition(player, entity, direction);
        if (spawnPosition == null) {
            return false;
        }

        entity.setPos(spawnPosition.x, spawnPosition.y, spawnPosition.z);
        entity.setYRot(player.getYRot());
        entity.setXRot(player.getXRot());
        entity.setOnGround(false);
        entity.fallDistance = 0.0F;
        Vec3 launchVelocity = direction.scale(blocksPerTick);

        // Snapshot the carried entity's original flags, then keep vanilla
        // travel/gravity active for the whole flight. NoAI also suppresses
        // LivingEntity travel in 1.19.2, so it must not be used as an AI pause.
        entity.getPersistentData().putBoolean(
                MobFlightState.PREVIOUS_NO_GRAVITY_TAG, entity.isNoGravity());
        entity.setNoGravity(false);
        entity.setDeltaMovement(Vec3.ZERO);
        entity.getPersistentData().putBoolean(LAUNCHED_TAG, true);
        entity.getPersistentData().putDouble(CHARGE_PROGRESS_TAG, chargeProgress);
        entity.getPersistentData().putLong(LAUNCHED_AT_TAG, player.level.getGameTime());
        if (entity instanceof Mob mob) {
            entity.getPersistentData().putBoolean(PREVIOUS_NO_AI_TAG, mob.isNoAi());
            mob.setNoAi(false);
            mob.getNavigation().stop();
            mob.setTarget(null);
            mob.setAggressive(false);
        }

        // Add the reconstructed entity before clearing Carry On's synchronized NBT.
        if (!player.getLevel().addFreshEntity(entity)) {
            entity.getPersistentData().remove(LAUNCHED_TAG);
            entity.getPersistentData().remove(LAUNCHED_AT_TAG);
            if (entity instanceof Mob mob) {
                mob.setNoAi(entity.getPersistentData().getBoolean(PREVIOUS_NO_AI_TAG));
            }
            entity.setNoGravity(entity.getPersistentData().getBoolean(
                    MobFlightState.PREVIOUS_NO_GRAVITY_TAG));
            entity.getPersistentData().remove(PREVIOUS_NO_AI_TAG);
            entity.getPersistentData().remove(MobFlightState.PREVIOUS_NO_GRAVITY_TAG);
            return false;
        }

        entity.setNoGravity(false);
        entity.setOnGround(false);
        if (entity instanceof Mob mob) {
            mob.setNoAi(false);
            mob.getNavigation().stop();
        }
        entity.setDeltaMovement(launchVelocity);
        entity.hurtMarked = true;

        entity.getPersistentData().putDouble(MobFlightState.LAST_VX_TAG, launchVelocity.x);
        entity.getPersistentData().putDouble(MobFlightState.LAST_VY_TAG, launchVelocity.y);
        entity.getPersistentData().putDouble(MobFlightState.LAST_VZ_TAG, launchVelocity.z);
        entity.getPersistentData().putInt(MobFlightState.STALLED_TICKS_TAG, 0);

        if (!CarryOnAccess.clearCarriedEntity(player)) {
            // The entity is already safely in the world. Log an error rather than
            // silently deleting it; the server operator can inspect the log.
            LOGGER.error("Carry On: Wheee! spawned a launched entity but could not clear Carry On data for {}",
                    player.getGameProfile().getName());
        }

        playLaunchSound(player, entity);
        return true;
    }

    /**
     * Finds a free point in front of the carrier. If a wall is immediately in
     * front, the mob stays carried instead of being created inside a block.
     */
    private static Vec3 findSpawnPosition(ServerPlayer player, Entity entity, Vec3 direction) {
        double forward = Math.max(0.65D, player.getBbWidth() * 0.5D + entity.getBbWidth() * 0.5D + 0.15D);
        double startY = player.getY() + player.getEyeHeight() - entity.getBbHeight() * 0.5D;

        for (double distance = forward + 1.0D; distance >= 0.35D; distance -= 0.1D) {
            Vec3 candidate = new Vec3(
                    player.getX() + direction.x * distance,
                    startY + direction.y * distance,
                    player.getZ() + direction.z * distance
            );
            AABB box = entity.getBoundingBox().move(
                    candidate.x - entity.getX(),
                    candidate.y - entity.getY(),
                    candidate.z - entity.getZ()
            );
            if (player.getLevel().noCollision(entity, box)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean isBlacklisted(LivingEntity entity) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (id == null) {
            return true;
        }

        List<? extends String> blacklist = WheeeConfig.ENTITY_BLACKLIST.get();
        return blacklist.contains(id.toString());
    }

    private static void playLaunchSound(ServerPlayer player, Entity entity) {
        if (!WheeeConfig.ENABLE_LAUNCH_SOUND.get()) {
            return;
        }

        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(
                new ResourceLocation("minecraft", "entity.item.pickup")
        );
        if (sound != null) {
            player.getLevel().playSound(
                    null,
                    entity.blockPosition(),
                    sound,
                    SoundSource.PLAYERS,
                    0.25F,
                    1.0F
            );
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void preventPickupWhileLaunched(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide) {
            return;
        }

        Entity target = event.getTarget();
        if (!target.getPersistentData().getBoolean(LAUNCHED_TAG)) {
            return;
        }

        if (WheeeConfig.PREVENT_RELAUNCH.get()) {
            event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            event.setCanceled(true);
            return;
        }

        if (target instanceof LivingEntity living) {
            MobFlightState.finishFlight(living);
        } else {
            target.getPersistentData().remove(LAUNCHED_TAG);
            target.getPersistentData().remove(LAUNCHED_AT_TAG);
            target.getPersistentData().remove(PREVIOUS_NO_AI_TAG);
            target.getPersistentData().remove(MobFlightState.PREVIOUS_NO_GRAVITY_TAG);
        }

    }
}
