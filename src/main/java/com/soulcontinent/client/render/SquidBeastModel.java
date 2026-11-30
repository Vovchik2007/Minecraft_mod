package com.soulcontinent.client.render;

import com.soulcontinent.entity.SpiritBeastEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/** Кракен и медузы: пульсация купола и волнообразные щупальца. */
public class SquidBeastModel extends HierarchicalModel<SpiritBeastEntity> {
    private final ModelPart root, body;
    private final List<ModelPart> t1 = new ArrayList<>(), t2 = new ArrayList<>();

    public SquidBeastModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        ModelPart head = body.getChild("head");
        for (int i = 0; head.hasChild("tentacle" + i); i++) {
            ModelPart a = head.getChild("tentacle" + i);
            t1.add(a);
            t2.add(a.getChild("tentacle" + i + "b"));
        }
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(SpiritBeastEntity e, float limbSwing, float limbAmount, float age, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float pulse = Mth.sin(age * 0.15f);
        body.y += pulse * 0.8f;
        float grab = e.getAbilityTicks() > 0 ? 1f : Mth.sin(attackTime * Mth.PI);
        int n = t1.size();
        for (int i = 0; i < n; i++) {
            float a = (float) (Math.PI * 2 * i / n);
            float spread = 0.25f + pulse * 0.25f + grab * 0.6f;
            t1.get(i).xRot = Mth.sin(a) * spread + Mth.sin(age * 0.2f + i) * 0.15f;
            t1.get(i).zRot = -Mth.cos(a) * spread;
            t2.get(i).xRot = Mth.sin(age * 0.25f + i * 0.7f) * 0.4f;
        }
    }
}
