package com.soulcontinent.client.render;

import com.soulcontinent.entity.SpiritBeastEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Птицы духа: взмахи крыльев с изгибом концов, парение, пике со сложенными крыльями, ходьба на земле. */
public class BirdModel extends HierarchicalModel<SpiritBeastEntity> {
    private final ModelPart root, body, neck, head, jaw, wingL, wingR, tipL, tipR, tail, legL, legR;

    public BirdModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.neck = root.getChild("neck");
        this.head = root.getChild("head");
        this.jaw = head.getChild("jaw");
        this.wingL = root.getChild("wing_l");
        this.wingR = root.getChild("wing_r");
        this.tipL = wingL.getChild("wing_l_tip");
        this.tipR = wingR.getChild("wing_r_tip");
        this.tail = root.getChild("tail");
        this.legL = root.getChild("leg_l");
        this.legR = root.getChild("leg_r");
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(SpiritBeastEntity e, float limbSwing, float limbAmount, float age, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        boolean flying = e.isFlyingNow();
        int ab = e.getAbilityTicks();
        if (ab > 0 && flying) {
            // Пике: крылья прижаты назад, тело вытянуто
            wingL.zRot = -0.2f;
            wingR.zRot = 0.2f;
            wingL.yRot = 0.9f;
            wingR.yRot = -0.9f;
            tipL.yRot = 0.5f;
            tipR.yRot = -0.5f;
            body.xRot = 0.4f;
            legL.xRot = -1.2f;
            legR.xRot = -1.2f;
            jaw.xRot = 0.5f;
        } else if (flying) {
            float flap = Mth.sin(age * 0.45f);
            wingL.zRot = flap * 0.9f;
            wingR.zRot = -flap * 0.9f;
            tipL.zRot = Mth.sin(age * 0.45f - 0.6f) * 0.5f;
            tipR.zRot = -Mth.sin(age * 0.45f - 0.6f) * 0.5f;
            body.y += Mth.cos(age * 0.45f) * 0.6f;
            legL.xRot = 1.1f;
            legR.xRot = 1.1f;
            tail.xRot = -0.1f + Mth.sin(age * 0.2f) * 0.1f;
        } else {
            float s = limbSwing * 1.4f;
            float a = Math.min(limbAmount, 1f);
            legL.xRot = Mth.cos(s) * 0.9f * a;
            legR.xRot = Mth.cos(s + Mth.PI) * 0.9f * a;
            // Крылья сложены вдоль тела
            wingL.yRot = 1.35f;
            wingR.yRot = -1.35f;
            wingL.zRot = -0.1f + Mth.sin(age * 0.05f) * 0.02f;
            wingR.zRot = 0.1f;
            tipL.yRot = 2.6f;
            tipR.yRot = -2.6f;
            neck.xRot = Mth.sin(s) * 0.15f * a;
            head.z += Mth.sin(s) * 0.6f * a;
            if (attackTime > 0) {
                float k = Mth.sin(attackTime * Mth.PI);
                wingL.zRot = k * 1.2f;
                wingR.zRot = -k * 1.2f;
                head.xRot += k * 0.8f;
            }
        }
    }
}
