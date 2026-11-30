package com.soulcontinent.client.render;

import com.soulcontinent.entity.SpiritBeastEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Рыбы, акулы, скаты и киты: волна по телу, взмахи хвоста и плавников, раскрытие пасти. */
public class AquaticModel extends HierarchicalModel<SpiritBeastEntity> {
    private final ModelPart root, body, head, jaw, tail, tailFin, finL, finR;
    private final boolean whale;

    public AquaticModel(ModelPart root, boolean whale) {
        this.root = root;
        this.whale = whale;
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.jaw = head.getChild("jaw");
        this.tail = body.getChild("tail");
        this.tailFin = tail.getChild("tail_fin");
        this.finL = body.getChild("fin_l");
        this.finR = body.getChild("fin_r");
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(SpiritBeastEntity e, float limbSwing, float limbAmount, float age, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float sp = whale ? 0.08f : 0.25f;
        float amp = (whale ? 0.12f : 0.3f) * (0.6f + Math.min(1f, limbAmount * 2f));
        float w = Mth.sin(age * sp + limbSwing * 0.3f);
        if (whale) {
            // кит машет хвостом вверх-вниз
            tail.xRot = w * amp;
            tailFin.xRot = Mth.sin(age * sp - 0.8f) * amp * 1.4f;
            body.xRot = headPitch * Mth.DEG_TO_RAD * 0.5f + Mth.sin(age * sp + 1.5f) * 0.03f;
        } else {
            tail.yRot = w * amp;
            tailFin.yRot = Mth.sin(age * sp - 0.8f) * amp * 1.5f;
            body.yRot = -w * amp * 0.25f;
            body.xRot = headPitch * Mth.DEG_TO_RAD * 0.5f;
        }
        finL.zRot += Mth.sin(age * sp * 1.3f) * 0.3f;
        finR.zRot -= Mth.sin(age * sp * 1.3f) * 0.3f;
        float atk = Mth.sin(attackTime * Mth.PI);
        jaw.xRot = Math.max(atk * 0.8f, e.getAbilityTicks() > 0 ? 0.6f : 0f) + Mth.sin(age * 0.1f) * 0.04f;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.3f;
    }
}
