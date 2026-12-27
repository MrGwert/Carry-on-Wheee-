package com.mrgwert.carryonwheee.mob;

import com.mrgwert.carryonwheee.config.WheeeConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;

/**
 * Tracks thrown mobs on the logical server, applies impact damage and restores
 * the mob's original AI state when its flight ends or becomes stuck.
 */
@Mod.EventBusSubscriber(modid = "carryon_wheee")
public final class MobFlightState {
    private static final String LAUNCHED_TAG = "carryon_wheee_launched";
    private static final String LAUNCHED_AT_TAG = "carryon_wheee_launched_at";
    private static final String PREVIOUS_NO_AI_TAG = "carryon_wheee_previous_no_ai";
    public static final String LAST_VX_TAG = "carryon_wheee_last_vx";
    public static final String LAST_VY_TAG = "carryon_wheee_last_vy";
    public static final String LAST_VZ_TAG = "carryon_wheee_last_vz";
    public static final String STALLED_TICKS_TAG = "carryon_wheee_stalled_ticks";

    private static final long MAX_MARKER_TICKS = 1200L;
    private static final int MAX_STALLED_TICKS = 10;
    private static final double MIN_IMPACT_SPEED = 0.05D;
    private static final double STALLED_SPEED_SQR = 0.0025D;
    private static final double MOB_CONTACT_MARGIN = 0.12D;

    private MobFlightState() {
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level.isClientSide) {
            return;
        }

        CompoundTag data = entity.getPersistentData();
        boolean launched = data.getBoolean(LAUNCHED_TAG);
        boolean aiPaused = data.contains(PREVIOUS_NO_AI_TAG);
        if (!launched && !aiPaused) {
            return;
        }

        long age = entity.level.getGameTime() - data.getLong(LAUNCHED_AT_TAG);
        Vec3 previousMotion = readLastMotion(data, entity.getDeltaMovement());
        double impactSpeed = previousMotion.length();

        if (!entity.isAlive() || age > MAX_MARKER_TICKS) {
            finishFlight(entity, data);
            return;
        }

        if (entity instanceof Mob thrownMob && impactSpeed >= MIN_IMPACT_SPEED) {
            Mob hitMob = findCollidingMob(thrownMob);
            if (hitMob != null) {
                applyMobImpact(thrownMob, hitMob, previousMotion, impactSpeed);
                finishFlight(entity, data);
                return;
            }
        }

        boolean blockImpact = entity.horizontalCollision || entity.verticalCollision || entity.isInWall();
        if (blockImpact) {
            if (impactSpeed >= MIN_IMPACT_SPEED && WheeeConfig.MOB_IMPACT_DAMAGE.get() > 0.0D) {
                entity.hurt(DamageSource.FLY_INTO_WALL,
                        WheeeConfig.MOB_IMPACT_DAMAGE.get().floatValue());
            }
            finishFlight(entity, data);
            return;
        }

        if (entity.isOnGround() || entity.isInWater()) {
            finishFlight(entity, data);
            return;
        }

        Vec3 currentMotion = entity.getDeltaMovement();
        if (currentMotion.lengthSqr() < STALLED_SPEED_SQR) {
            int stalledTicks = data.getInt(STALLED_TICKS_TAG) + 1;
            data.putInt(STALLED_TICKS_TAG, stalledTicks);
            if (stalledTicks >= MAX_STALLED_TICKS) {
                // A mob that has stopped moving in mid-air must not remain
                // permanently locked against Carry On pickup.
                finishFlight(entity, data);
                return;
            }
        } else {
            data.putInt(STALLED_TICKS_TAG, 0);
        }

        data.putDouble(LAST_VX_TAG, currentMotion.x);
        data.putDouble(LAST_VY_TAG, currentMotion.y);
        data.putDouble(LAST_VZ_TAG, currentMotion.z);
    }

    private static Mob findCollidingMob(Mob thrownMob) {
        AABB searchBox = thrownMob.getBoundingBox().inflate(MOB_CONTACT_MARGIN);
        return thrownMob.level.getEntitiesOfClass(
                        Mob.class,
                        searchBox,
                        other -> other != thrownMob && other.isAlive() && other.isPushable()
                ).stream()
                .min(Comparator.comparingDouble(thrownMob::distanceToSqr))
                .orElse(null);
    }

    private static void applyMobImpact(Mob thrownMob, Mob hitMob, Vec3 incomingMotion, double impactSpeed) {
        float damage = WheeeConfig.MOB_IMPACT_DAMAGE.get().floatValue();
        if (damage > 0.0F) {
            hitMob.hurt(DamageSource.mobAttack(thrownMob), damage);
            thrownMob.hurt(DamageSource.mobAttack(hitMob), damage);
        }

        Vec3 away = hitMob.position().subtract(thrownMob.position());
        if (away.lengthSqr() < 1.0E-6D) {
            away = incomingMotion;
        }
        if (away.lengthSqr() < 1.0E-6D) {
            away = new Vec3(1.0D, 0.0D, 0.0D);
        }
        away = away.normalize();

        double knockback = WheeeConfig.MOB_IMPACT_KNOCKBACK.get()
                * Math.max(0.35D, impactSpeed * 2.0D);
        Vec3 targetImpulse = away.scale(knockback).add(0.0D, 0.12D, 0.0D);
        hitMob.setDeltaMovement(hitMob.getDeltaMovement().add(targetImpulse));
        hitMob.hurtMarked = true;

        // Give the thrown mob a small rebound instead of letting it remain
        // embedded against the target while its AI is paused.
        Vec3 rebound = away.scale(-Math.max(0.05D, impactSpeed * 0.25D))
                .add(0.0D, Math.max(0.04D, incomingMotion.y * 0.15D), 0.0D);
        thrownMob.setDeltaMovement(rebound);
        thrownMob.hurtMarked = true;
    }

    private static Vec3 readLastMotion(CompoundTag data, Vec3 fallback) {
        if (!data.contains(LAST_VX_TAG) || !data.contains(LAST_VY_TAG) || !data.contains(LAST_VZ_TAG)) {
            return fallback;
        }
        return new Vec3(
                data.getDouble(LAST_VX_TAG),
                data.getDouble(LAST_VY_TAG),
                data.getDouble(LAST_VZ_TAG)
        );
    }

    private static void finishFlight(LivingEntity entity, CompoundTag data) {
        if (entity instanceof Mob mob && data.contains(PREVIOUS_NO_AI_TAG)) {
            mob.setNoAi(data.getBoolean(PREVIOUS_NO_AI_TAG));
        }

        data.remove(LAUNCHED_TAG);
        data.remove(LAUNCHED_AT_TAG);
        data.remove(PREVIOUS_NO_AI_TAG);
        data.remove(LAST_VX_TAG);
        data.remove(LAST_VY_TAG);
        data.remove(LAST_VZ_TAG);
        data.remove(STALLED_TICKS_TAG);
    }
}
