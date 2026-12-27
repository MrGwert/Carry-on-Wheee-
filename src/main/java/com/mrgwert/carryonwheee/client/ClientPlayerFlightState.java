package com.mrgwert.carryonwheee.client;

/** Client-side mirror of the server-authoritative launched-player state. */
public final class ClientPlayerFlightState {
    private static volatile boolean launched;
    private static volatile float airControl;
    private static volatile boolean allowElytra;

    private ClientPlayerFlightState() {
    }

    public static boolean isLaunched() {
        return launched;
    }

    public static float getAirControl() {
        return airControl;
    }

    public static boolean isElytraAllowed() {
        return allowElytra;
    }

    public static void setState(boolean active, float control, boolean elytraAllowed) {
        launched = active;
        airControl = Math.max(0.0F, Math.min(1.0F, control));
        allowElytra = elytraAllowed;
    }
}
