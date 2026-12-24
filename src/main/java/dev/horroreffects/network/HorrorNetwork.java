package dev.horroreffects.network;

import dev.horroreffects.HorrorEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class HorrorNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(HorrorEffects.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        int id = 0;
        CHANNEL.registerMessage(id++, StartScenePacket.class,
                StartScenePacket::encode, StartScenePacket::decode, StartScenePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id,
                FinishScenePacket.class,
                FinishScenePacket::encode,
                FinishScenePacket::decode,
                FinishScenePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static <T> void sendTo(ServerPlayer player, T message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    private HorrorNetwork() {}
}
