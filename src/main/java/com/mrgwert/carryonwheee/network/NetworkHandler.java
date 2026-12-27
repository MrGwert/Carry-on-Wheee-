package com.mrgwert.carryonwheee.network;

import com.mrgwert.carryonwheee.CarryOnWheee;
import com.mrgwert.carryonwheee.config.WheeeConfig;
import com.mrgwert.carryonwheee.client.ClientPlayerFlightState;
import com.mrgwert.carryonwheee.client.ClientLaunchSound;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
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

        CHANNEL.messageBuilder(PlayerFlightStatePacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PlayerFlightStatePacket::encode)
                .decoder(PlayerFlightStatePacket::new)
                .consumerMainThread(PlayerFlightStatePacket::handle)
                .add();

        CHANNEL.messageBuilder(LaunchSoundPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(LaunchSoundPacket::encode)
                .decoder(LaunchSoundPacket::new)
                .consumerMainThread(LaunchSoundPacket::handle)
                .add();
    }

    public static void sendStart() {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), new StartChargePacket());
    }

    public static void sendRelease() {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), new ReleaseChargePacket());
    }

    public static void sendLaunchSound(Entity launchedEntity) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> launchedEntity),
                new LaunchSoundPacket(launchedEntity.getX(), launchedEntity.getY(), launchedEntity.getZ()));
    }

    public static void sendPlayerFlightState(ServerPlayer target, boolean launched) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> target), new PlayerFlightStatePacket(
                launched,
                launched ? WheeeConfig.PLAYER_AIR_CONTROL.get().floatValue() : 0.0F,
                WheeeConfig.ALLOW_ELYTRA_WHILE_FLYING.get()
        ));
    }

    private static void post(ServerPlayer player, WheeeChargeEvent.Action action) {
        MinecraftForge.EVENT_BUS.post(new WheeeChargeEvent(player, action));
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

    private static final class LaunchSoundPacket {
        private final double x;
        private final double y;
        private final double z;

        private LaunchSoundPacket(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        private LaunchSoundPacket(FriendlyByteBuf buffer) {
            this(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        }

        private void encode(FriendlyByteBuf buffer) {
            buffer.writeDouble(x);
            buffer.writeDouble(y);
            buffer.writeDouble(z);
        }

        private void handle(Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT, () -> () -> ClientLaunchSound.play(x, y, z)));
            context.setPacketHandled(true);
        }
    }

    private static final class PlayerFlightStatePacket {
        private final boolean launched;
        private final float airControl;
        private final boolean allowElytra;

        private PlayerFlightStatePacket(boolean launched, float airControl, boolean allowElytra) {
            this.launched = launched;
            this.airControl = airControl;
            this.allowElytra = allowElytra;
        }

        private PlayerFlightStatePacket(FriendlyByteBuf buffer) {
            this.launched = buffer.readBoolean();
            this.airControl = buffer.readFloat();
            this.allowElytra = buffer.readBoolean();
        }

        private void encode(FriendlyByteBuf buffer) {
            buffer.writeBoolean(launched);
            buffer.writeFloat(airControl);
            buffer.writeBoolean(allowElytra);
        }

        private void handle(Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> ClientPlayerFlightState.setState(launched, airControl, allowElytra));
            context.setPacketHandled(true);
        }
    }
}
