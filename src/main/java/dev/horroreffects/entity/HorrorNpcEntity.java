package dev.horroreffects.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

import java.util.UUID;

public class HorrorNpcEntity extends PathfinderMob {
    private UUID sceneViewer;

    public HorrorNpcEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setNoAi(true);
        this.setNoGravity(true);
        this.setInvulnerable(true);
        this.setSilent(true);
    }

    public void setSceneViewer(UUID viewer) {
        this.sceneViewer = viewer;
    }

    @Override
    protected void registerGoals() {
        // The cutscene controls all movement and animation on the client.
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount > 320) {
            this.discard();
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        // This is a temporary cutscene actor; it must never survive a server restart.
        return false;
    }

    @Override
    public boolean broadcastToPlayer(ServerPlayer player) {
        return sceneViewer != null
                && sceneViewer.equals(player.getUUID())
                && super.broadcastToPlayer(player);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
