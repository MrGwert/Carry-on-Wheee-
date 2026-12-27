package com.mrgwert.carryonwheee.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.Event;

public final class PlayerSteeringEvent extends Event {
    private final ServerPlayer player;
    private final float strafe;
    private final float forward;

    public PlayerSteeringEvent(ServerPlayer player, float strafe, float forward) {
        this.player = player;
        this.strafe = strafe;
        this.forward = forward;
    }

    public ServerPlayer getPlayer() {
        return player;
    }

    public float getStrafe() {
        return strafe;
    }

    public float getForward() {
        return forward;
    }
}
