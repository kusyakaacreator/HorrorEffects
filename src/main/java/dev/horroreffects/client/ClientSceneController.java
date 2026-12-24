package dev.horroreffects.client;

import dev.horroreffects.entity.HorrorNpcEntity;
import dev.horroreffects.network.FinishScenePacket;
import dev.horroreffects.network.HorrorNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

public final class ClientSceneController {
    private static final int TOTAL_TICKS = 250;
    private static final int VIGNETTE_END = 40;
    private static final int PULLBACK_END = 80;
    private static final int APPROACH_END = 140;
    private static final int JERK_END = 170;
    private static final int ANOMALY_END = 210;
    private static final int VANISH_END = 230;

    private static boolean active;
    private static int npcId = -1;
    private static String effectName = "nightmare";
    private static long startedAt;
    private static ArmorStand cameraAnchor;
    private static Vec3 playerEyeStart = Vec3.ZERO;
    private static Vec3 playerLook = new Vec3(0.0D, 0.0D, 1.0D);
    private static Vec3 pullbackPosition = Vec3.ZERO;
    private static boolean cameraReady;

    public static void start(int entityId, String name) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) return;
        if (active) stop(true);

        active = true;
        npcId = entityId;
        effectName = name == null ? "nightmare" : name;
        startedAt = System.currentTimeMillis();
        playerEyeStart = minecraft.player.getEyePosition();
        playerLook = minecraft.player.getLookAngle().normalize();
        pullbackPosition = playerEyeStart.subtract(playerLook.scale(3.0D)).add(0.0D, 0.55D, 0.0D);
        cameraReady = false;

        cameraAnchor = EntityType.ARMOR_STAND.create(minecraft.level);
        if (cameraAnchor != null) {
            cameraAnchor.setInvisible(true);
            cameraAnchor.setNoGravity(true);
            cameraAnchor.setInvulnerable(true);
            cameraAnchor.setSilent(true);
            cameraReady = minecraft.level.addFreshEntity(cameraAnchor);
            if (cameraReady) {
                setCameraPosition(cameraAnchor, playerEyeStart, playerEyeStart.add(playerLook.scale(10.0D)));
                minecraft.setCameraEntity(cameraAnchor);
            } else {
                cameraAnchor = null;
            }
        }
    }

    public static void tick() {
        if (!active) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            stop(false);
            return;
        }

        int ticks = elapsedTicks();
        Entity found = minecraft.level.getEntity(npcId);
        if (!(found instanceof HorrorNpcEntity npc)) {
            if (ticks > 80) stop(false);
            return;
        }

        npc.setNoGravity(true);
        if (cameraReady && cameraAnchor != null) {
            updateCamera(minecraft, npc, ticks);
        }

        // Keep the player's body from walking away during the local cutscene.
        minecraft.player.setDeltaMovement(Vec3.ZERO);
        minecraft.player.input.forwardImpulse = 0.0F;
        minecraft.player.input.leftImpulse = 0.0F;
        minecraft.player.input.up = false;
        minecraft.player.input.down = false;
        minecraft.player.input.left = false;
        minecraft.player.input.right = false;
        minecraft.player.input.jumping = false;
        minecraft.player.input.shiftKeyDown = false;

        if (ticks >= TOTAL_TICKS) stop(true);
    }

    private static void updateCamera(Minecraft minecraft, HorrorNpcEntity npc, int ticks) {
        Vec3 focus = npc.position().add(0.0D, 1.05D, 0.0D);
        Vec3 toPlayer = minecraft.player.position().subtract(npc.position());
        Vec3 direction = toPlayer.lengthSqr() < 0.001D ? new Vec3(0.0D, 0.0D, -1.0D) : toPlayer.normalize();
        Vec3 closePosition = focus.add(direction.scale(2.7D)).add(0.0D, 0.35D, 0.0D);
        Vec3 forwardLook = playerEyeStart.add(playerLook.scale(10.0D));

        Vec3 cameraPosition;
        Vec3 lookAt;

        if (ticks < VIGNETTE_END) {
            cameraPosition = playerEyeStart;
            lookAt = forwardLook;
        } else if (ticks < PULLBACK_END) {
            float progress = ease((ticks - VIGNETTE_END) / (float) (PULLBACK_END - VIGNETTE_END));
            cameraPosition = lerp(playerEyeStart, pullbackPosition, progress);
            lookAt = lerp(forwardLook, focus, progress);
        } else if (ticks < APPROACH_END) {
            float progress = ease((ticks - PULLBACK_END) / (float) (APPROACH_END - PULLBACK_END));
            cameraPosition = lerp(pullbackPosition, closePosition, progress);
            lookAt = focus;
        } else if (ticks < VANISH_END) {
            float shake = ticks >= APPROACH_END && ticks < JERK_END ? 0.055F : 0.0F;
            float sx = Mth.sin(ticks * 1.9F) * shake;
            float sy = Mth.cos(ticks * 2.7F) * shake;
            cameraPosition = closePosition.add(sx, sy, 0.0D);
            lookAt = focus;
        } else {
            float progress = ease((ticks - VANISH_END) / (float) (TOTAL_TICKS - VANISH_END));
            cameraPosition = lerp(closePosition, playerEyeStart, progress);
            lookAt = lerp(focus, forwardLook, progress);
        }

        setCameraPosition(cameraAnchor, cameraPosition, lookAt);
    }

    private static void setCameraPosition(ArmorStand anchor, Vec3 position, Vec3 lookAt) {
        double eyeOffset = anchor.getEyePosition(1.0F).y - anchor.getY();
        anchor.setPos(position.x, position.y - eyeOffset, position.z);
        anchor.setDeltaMovement(Vec3.ZERO);

        Vec3 delta = lookAt.subtract(position);
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float yaw = (float) (Mth.atan2(-delta.x, delta.z) * (180.0D / Math.PI));
        float pitch = (float) (-(Mth.atan2(delta.y, horizontal) * (180.0D / Math.PI)));
        anchor.setYRot(yaw);
        anchor.setXRot(pitch);
        anchor.setYHeadRot(yaw);
        anchor.setYBodyRot(yaw);
    }

    public static void stop(boolean notifyServer) {
        if (!active) return;
        Minecraft minecraft = Minecraft.getInstance();
        int finishedNpc = npcId;

        if (minecraft.player != null && cameraAnchor != null && minecraft.getCameraEntity() == cameraAnchor) {
            minecraft.setCameraEntity(minecraft.player);
        }
        if (minecraft.level != null && cameraAnchor != null) {
            cameraAnchor.discard();
        }
        if (notifyServer && minecraft.player != null && finishedNpc >= 0) {
            HorrorNetwork.CHANNEL.sendToServer(new FinishScenePacket(finishedNpc));
        }

        active = false;
        npcId = -1;
        cameraAnchor = null;
        cameraReady = false;
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean shouldRenderNpcBody(int entityId) {
        return !(active && entityId == npcId && elapsedTicks() >= ANOMALY_END);
    }

    public static boolean isShaking(int entityId) {
        int ticks = elapsedTicks();
        return active && entityId == npcId && ticks >= APPROACH_END && ticks < JERK_END;
    }

    public static float getAnomalyScale(int entityId) {
        if (!active || entityId != npcId) return 0.0F;
        int ticks = elapsedTicks();
        if (ticks < JERK_END || ticks >= VANISH_END) return 0.0F;
        if (ticks < JERK_END + 10) return ease((ticks - JERK_END) / 10.0F);
        if (ticks < ANOMALY_END) return 1.0F;
        return 1.0F - ease((ticks - ANOMALY_END) / (float) (VANISH_END - ANOMALY_END));
    }

    public static float getVignetteAlpha() {
        if (!active) return 0.0F;
        int ticks = elapsedTicks();
        if (ticks < VIGNETTE_END) return 0.82F * ease(ticks / (float) VIGNETTE_END);
        if (ticks < VANISH_END) return 0.82F;
        return 0.82F * (1.0F - ease((ticks - VANISH_END) / (float) (TOTAL_TICKS - VANISH_END)));
    }

    public static int elapsedTicks() {
        if (!active) return 0;
        return (int) Math.max(0L, (System.currentTimeMillis() - startedAt) / 50L);
    }

    private static float ease(float value) {
        float t = Mth.clamp(value, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static Vec3 lerp(Vec3 from, Vec3 to, float amount) {
        return from.scale(1.0D - amount).add(to.scale(amount));
    }

    private ClientSceneController() {}
}
