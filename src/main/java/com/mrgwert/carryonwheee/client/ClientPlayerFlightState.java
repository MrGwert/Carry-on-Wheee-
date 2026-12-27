package com.mrgwert.carryonwheee.client;

/** Client-side mirror of the server-authoritative launched-player state. */
public final class ClientPlayerFlightState {
    private static volatile boolean launched;

    private ClientPlayerFlightState() {
    }

    public static boolean isLaunched() {
        return launched;
    }

    public static void setLaunched(boolean value) {
        launched = value;
    }
}
