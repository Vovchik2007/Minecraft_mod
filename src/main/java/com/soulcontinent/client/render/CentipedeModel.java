package com.soulcontinent.client.render;

import com.soulcontinent.entity.SpiritBeastEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Бездонная многоножка: тело изгибается волной, ноги перебирают «бегущей волной», жвала щёлкают. */
public class CentipedeModel extends HierarchicalModel<SpiritBeastEntity> {
    private static final int N = 12;
    private final ModelPart root, head, jaw;
    private final ModelPart[] seg = new ModelPart[N], legL = new ModelPart[N], legR = new ModelPart[N];

    public CentipedeModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.jaw = head.getChild("jaw");
        for (int i = 0; i < N; i++) {
            seg[i] = root.getChild("seg" + i);
            legL[i] = seg[i].getChild("legl" + i);
            legR[i] = seg[i].getChild("legr" + i);
        }
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(SpiritBeastEntity e, float limbSwing, float limbAmount, float age, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float move = Math.min(limbAmount, 1f);
        float phase = limbSwing * 1.2f + age * 0.08f;
        int ab = e.getAbilityTicks();
        float rear = ab > 0 ? Math.min(1f, ab / 4f) : 0;
        for (int i = 0; i < N; i++) {
            float x = Mth.sin(phase - i * 0.55f) * (0.8f + move * 1.6f) * (0.3f + i / (float) N);
            seg[i].x = x;
            seg[i].yRot = Mth.cos(phase - i * 0.55f) * 0.15f;
            float lp = Mth.sin(age * 0.9f + limbSwing * 2.2f - i * 0.8f);
            legL[i].yRot = lp * 0.5f;
            legR[i].yRot = -lp * 0.5f;
            legL[i].zRot = -0.6f + Math.max(0, lp) * 0.3f;
            legR[i].zRot = 0.6f - Math.max(0, -lp) * 0.3f;
            if (i < 3) seg[i].y -= rear * (3 - i) * 3f;
        }
        head.x = seg[0].x;
        head.y -= rear * 9f;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD - rear * 0.3f;
        jaw.xRot = Mth.sin(age * 0.5f) * 0.1f + Mth.sin(attackTime * Mth.PI) * 0.5f;
    }
}
