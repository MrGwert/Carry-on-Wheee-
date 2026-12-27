package com.mrgwert.carryonwheee.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.Event;

/** Server-side charge intent emitted by the client. */
public final class WheeeChargeEvent extends Event {
    public enum Action {
        START,
        RELEASE
    }

    private final ServerPlayer player;
    private final Action action;

    public WheeeChargeEvent(ServerPlayer player, Action action) {
        this.player = player;
        this.action = action;
    }

    public ServerPlayer getPlayer() {
        return player;
    }

    public Action getAction() {
        return action;
    }
}
