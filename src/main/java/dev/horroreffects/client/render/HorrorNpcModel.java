package dev.horroreffects.client.render;

import dev.horroreffects.client.ClientSceneController;
import dev.horroreffects.entity.HorrorNpcEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class HorrorNpcModel extends PlayerModel<HorrorNpcEntity> {
    public HorrorNpcModel(ModelPart root) {
        super(root, false);
    }

    @Override
    public void setupAnim(HorrorNpcEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        if (ClientSceneController.isShaking(entity.getId())) {
            float twitch = Mth.sin(ageInTicks * 5.7F);
            float snap = Mth.cos(ageInTicks * 8.1F);
            this.body.xRot += twitch * 0.28F;
            this.body.zRot = snap * 0.24F;
            this.head.zRot = twitch * 0.18F;
            this.head.xRot += snap * 0.12F;
            this.rightArm.xRot += snap * 0.55F;
            this.leftArm.xRot -= twitch * 0.50F;
            this.rightLeg.zRot = twitch * 0.10F;
            this.leftLeg.zRot = -snap * 0.10F;
        }
    }
}
