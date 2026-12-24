package dev.horroreffects.network;

import dev.horroreffects.entity.HorrorNpcEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class FinishScenePacket {
    private final int entityId;

    public FinishScenePacket(int entityId) {
        this.entityId = entityId;
    }

    public static void encode(FinishScenePacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.entityId);
    }

    public static FinishScenePacket decode(FriendlyByteBuf buffer) {
        return new FinishScenePacket(buffer.readVarInt());
    }

    public static void handle(FinishScenePacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) return;
            Entity entity = sender.serverLevel().getEntity(message.entityId);
            if (entity instanceof HorrorNpcEntity && entity.distanceToSqr(sender) <= 128.0D * 128.0D) {
                entity.discard();
            }
        });
        context.setPacketHandled(true);
    }
}
