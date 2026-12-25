package ru.babayka.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.babayka.BabaykaMod;

public final class BabaykaNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BabaykaMod.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static boolean registered = false;

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.messageBuilder(TimerSyncPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(TimerSyncPacket::encode)
                .decoder(TimerSyncPacket::new)
                .consumerMainThread((message, context) -> message.handle(context))
                .add();
    }

    public static void sendTimer(ServerPlayer player, int seconds) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new TimerSyncPacket(seconds));
    }

    private BabaykaNetwork() {}
}
