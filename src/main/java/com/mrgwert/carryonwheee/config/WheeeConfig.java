package com.mrgwert.carryonwheee.config;

import net.minecraftforge.common.ForgeConfigSpec;
import java.util.List;

public final class WheeeConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec CLIENT_SPEC;

    public static final ForgeConfigSpec.BooleanValue ALLOW_MOB_LAUNCH;
    public static final ForgeConfigSpec.BooleanValue ALLOW_PLAYER_LAUNCH;
    public static final ForgeConfigSpec.DoubleValue MIN_LAUNCH_SPEED;
    public static final ForgeConfigSpec.DoubleValue MAX_LAUNCH_SPEED;
    public static final ForgeConfigSpec.DoubleValue CHARGE_TIME;
    public static final ForgeConfigSpec.DoubleValue MIN_CHARGE_TIME;
    public static final ForgeConfigSpec.BooleanValue SHOW_CHARGE_INDICATOR;
    public static final ForgeConfigSpec.IntValue INDICATOR_SEGMENTS;
    public static final ForgeConfigSpec.IntValue INDICATOR_OFFSET;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ENTITY_SWAY;
    public static final ForgeConfigSpec.DoubleValue ENTITY_SWAY_STRENGTH;
    public static final ForgeConfigSpec.DoubleValue PLAYER_AIR_CONTROL;
    public static final ForgeConfigSpec.BooleanValue ALLOW_ITEM_USE_WHILE_FLYING;
    public static final ForgeConfigSpec.BooleanValue ALLOW_ELYTRA_WHILE_FLYING;
    public static final ForgeConfigSpec.BooleanValue PREVENT_RELAUNCH;
    public static final ForgeConfigSpec.DoubleValue MOB_IMPACT_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue MOB_IMPACT_KNOCKBACK;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ENTITY_BLACKLIST;
    public static final ForgeConfigSpec.BooleanValue ENABLE_LAUNCH_SOUND;
    public static final ForgeConfigSpec.BooleanValue SERVER_AUTHORITATIVE_PHYSICS;
    public static final ForgeConfigSpec.BooleanValue SYNCHRONIZE_ENTITY_MOTION;
    public static final ForgeConfigSpec.BooleanValue HANDLE_CHUNK_TRANSITIONS;
    public static final ForgeConfigSpec.DoubleValue MOB_SHAKE_FREQUENCY;
    public static final ForgeConfigSpec.DoubleValue MOB_SHAKE_AMPLITUDE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("general");
        ALLOW_MOB_LAUNCH = builder.define("allowMobLaunch", true);
        ALLOW_PLAYER_LAUNCH = builder.define("allowPlayerLaunch", true);
        MIN_LAUNCH_SPEED = builder.defineInRange("minLaunchSpeed", 2.0D, 0.1D, 100.0D);
        MAX_LAUNCH_SPEED = builder.defineInRange("maxLaunchSpeed", 10.0D, 0.1D, 100.0D);
        CHARGE_TIME = builder.defineInRange("chargeTime", 1.5D, 0.05D, 30.0D);
        MIN_CHARGE_TIME = builder.defineInRange("minChargeTime", 0.15D, 0.0D, 30.0D);
        builder.pop();

        builder.push("physics");
        PLAYER_AIR_CONTROL = builder.defineInRange("playerAirControl", 0.15D, 0.0D, 1.0D);
        ALLOW_ITEM_USE_WHILE_FLYING = builder.define("allowItemUseWhileFlying", true);
        ALLOW_ELYTRA_WHILE_FLYING = builder.define("allowElytraWhileFlying", true);
        PREVENT_RELAUNCH = builder.define("preventRelaunch", true);
        MOB_IMPACT_DAMAGE = builder.defineInRange("mobImpactDamage", 4.0D, 0.0D, 100.0D);
        MOB_IMPACT_KNOCKBACK = builder.defineInRange("mobImpactKnockback", 1.0D, 0.0D, 5.0D);
        builder.pop();

        builder.push("blacklist");
        ENTITY_BLACKLIST = builder.defineList("entities", List.of(),
                value -> value instanceof String && ((String) value).contains(":"));
        builder.pop();

        builder.push("multiplayer");
        SERVER_AUTHORITATIVE_PHYSICS = builder.define("serverAuthoritativePhysics", true);
        SYNCHRONIZE_ENTITY_MOTION = builder.define("synchronizeEntityMotion", true);
        HANDLE_CHUNK_TRANSITIONS = builder.define("handleChunkTransitions", true);
        builder.pop();
        COMMON_SPEC = builder.build();

        ForgeConfigSpec.Builder clientBuilder = new ForgeConfigSpec.Builder();
        clientBuilder.push("visual");
        SHOW_CHARGE_INDICATOR = clientBuilder.define("showChargeIndicator", true);
        INDICATOR_SEGMENTS = clientBuilder.defineInRange("indicatorSegments", 5, 1, 20);
        INDICATOR_OFFSET = clientBuilder.defineInRange("indicatorOffset", 10, 0, 100);
        ENABLE_ENTITY_SWAY = clientBuilder.define("enableEntitySway", true);
        ENTITY_SWAY_STRENGTH = clientBuilder.defineInRange("entitySwayStrength", 1.0D, 0.0D, 5.0D);
        clientBuilder.pop();

        clientBuilder.push("mobShake");
        MOB_SHAKE_FREQUENCY = clientBuilder
                .comment("Shake frequency multiplier while charging; 1.0 keeps the current default curve.")
                .defineInRange("frequency", 1.0D, 0.0D, 5.0D);
        MOB_SHAKE_AMPLITUDE = clientBuilder
                .comment("Shake amplitude multiplier while charging; 1.0 keeps the current default motion.")
                .defineInRange("amplitude", 1.0D, 0.0D, 5.0D);
        clientBuilder.pop();

        clientBuilder.push("sound");
        ENABLE_LAUNCH_SOUND = clientBuilder
                .comment("Play the vanilla item pickup sound locally when a mob or player is launched.")
                .define("enableLaunchSound", true);
        clientBuilder.pop();
        CLIENT_SPEC = clientBuilder.build();
    }

    private WheeeConfig() {}
}
