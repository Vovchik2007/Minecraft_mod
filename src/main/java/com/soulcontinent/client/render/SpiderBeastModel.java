package com.soulcontinent.client.render;

import com.soulcontinent.entity.SpiritBeastEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Призрачный паук: 8 ног с волновой походкой, пульсирующее брюшко, жвала. */
public class SpiderBeastModel extends HierarchicalModel<SpiritBeastEntity> {
    private final ModelPart root, head, jaw, abdomen;
    private final ModelPart[] legsL = new ModelPart[4], legsR = new ModelPart[4];

    public SpiderBeastModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.jaw = head.getChild("jaw");
        this.abdomen = root.getChild("abdomen");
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
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        float[] baseY = {0.7f, 0.25f, -0.25f, -0.7f};
        float[] baseZ = {0.75f, 0.55f, 0.55f, 0.75f};
        float s = limbSwing * 1.3f;
        float a = Math.min(limbAmount, 1f);
        for (int i = 0; i < 4; i++) {
            float ph = i * Mth.HALF_PI;
            float yw = -Mth.cos(s + ph) * 0.4f * a;
            float lift = Math.abs(Mth.sin(s + ph)) * 0.4f * a;
            legsL[i].yRot = -baseY[i] + yw;
            legsR[i].yRot = baseY[i] - yw;
            legsL[i].zRot = -baseZ[i] + lift - Mth.sin(age * 0.1f + i) * 0.03f;
            legsR[i].zRot = baseZ[i] - lift + Mth.sin(age * 0.1f + i) * 0.03f;
        }
        abdomen.xRot = Mth.sin(age * 0.1f) * 0.05f - 0.15f;
        abdomen.y += Mth.sin(age * 0.1f) * 0.3f;
        jaw.xRot = Mth.sin(age * 0.6f) * 0.08f;
        float atk = Mth.sin(attackTime * Mth.PI);
        if (attackTime > 0) {
            head.xRot += atk * 0.4f;
            jaw.xRot += atk * 0.6f;
            legsL[0].zRot -= atk * 0.6f;
            legsR[0].zRot += atk * 0.6f;
        }
        int ab = e.getAbilityTicks();
        if (ab > 0) {
            // Выброс паутины: передние лапы подняты, брюшко вперёд
            float k = Math.min(1f, ab / 5f);
            legsL[0].zRot = -1.1f * k;
            legsR[0].zRot = 1.1f * k;
            legsL[1].zRot = -0.9f * k;
            legsR[1].zRot = 0.9f * k;
            abdomen.xRot = 0.5f * k;
        }
    }
}
