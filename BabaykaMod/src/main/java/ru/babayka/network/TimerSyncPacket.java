package ru.babayka.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ru.babayka.client.ClientTimer;

import java.util.function.Supplier;

public class TimerSyncPacket {
    private final int seconds;

    public TimerSyncPacket(int seconds) { this.seconds = Math.max(0, seconds); }
    public TimerSyncPacket(FriendlyByteBuf buffer) { this.seconds = buffer.readVarInt(); }
    public void encode(FriendlyByteBuf buffer) { buffer.writeVarInt(this.seconds); }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientTimer.setRemainingSeconds(this.seconds)));
        context.setPacketHandled(true);
    }
}
