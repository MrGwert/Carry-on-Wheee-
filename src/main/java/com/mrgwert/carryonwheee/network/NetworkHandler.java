package com.mrgwert.carryonwheee.network;

import com.mrgwert.carryonwheee.CarryOnWheee;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class NetworkHandler {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(CarryOnWheee.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static int packetId;

    private NetworkHandler() {
    }

    public static void register() {
        CHANNEL.messageBuilder(StartChargePacket.class, packetId++)
                .encoder(StartChargePacket::encode)
                .decoder(StartChargePacket::new)
                .consumerMainThread(StartChargePacket::handle)
                .add();

        CHANNEL.messageBuilder(ReleaseChargePacket.class, packetId++)
                .encoder(ReleaseChargePacket::encode)
                .decoder(ReleaseChargePacket::new)
                .consumerMainThread(ReleaseChargePacket::handle)
                .add();

        CHANNEL.messageBuilder(SteeringPacket.class, packetId++)
                .encoder(SteeringPacket::encode)
                .decoder(SteeringPacket::new)
                .consumerMainThread(SteeringPacket::handle)
                .add();
    }

    public static void sendStart() {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), new StartChargePacket());
    }

    public static void sendRelease() {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), new ReleaseChargePacket());
    }

    public static void sendSteering(float strafe, float forward) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), new SteeringPacket(strafe, forward));
    }

    private static void post(ServerPlayer player, WheeeChargeEvent.Action action) {
        MinecraftForge.EVENT_BUS.post(new WheeeChargeEvent(player, action));
    }

    private static void postSteering(ServerPlayer player, float strafe, float forward) {
        MinecraftForge.EVENT_BUS.post(new com.mrgwert.carryonwheee.player.PlayerSteeringEvent(
                player, strafe, forward));
    }

    private static final class StartChargePacket {
        private StartChargePacket() {
        }

        private StartChargePacket(FriendlyByteBuf ignored) {
        }

        private void encode(FriendlyByteBuf ignored) {
        }

        private void handle(Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer sender = context.getSender();
                if (sender != null) {
                    post(sender, WheeeChargeEvent.Action.START);
                }
            });
            context.setPacketHandled(true);
        }
    }

    private static final class SteeringPacket {
        private final float strafe;
        private final float forward;

        private SteeringPacket(float strafe, float forward) {
            this.strafe = strafe;
            this.forward = forward;
        }

        private SteeringPacket(FriendlyByteBuf buffer) {
            this.strafe = buffer.readFloat();
            this.forward = buffer.readFloat();
        }

        private void encode(FriendlyByteBuf buffer) {
            buffer.writeFloat(strafe);
            buffer.writeFloat(forward);
        }

        private void handle(Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer sender = context.getSender();
                if (sender != null) {
                    postSteering(sender,
                            Math.max(-1.0F, Math.min(1.0F, strafe)),
                            Math.max(-1.0F, Math.min(1.0F, forward)));
                }
            });
            context.setPacketHandled(true);
        }
    }

    private static final class ReleaseChargePacket {
        private ReleaseChargePacket() {
        }

        private ReleaseChargePacket(FriendlyByteBuf ignored) {
        }

        private void encode(FriendlyByteBuf ignored) {
        }

        private void handle(Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer sender = context.getSender();
                if (sender != null) {
                    post(sender, WheeeChargeEvent.Action.RELEASE);
                }
            });
            context.setPacketHandled(true);
        }
    }
}
