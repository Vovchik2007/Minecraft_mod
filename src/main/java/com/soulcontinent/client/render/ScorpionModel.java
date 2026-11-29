package com.soulcontinent.client.render;

import com.soulcontinent.entity.SpiritBeastEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Кровавый скорпион: клешни щёлкают, хвост покачивается над спиной и бьёт жалом вперёд. */
public class ScorpionModel extends HierarchicalModel<SpiritBeastEntity> {
    private final ModelPart root, head, clawL, clawR, pincerL, pincerR, tail0, tail1, tail2, tail3;
    private final ModelPart[] legsL = new ModelPart[4], legsR = new ModelPart[4];

    public ScorpionModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.clawL = root.getChild("claw_l");
        this.clawR = root.getChild("claw_r");
        this.pincerL = clawL.getChild("pincer_l");
        this.pincerR = clawR.getChild("pincer_r");
        this.tail0 = root.getChild("tail0");
        this.tail1 = tail0.getChild("tail1");
        this.tail2 = tail1.getChild("tail2");
        this.tail3 = tail2.getChild("tail3");
        for (int i = 0; i < 4; i++) {
            legsL[i] = root.getChild("leg_l" + i);
            legsR[i] = root.getChild("leg_r" + i);
        }
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(SpiritBeastEntity e, float limbSwing, float limbAmount, float age, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float s = limbSwing * 1.4f;
        float a = Math.min(limbAmount, 1f);
        float[] baseY = {0.6f, 0.2f, -0.2f, -0.6f};
        for (int i = 0; i < 4; i++) {
            float ph = i * Mth.HALF_PI;
            legsL[i].yRot = -baseY[i] - Mth.cos(s + ph) * 0.35f * a;
            legsR[i].yRot = baseY[i] + Mth.cos(s + ph) * 0.35f * a;
            legsL[i].zRot = -0.55f + Math.abs(Mth.sin(s + ph)) * 0.35f * a;
            legsR[i].zRot = 0.55f - Math.abs(Mth.sin(s + ph)) * 0.35f * a;
        }
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.5f;
        float snip = Mth.sin(age * 0.3f) * 0.12f;
        pincerL.yRot = snip;
        pincerR.yRot = -snip;
        clawL.yRot += Mth.sin(age * 0.1f) * 0.08f;
        clawR.yRot -= Mth.sin(age * 0.1f) * 0.08f;
        float sway = Mth.sin(age * 0.08f) * 0.1f;
        tail0.yRot = sway;
        tail1.xRot += Mth.sin(age * 0.1f) * 0.05f;
        float atk = Math.max(Mth.sin(attackTime * Mth.PI), e.getAbilityTicks() > 0 ? Mth.sin((14 - e.getAbilityTicks()) / 14f * Mth.PI) : 0);
        if (atk > 0) {
            // Удар жалом: хвост выгибается вперёд над головой
            tail0.xRot += atk * 0.4f;
            tail1.xRot += atk * 0.5f;
            tail2.xRot += atk * 0.6f;
            tail3.xRot += atk * 0.5f;
            clawL.yRot -= atk * 0.4f;
            clawR.yRot += atk * 0.4f;
        }
    }
}
