package com.soulcontinent.client.render;

import com.soulcontinent.entity.SpiritBeastEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Горная обезьяна: тяжёлая походка на костяшках, удары в грудь, сокрушительный удар двумя кулаками, бросок камня. */
public class BipedBeastModel extends HierarchicalModel<SpiritBeastEntity> {
    private final ModelPart root, body, head, jaw, armL, armR, legL, legR;

    public BipedBeastModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.jaw = head.getChild("jaw");
        this.armL = root.getChild("arm_l");
        this.armR = root.getChild("arm_r");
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
        float s = limbSwing * 0.55f;
        float a = Math.min(limbAmount, 1f);
        legL.xRot = Mth.cos(s) * 0.9f * a;
        legR.xRot = Mth.cos(s + Mth.PI) * 0.9f * a;
        armL.xRot = -0.25f + Mth.cos(s + Mth.PI) * 0.8f * a;
        armR.xRot = -0.25f + Mth.cos(s) * 0.8f * a;
        armL.zRot = 0.12f;
        armR.zRot = -0.12f;
        body.xRot = 0.25f + Mth.abs(Mth.sin(s)) * 0.05f * a;
        float breath = Mth.sin(age * 0.07f) * 0.3f;
        body.y += breath;
        head.y += breath;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        jaw.xRot = Mth.sin(age * 0.05f) * 0.03f;
        float atk = Mth.sin(attackTime * Mth.PI);
        if (attackTime > 0) {
            armR.xRot = -2.2f + atk * 2.4f;
            armL.xRot = -2.0f + atk * 2.2f;
            body.xRot += atk * 0.3f;
            jaw.xRot = atk * 0.6f;
        }
        int ab = e.getAbilityTicks();
        if (ab > 0) {
            float k = Mth.sin((20 - ab) / 20f * Mth.PI);
            // Удары в грудь и рёв, затем сокрушительный удар обеими руками
            if (ab > 10) {
                float beat = Mth.sin(age * 1.4f);
                armL.xRot = -1.4f + beat * 0.4f;
                armR.xRot = -1.4f - beat * 0.4f;
                armL.yRot = 0.7f;
                armR.yRot = -0.7f;
                head.xRot = -0.5f;
                jaw.xRot = 0.8f;
            } else {
                armL.xRot = -3.0f + k * 3.0f;
                armR.xRot = -3.0f + k * 3.0f;
                body.xRot = 0.6f * k;
            }
        }
    }
}
