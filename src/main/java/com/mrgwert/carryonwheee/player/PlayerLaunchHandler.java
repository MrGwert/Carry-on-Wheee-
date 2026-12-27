package com.mrgwert.carryonwheee.player;

import com.mojang.logging.LogUtils;
import com.mrgwert.carryonwheee.compat.CarryOnAccess;
import com.mrgwert.carryonwheee.config.WheeeConfig;
import com.mrgwert.carryonwheee.network.WheeeChargeEvent;
import com.mrgwert.carryonwheee.network.NetworkHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Independent player-launch implementation for feature/player-launch. */
@Mod.EventBusSubscriber(modid = "carryon_wheee")
public final class PlayerLaunchHandler {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<UUID, Integer> CHARGE_START_TICK = new ConcurrentHashMap<>();
    private static final String LAUNCHED_TAG = "carryon_wheee_player_launched";
    private static final String LAUNCHED_AT_TAG = "carryon_wheee_player_launched_at";

    private PlayerLaunchHandler() {
    }

    @SubscribeEvent
    public static void onCharge(WheeeChargeEvent event) {
        ServerPlayer carrier = event.getPlayer();
        if (event.getAction() == WheeeChargeEvent.Action.START) {
            startCharge(carrier);
        } else {
            releaseCharge(carrier);
        }
    }

    public static void clearCharge(UUID carrierId) {
        CHARGE_START_TICK.remove(carrierId);
    }

    private static void startCharge(ServerPlayer carrier) {
        if (!WheeeConfig.ALLOW_PLAYER_LAUNCH.get()
                || !CarryOnAccess.isCarrying(carrier, "PLAYER")
                || getCarriedPlayer(carrier) == null) {
            return;
        }

        CHARGE_START_TICK.putIfAbsent(carrier.getUUID(), carrier.tickCount);
    }

    private static void releaseCharge(ServerPlayer carrier) {
        Integer startedAt = CHARGE_START_TICK.remove(carrier.getUUID());
        if (startedAt == null || !WheeeConfig.ALLOW_PLAYER_LAUNCH.get()
                || !CarryOnAccess.isCarrying(carrier, "PLAYER")) {
            return;
        }

        ServerPlayer target = getCarriedPlayer(carrier);
        if (target == null || target == carrier) {
            return;
        }

        int chargeTicks = Math.max(0, carrier.tickCount - startedAt);
        double minChargeTicks = WheeeConfig.MIN_CHARGE_TIME.get() * 20.0D;
        if (chargeTicks < minChargeTicks) {
            return;
        }

        double chargeTimeTicks = Math.max(minChargeTicks + 1.0D,
                WheeeConfig.CHARGE_TIME.get() * 20.0D);
        double progress = Math.max(0.0D,
                Math.min(1.0D, (chargeTicks - minChargeTicks) / (chargeTimeTicks - minChargeTicks)));
        double minSpeed = WheeeConfig.MIN_LAUNCH_SPEED.get();
        double maxSpeed = Math.max(minSpeed, WheeeConfig.MAX_LAUNCH_SPEED.get());
        double blocksPerTick = (minSpeed + (maxSpeed - minSpeed) * progress) / 20.0D;

        launch(carrier, target, blocksPerTick);
    }

    private static ServerPlayer getCarriedPlayer(ServerPlayer carrier) {
        for (Entity passenger : carrier.getPassengers()) {
            if (passenger instanceof ServerPlayer target) {
                return target;
            }
        }
        return null;
    }

    private static boolean launch(ServerPlayer carrier, ServerPlayer target, double blocksPerTick) {
        Vec3 direction = carrier.getLookAngle().normalize();
        Vec3 spawn = findSpawnPosition(carrier, target, direction);
        if (spawn == null) {
            return false;
        }

        // Carry On represents a carried player as a passenger riding the carrier.
        target.stopRiding();
        target.connection.teleport(spawn.x, spawn.y, spawn.z, target.getYRot(), target.getXRot());
        target.setNoGravity(false);
        target.fallDistance = 0.0F;
        target.setOnGround(false);
        target.setDeltaMovement(direction.scale(blocksPerTick));
        target.hurtMarked = true;

        // This marker tracks active flight; the pickup-prevention toggle is
        // evaluated separately in preventPickupWhileLaunched().
        target.getPersistentData().putBoolean(LAUNCHED_TAG, true);
        target.getPersistentData().putLong(LAUNCHED_AT_TAG, target.getLevel().getGameTime());
        NetworkHandler.sendPlayerFlightState(target, true);

        // Explicit velocity packet makes the initial impulse visible immediately
        // to the launched player's own client as well as other tracking clients.
        target.connection.send(new ClientboundSetEntityMotionPacket(target));

        if (!CarryOnAccess.clearCarriedPlayer(carrier)) {
            LOGGER.error("Launched player {} but could not clear Carry On PLAYER state for {}",
                    target.getGameProfile().getName(), carrier.getGameProfile().getName());
        }

        playLaunchSound(target);
        return true;
    }

    private static Vec3 findSpawnPosition(ServerPlayer carrier, ServerPlayer target, Vec3 direction) {
        double forward = Math.max(0.9D,
                carrier.getBbWidth() * 0.5D + target.getBbWidth() * 0.5D + 0.25D);
        double startY = carrier.getY() + carrier.getEyeHeight() - target.getBbHeight() * 0.5D;

        for (double distance = forward + 1.0D; distance >= 0.45D; distance -= 0.1D) {
            Vec3 candidate = new Vec3(
                    carrier.getX() + direction.x * distance,
                    startY + direction.y * Math.min(distance, 0.5D),
                    carrier.getZ() + direction.z * distance
            );
            AABB box = target.getBoundingBox().move(
                    candidate.x - target.getX(),
                    candidate.y - target.getY(),
                    candidate.z - target.getZ()
            );
            if (carrier.getLevel().noCollision(target, box)) {
                return candidate;
            }
        }
        return null;
    }

    private static void playLaunchSound(ServerPlayer target) {
        if (!WheeeConfig.ENABLE_LAUNCH_SOUND.get()) {
            return;
        }

        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(
                new ResourceLocation("minecraft", "entity.item.pickup")
        );
        if (sound != null) {
            target.getLevel().playSound(null, target.blockPosition(), sound,
                    SoundSource.PLAYERS, 0.25F, 1.0F);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void preventPickupWhileLaunched(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide) {
            return;
        }

        Entity target = event.getTarget();
        if (WheeeConfig.PREVENT_RELAUNCH.get()
                && target instanceof Player
                && target.getPersistentData().getBoolean(LAUNCHED_TAG)) {
            event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void restrictItemsWhenConfigured(PlayerInteractEvent.RightClickItem event) {
        if (!event.getLevel().isClientSide
                && event.getEntity().getPersistentData().getBoolean(LAUNCHED_TAG)
                && !WheeeConfig.ALLOW_ITEM_USE_WHILE_FLYING.get()) {
            event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void restrictBlocksWhenConfigured(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide
                && event.getEntity().getPersistentData().getBoolean(LAUNCHED_TAG)
                && !WheeeConfig.ALLOW_ITEM_USE_WHILE_FLYING.get()) {
            event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }
}
