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
    public static final ForgeConfigSpec.DoubleValue PLAYER_AIR_CONTROL;
    public static final ForgeConfigSpec.BooleanValue ALLOW_ITEM_USE_WHILE_FLYING;
    public static final ForgeConfigSpec.BooleanValue ALLOW_ELYTRA_WHILE_FLYING;
    public static final ForgeConfigSpec.BooleanValue PREVENT_RELAUNCH;
    public static final ForgeConfigSpec.DoubleValue MOB_IMPACT_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue MOB_IMPACT_KNOCKBACK;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ENTITY_BLACKLIST;
    public static final ForgeConfigSpec.BooleanValue SERVER_AUTHORITATIVE_PHYSICS;
    public static final ForgeConfigSpec.BooleanValue SYNCHRONIZE_ENTITY_MOTION;
    public static final ForgeConfigSpec.BooleanValue HANDLE_CHUNK_TRANSITIONS;

    // Client-only charge indicator settings.
    public static final ForgeConfigSpec.BooleanValue CHARGE_INDICATOR_ENABLED;
    public static final ForgeConfigSpec.IntValue CHARGE_INDICATOR_SEGMENTS;
    public static final ForgeConfigSpec.IntValue CHARGE_INDICATOR_X_OFFSET;
    public static final ForgeConfigSpec.IntValue CHARGE_INDICATOR_Y_OFFSET_FROM_BOTTOM;
    public static final ForgeConfigSpec.IntValue CHARGE_INDICATOR_WIDTH;
    public static final ForgeConfigSpec.IntValue CHARGE_INDICATOR_HEIGHT;

    // All charge-sway settings are grouped together because they control one effect.
    public static final ForgeConfigSpec.BooleanValue MOB_SHAKE_ENABLED;
    public static final ForgeConfigSpec.DoubleValue MOB_SHAKE_STRENGTH;
    public static final ForgeConfigSpec.DoubleValue MOB_SHAKE_FREQUENCY;
    public static final ForgeConfigSpec.DoubleValue MOB_SHAKE_AMPLITUDE;

    public static final ForgeConfigSpec.BooleanValue ENABLE_LAUNCH_SOUND;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("general");
        ALLOW_MOB_LAUNCH = builder.define("allowMobLaunch", true);
        ALLOW_PLAYER_LAUNCH = builder.define("allowPlayerLaunch", true);
        MIN_LAUNCH_SPEED = builder.defineInRange("minLaunchSpeed", 2.0D, 0.1D, 100.0D);
        MAX_LAUNCH_SPEED = builder.defineInRange("maxLaunchSpeed", 100.0D, 0.1D, 100.0D);
        CHARGE_TIME = builder.defineInRange("chargeTime", 0.6D, 0.05D, 30.0D);
        MIN_CHARGE_TIME = builder.defineInRange("minChargeTime", 0.15D, 0.0D, 30.0D);
        builder.pop();

        builder.push("physics");
        PLAYER_AIR_CONTROL = builder.defineInRange("playerAirControl", 0.15D, 0.0D, 1.0D);
        ALLOW_ITEM_USE_WHILE_FLYING = builder.define("allowItemUseWhileFlying", true);
        ALLOW_ELYTRA_WHILE_FLYING = builder.define("allowElytraWhileFlying", true);
        PREVENT_RELAUNCH = builder.define("preventRelaunch", true);
        MOB_IMPACT_DAMAGE = builder.defineInRange("mobImpactDamage", 3.0D, 0.0D, 100.0D);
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

        clientBuilder.push("chargeIndicator");
        CHARGE_INDICATOR_ENABLED = clientBuilder
                .comment("Show or hide the charge indicator.")
                .define("enabled", true);
        CHARGE_INDICATOR_SEGMENTS = clientBuilder
                .comment("Number of bars to show (1 to 5).")
                .defineInRange("segments", 5, 1, 5);
        CHARGE_INDICATOR_X_OFFSET = clientBuilder
                .comment("Horizontal position offset in GUI pixels from the screen centre; positive moves right.")
                .defineInRange("xOffset", 0, -10000, 10000);
        CHARGE_INDICATOR_Y_OFFSET_FROM_BOTTOM = clientBuilder
                .comment("Vertical position measured in GUI pixels upward from the bottom edge; negative moves below the edge.")
                .defineInRange("yOffsetFromBottom", 50, -10000, 10000);
        CHARGE_INDICATOR_WIDTH = clientBuilder
                .comment("Indicator width in GUI pixels.")
                .defineInRange("width", 31, 1, 1000);
        CHARGE_INDICATOR_HEIGHT = clientBuilder
                .comment("Indicator height in GUI pixels.")
                .defineInRange("height", 14, 1, 1000);
        clientBuilder.pop();

        clientBuilder.push("mobShake");
        MOB_SHAKE_ENABLED = clientBuilder
                .comment("Enable or disable the carried mob's charge shake.")
                .define("enabled", true);
        MOB_SHAKE_STRENGTH = clientBuilder
                .comment("Base shake strength multiplier.")
                .defineInRange("strength", 1.0D, 0.0D, 5.0D);
        MOB_SHAKE_FREQUENCY = clientBuilder
                .comment("Shake frequency multiplier; the wobble still speeds up with charge.")
                .defineInRange("frequency", 3.0D, 0.0D, 5.0D);
        MOB_SHAKE_AMPLITUDE = clientBuilder
                .comment("Additional shake amplitude multiplier.")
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
