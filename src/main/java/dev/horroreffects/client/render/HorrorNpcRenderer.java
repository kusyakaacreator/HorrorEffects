package dev.horroreffects.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.horroreffects.HorrorEffects;
import dev.horroreffects.client.ClientSceneController;
import dev.horroreffects.entity.HorrorNpcEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class HorrorNpcRenderer extends MobRenderer<HorrorNpcEntity, HorrorNpcModel> {
    private static final ResourceLocation BLACK_TEXTURE = new ResourceLocation(
            HorrorEffects.MOD_ID, "textures/entity/black.png");

    public HorrorNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new HorrorNpcModel(context.bakeLayer(ModelLayers.PLAYER)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(HorrorNpcEntity entity) {
        // The no-argument default skin is the classic wide Steve texture.
        return DefaultPlayerSkin.getDefaultSkin();
    }

    @Override
    public void render(HorrorNpcEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        if (ClientSceneController.shouldRenderNpcBody(entity.getId())) {
            super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        }
        float anomalyScale = ClientSceneController.getAnomalyScale(entity.getId());
        if (anomalyScale > 0.001F) {
            renderAnomaly(poseStack, bufferSource, packedLight, anomalyScale);
        }
    }

    private static void renderAnomaly(PoseStack poseStack, MultiBufferSource buffers, int light, float scale) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.95D, 0.0D);
        poseStack.scale(0.78F * scale, 1.02F * scale, 0.78F * scale);

        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        Matrix3f normalMatrix = pose.normal();
        VertexConsumer vertices = buffers.getBuffer(RenderType.entityTranslucent(BLACK_TEXTURE));
        int alpha = Math.max(0, Math.min(255, (int) (245.0F * scale)));
        int slices = 24;
        int stacks = 14;

        for (int lat = 0; lat < stacks; lat++) {
            float v0 = lat / (float) stacks;
            float v1 = (lat + 1) / (float) stacks;
            float phi0 = (float) (Math.PI * (-0.5D + v0));
            float phi1 = (float) (Math.PI * (-0.5D + v1));

            for (int lon = 0; lon < slices; lon++) {
                float u0 = lon / (float) slices;
                float u1 = (lon + 1) / (float) slices;
                float theta0 = (float) (2.0D * Math.PI * u0);
                float theta1 = (float) (2.0D * Math.PI * u1);

                float[] a = sphere(theta0, phi0);
                float[] b = sphere(theta0, phi1);
                float[] c = sphere(theta1, phi1);
                float[] d = sphere(theta1, phi0);

                vertex(vertices, matrix, normalMatrix, a, u0, v0, light, alpha);
                vertex(vertices, matrix, normalMatrix, b, u0, v1, light, alpha);
                vertex(vertices, matrix, normalMatrix, c, u1, v1, light, alpha);
                vertex(vertices, matrix, normalMatrix, a, u0, v0, light, alpha);
                vertex(vertices, matrix, normalMatrix, c, u1, v1, light, alpha);
                vertex(vertices, matrix, normalMatrix, d, u1, v0, light, alpha);
            }
        }
        poseStack.popPose();
    }

    private static float[] sphere(float theta, float phi) {
        float cosPhi = (float) Math.cos(phi);
        return new float[]{
                cosPhi * (float) Math.cos(theta),
                (float) Math.sin(phi),
                cosPhi * (float) Math.sin(theta)
        };
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normalMatrix,
                               float[] point, float u, float v, int light, int alpha) {
        consumer.vertex(pose, point[0], point[1], point[2])
                .color(0, 0, 0, alpha)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(normalMatrix, point[0], point[1], point[2])
                .endVertex();
    }
}
