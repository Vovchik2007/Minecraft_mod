package com.soulcontinent.client.render;

import com.soulcontinent.entity.SpiritBeastEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Морской краб-титан: боковая походка, клешни щёлкают и поднимаются для удара. */
public class CrabModel extends HierarchicalModel<SpiritBeastEntity> {
    private final ModelPart root, body, clawL, clawR, pinL, pinR;
    private final ModelPart[] legL = new ModelPart[4], legR = new ModelPart[4];

    public CrabModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.clawL = root.getChild("claw_l");
        this.clawR = root.getChild("claw_r");
        this.pinL = clawL.getChild("pincer_l");
        this.pinR = clawR.getChild("pincer_r");
        for (int i = 0; i < 4; i++) {
            legL[i] = root.getChild("leg_l" + i);
            legR[i] = root.getChild("leg_r" + i);
        }
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(SpiritBeastEntity e, float limbSwing, float limbAmount, float age, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float amp = Math.min(limbAmount, 1f);
        for (int i = 0; i < 4; i++) {
            float ph = limbSwing * 1.2f + i * 1.3f;
            legL[i].zRot += Mth.sin(ph) * 0.4f * amp;
            legR[i].zRot -= Mth.sin(ph + Mth.PI) * 0.4f * amp;
            legL[i].yRot += Mth.cos(ph) * 0.25f * amp;
            legR[i].yRot -= Mth.cos(ph) * 0.25f * amp;
        }
        body.y += Mth.sin(age * 0.1f) * 0.3f;
        float atk = Math.max(Mth.sin(attackTime * Mth.PI), e.getAbilityTicks() > 0 ? 1f : 0f);
        clawL.xRot = -atk * 0.9f;
        clawR.xRot = -atk * 0.9f;
        float snap = Math.abs(Mth.sin(age * 0.3f)) * 0.3f + atk * 0.4f;
        pinL.yRot = snap;
        pinR.yRot = -snap;
    }
}
