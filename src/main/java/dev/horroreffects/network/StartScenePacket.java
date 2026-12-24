package dev.horroreffects.network;

import dev.horroreffects.client.ClientSceneController;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class StartScenePacket {
    private final int entityId;
    private final String effectName;

    public StartScenePacket(int entityId, String effectName) {
        this.entityId = entityId;
        this.effectName = effectName;
    }

    public static void encode(StartScenePacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.entityId);
        buffer.writeUtf(message.effectName, 64);
    }

    public static StartScenePacket decode(FriendlyByteBuf buffer) {
        return new StartScenePacket(buffer.readVarInt(), buffer.readUtf(64));
    }

    public static void handle(StartScenePacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientSceneController.start(message.entityId, message.effectName)));
        context.setPacketHandled(true);
    }
}
