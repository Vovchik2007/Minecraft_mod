package com.soulcontinent.client.render;

import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.entity.SpiritBeastEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Четвероногие звери духа (волк, тигр, бык, медведь).
 * Анимации: шаг по диагоналям, покачивание корпуса, дыхание, взмахи хвоста, укус, рык,
 * прыжок волка, таран быка, вставание медведя на дыбы.
 */
public class QuadBeastModel extends HierarchicalModel<SpiritBeastEntity> {
    private final ModelPart root, body, head, jaw, legFL, legFR, legBL, legBR, tail, tailTip;
    private final BeastSpecies species;
    /** Дополнительные хвосты духовной лисы (их число растёт с возрастом: 1 хвост … 9 хвостов). */
    private final ModelPart[] extraTails = new ModelPart[8];
    private final ModelPart wingL, wingR;

    public QuadBeastModel(ModelPart root, BeastSpecies species) {
        this.root = root;
        this.species = species;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.jaw = head.getChild("jaw");
        this.legFL = root.getChild("leg_fl");
        this.legFR = root.getChild("leg_fr");
        this.legBL = root.getChild("leg_bl");
        this.legBR = root.getChild("leg_br");
        this.tail = root.getChild("tail");
        this.tailTip = tail.getChild("tail_tip");
        // Крылья драконов и единорога (если есть в модели)
        this.wingL = body.hasChild("wing_l") ? body.getChild("wing_l") : null;
        this.wingR = body.hasChild("wing_r") ? body.getChild("wing_r") : null;
        if (species == BeastSpecies.SPIRIT_FOX) {
            for (int i = 0; i < 8; i++) extraTails[i] = root.getChild("tail" + (i + 1));
        }
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(SpiritBeastEntity e, float limbSwing, float limbAmount, float age, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        if (wingL != null && wingR != null) {
            float fl = Mth.sin(age * (limbAmount > 0.3f ? 0.35f : 0.1f)) * (limbAmount > 0.3f ? 0.55f : 0.15f);
            wingL.zRot += fl - 0.2f;
            wingR.zRot -= fl - 0.2f;
        }
        float speed = species == BeastSpecies.ROCK_BULL || species == BeastSpecies.THUNDER_BEAR ? 0.55f : 0.75f;
        float swing = limbSwing * speed;
        float amp = Math.min(limbAmount, 1f) * 1.1f;

        // Походка: диагональные пары, у бегущего зверя — галоп
        boolean gallop = limbAmount > 0.6f && species != BeastSpecies.THUNDER_BEAR;
        if (gallop) {
            legFL.xRot = Mth.cos(swing) * amp;
            legFR.xRot = Mth.cos(swing + 0.4f) * amp;
            legBL.xRot = Mth.cos(swing + Mth.PI) * amp;
            legBR.xRot = Mth.cos(swing + Mth.PI + 0.4f) * amp;
            body.xRot = Mth.sin(swing) * 0.08f * amp;
        } else {
            legFL.xRot = Mth.cos(swing) * amp;
            legBR.xRot = Mth.cos(swing) * amp;
            legFR.xRot = Mth.cos(swing + Mth.PI) * amp;
            legBL.xRot = Mth.cos(swing + Mth.PI) * amp;
        }
        float bob = Mth.abs(Mth.sin(swing)) * amp * 0.8f;
        body.y -= bob;
        head.y -= bob * 0.7f;
        tail.y -= bob;

        // Дыхание
        float breath = Mth.sin(age * 0.08f) * 0.25f;
        body.y += breath;
        head.y += breath * 0.6f;

        // Взгляд
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.8f;
        head.xRot = headPitch * Mth.DEG_TO_RAD * 0.7f + Mth.sin(age * 0.05f) * 0.03f;

        // Хвост
        tail.yRot = Mth.sin(age * 0.12f) * 0.25f + Mth.cos(swing) * 0.2f * amp;
        tail.xRot += Mth.sin(age * 0.07f) * 0.08f - amp * 0.3f;
        tailTip.yRot = Mth.sin(age * 0.12f - 0.8f) * 0.35f;
        tailTip.xRot = 0.25f + Mth.sin(age * 0.09f) * 0.1f;

        // Хвосты лисы: 10 лет — 1 хвост, 100 000 лет — 9 хвостов
        if (extraTails[0] != null) {
            int tails = Math.min(9, 1 + (int) Math.floor((Math.log10(Math.max(10, e.getBeastAge())) - 1) * 2));
            for (int i = 0; i < 8; i++) {
                extraTails[i].visible = i + 1 < tails;
                extraTails[i].yRot += Mth.sin(age * 0.1f + i * 0.7f) * 0.18f;
                extraTails[i].xRot += Mth.sin(age * 0.08f + i) * 0.08f - amp * 0.2f;
            }
        }

        // Укус / удар лапой
        float atk = Mth.sin(this.attackTime * Mth.PI);
        if (this.attackTime > 0) {
            head.xRot += atk * 0.5f;
            head.z -= atk * 2.5f;
            jaw.xRot = atk * 0.9f;
            if (species == BeastSpecies.THUNDER_BEAR || species == BeastSpecies.FLAME_TIGER) {
                legFR.xRot = -atk * 1.4f;
                legFR.y -= atk * 2f;
            }
        }

        // Способности
        float abT = e.getAbilityTicks();
        if (abT > 0) {
            float k = Math.min(1f, abT / 6f);
            switch (species) {
                case MOON_WOLF -> {
                    // Прыжок: лапы вытянуты вперёд-назад, голова вперёд
                    legFL.xRot = -1.1f * k;
                    legFR.xRot = -1.1f * k;
                    legBL.xRot = 1.0f * k;
                    legBR.xRot = 1.0f * k;
                    head.xRot -= 0.3f * k;
                    jaw.xRot = 0.6f * k;
                }
                case FLAME_TIGER -> {
                    // Огненное дыхание: голова вытянута, пасть широко открыта
                    head.xRot = -0.25f * k;
                    jaw.xRot = 1.0f * k;
                    body.xRot = 0.08f * k;
                }
                case ROCK_BULL -> {
                    // Таран: голова опущена, рога вперёд
                    head.xRot = 0.6f * k;
                    head.y += 2f * k;
                    body.xRot = 0.1f * k;
                }
                case THUNDER_BEAR -> {
                    // Встаёт на дыбы и обрушивается
                    float rear = Mth.sin(Math.min(1f, (20 - abT) / 20f) * Mth.PI);
                    body.xRot = -0.9f * rear;
                    body.y -= 3f * rear;
                    head.y -= 6f * rear;
                    head.z += 3f * rear;
                    legFL.xRot = -1.6f * rear;
                    legFR.xRot = -1.6f * rear;
                    legFL.y -= 6f * rear;
                    legFR.y -= 6f * rear;
                    legFL.z += 3f * rear;
                    legFR.z += 3f * rear;
                    jaw.xRot = 0.8f * rear;
                }
                default -> {}
            }
            // Рык (общий для старых зверей) — голова вверх
            if (abT > 14 && species != BeastSpecies.THUNDER_BEAR && species != BeastSpecies.ROCK_BULL) {
                head.xRot -= 0.4f;
                jaw.xRot = Math.max(jaw.xRot, 0.9f);
            }
        }
    }
}
