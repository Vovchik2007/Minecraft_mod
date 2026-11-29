package com.soulcontinent.client.render;

import com.soulcontinent.entity.SpiritBeastEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Нефритовый змей: 10 сегментов ползут синусоидой, при способности змей поднимает голову как кобра,
 * раскрывает капюшон и пасть.
 */
public class SerpentBeastModel extends HierarchicalModel<SpiritBeastEntity> {
    private static final int N = 10;
    private final ModelPart root, head, jaw, frill;
    private final ModelPart[] seg = new ModelPart[N];

    public SerpentBeastModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.jaw = head.getChild("jaw");
        this.frill = head.getChild("frill");
        for (int i = 0; i < N; i++) seg[i] = root.getChild("seg" + i);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(SpiritBeastEntity e, float limbSwing, float limbAmount, float age, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float move = Math.min(limbAmount, 1f);
        float phase = limbSwing * 0.9f + age * 0.06f;
        float ampX = 1.2f + move * 2.2f;
        int ab = e.getAbilityTicks();
        float rear = ab > 0 ? Math.min(1f, ab / 4f) : 0f;
        float atk = Mth.sin(attackTime * Mth.PI);

        float prevX = 0;
        for (int i = 0; i < N; i++) {
            float t = (float) i / N;
            float x = Mth.sin(phase - i * 0.75f) * ampX * (0.35f + t);
            seg[i].x = x;
            float nextX = Mth.sin(phase - (i + 1) * 0.75f) * ampX * (0.35f + (float) (i + 1) / N);
            seg[i].yRot = (float) Math.atan2(nextX - x, 6.0);
            // Передние сегменты поднимаются, когда змей встаёт в стойку
            if (i < 3) {
                float lift = rear * (3 - i) * 3.5f + atk * (3 - i) * 1.2f;
                seg[i].y -= lift;
                seg[i].xRot = -rear * 0.5f;
            }
            if (i == 0) prevX = x;
        }
        head.x = prevX;
        head.y -= rear * 12f + atk * 3f;
        head.z += rear * 2f;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD + Mth.sin(phase + 0.75f) * 0.15f;
        head.xRot = headPitch * Mth.DEG_TO_RAD + rear * 0.3f;
        jaw.xRot = Math.max(rear * 0.9f, atk * 1.0f) + Mth.sin(age * 0.3f) * 0.03f;
        frill.yRot = 0;
        frill.xRot = -0.2f - rear * 0.6f;
        // Мелькание языком
        if (((int) age / 30) % 3 == 0) jaw.xRot = Math.max(jaw.xRot, 0.15f);
    }
}
