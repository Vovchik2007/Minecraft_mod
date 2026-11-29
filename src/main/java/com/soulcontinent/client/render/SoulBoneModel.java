package com.soulcontinent.client.render;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Видимые кости души на теле мастера. Координаты — относительно частей модели игрока. */
public class SoulBoneModel {
    public final ModelPart crown, ribs, gauntletL, gauntletR, greaveL, greaveR, wingL, wingR, wingTipL, wingTipR, tail, horns, shell;
    public final ModelPart[] spiderLegs = new ModelPart[4];
    public final ModelPart[] spiderLegsLow = new ModelPart[4];
    public final ModelPart[] tailSegs = new ModelPart[3];

    public SoulBoneModel(ModelPart root) {
        crown = root.getChild("crown");
        ribs = root.getChild("ribs");
        gauntletL = root.getChild("gauntlet_l");
        gauntletR = root.getChild("gauntlet_r");
        greaveL = root.getChild("greave_l");
        greaveR = root.getChild("greave_r");
        wingL = root.getChild("wing_l");
        wingR = root.getChild("wing_r");
        wingTipL = wingL.getChild("tip");
        wingTipR = wingR.getChild("tip");
        tail = root.getChild("tail");
        tailSegs[0] = tail;
        tailSegs[1] = tail.getChild("t1");
        tailSegs[2] = tailSegs[1].getChild("t2");
        horns = root.getChild("horns");
        shell = root.getChild("shell");
        for (int i = 0; i < 4; i++) {
            spiderLegs[i] = root.getChild("sleg" + i);
            spiderLegsLow[i] = spiderLegs[i].getChild("low");
        }
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        // Голова игрока: -4..4, -8..0, -4..4. Костяной венец из шипов + камень во лбу
        PartDefinition crown = r.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -8.6F, -4.5F, 9F, 1F, 1F)
                .texOffs(0, 0).addBox(-4.5F, -8.6F, 3.5F, 9F, 1F, 1F)
                .texOffs(0, 0).addBox(-4.5F, -8.6F, -3.5F, 1F, 1F, 7F)
                .texOffs(0, 0).addBox(3.5F, -8.6F, -3.5F, 1F, 1F, 7F)
                .texOffs(40, 0).addBox(-1F, -8.0F, -4.8F, 2F, 2F, 1F), PartPose.ZERO);
        for (int i = 0; i < 8; i++) {
            float a = (float) (Math.PI * 2 * i / 8);
            float h = i % 2 == 0 ? 3F : 2F;
            crown.addOrReplaceChild("spike" + i, CubeListBuilder.create().texOffs(0, 4).addBox(-0.5F, -h, -0.5F, 1F, h, 1F),
                    PartPose.offsetAndRotation((float) Math.sin(a) * 4.2F, -8.4F, (float) -Math.cos(a) * 4.2F, (float) -Math.cos(a) * 0.3F, 0F, (float) Math.sin(a) * 0.3F));
        }
        // Тело: -4..4, 0..12, -2..2. Рёбра спереди, позвоночник сзади
        CubeListBuilder ribs = CubeListBuilder.create();
        for (int i = 0; i < 4; i++) ribs.texOffs(0, 8).addBox(-4.3F, 2.5F + i * 2.2F, -2.6F, 8.6F, 1F, 1F);
        ribs.texOffs(20, 8).addBox(-0.6F, 1.5F, -2.9F, 1.2F, 9F, 1F);
        ribs.texOffs(20, 8).addBox(-0.7F, 0.5F, 2.0F, 1.4F, 11F, 1F);
        r.addOrReplaceChild("ribs", ribs, PartPose.ZERO);
        // Руки: правая -3..1, левая -1..3 (по X), -2..10 по Y
        r.addOrReplaceChild("gauntlet_r", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3.5F, 4F, -2.5F, 5F, 6F, 5F)
                .texOffs(0, 4).addBox(-4.3F, -2.5F, -0.5F, 1F, 3F, 1F)
                .texOffs(0, 4).addBox(-4.0F, 6F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        r.addOrReplaceChild("gauntlet_l", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-1.5F, 4F, -2.5F, 5F, 6F, 5F)
                .texOffs(0, 4).addBox(3.3F, -2.5F, -0.5F, 1F, 3F, 1F)
                .texOffs(0, 4).addBox(3.0F, 6F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
        // Ноги: -2..2, 0..12
        r.addOrReplaceChild("greave_r", CubeListBuilder.create()
                .texOffs(20, 16).addBox(-2.5F, 5F, -2.5F, 5F, 6F, 5F)
                .texOffs(0, 4).addBox(-0.5F, 3F, -3.2F, 1F, 2F, 1F), PartPose.ZERO);
        r.addOrReplaceChild("greave_l", CubeListBuilder.create()
                .texOffs(20, 16).addBox(-2.5F, 5F, -2.5F, 5F, 6F, 5F)
                .texOffs(0, 4).addBox(-0.5F, 3F, -3.2F, 1F, 2F, 1F), PartPose.ZERO);
        // Крылья (за спиной): костяная рама + перьевая перепонка
        PartDefinition wl = r.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(0, 28).addBox(0F, -1F, -0.5F, 12F, 1F, 1F)
                .texOffs(0, 32).addBox(0F, 0F, 0F, 12F, 12F, 0.5F), PartPose.offsetAndRotation(1.5F, 2F, 2.5F, 0F, -0.4F, -0.3F));
        wl.addOrReplaceChild("tip", CubeListBuilder.create()
                .texOffs(0, 28).addBox(0F, -1F, -0.5F, 10F, 1F, 1F)
                .texOffs(26, 32).addBox(0F, 0F, 0F, 10F, 14F, 0.5F), PartPose.offset(12F, 0F, 0F));
        PartDefinition wr = r.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-12F, -1F, -0.5F, 12F, 1F, 1F)
                .texOffs(0, 32).mirror().addBox(-12F, 0F, 0F, 12F, 12F, 0.5F), PartPose.offsetAndRotation(-1.5F, 2F, 2.5F, 0F, 0.4F, 0.3F));
        wr.addOrReplaceChild("tip", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-10F, -1F, -0.5F, 10F, 1F, 1F)
                .texOffs(26, 32).mirror().addBox(-10F, 0F, 0F, 10F, 14F, 0.5F), PartPose.offset(-12F, 0F, 0F));
        // Паучьи лапы со спины
        for (int i = 0; i < 4; i++) {
            boolean left = i < 2;
            float sx = left ? 1 : -1;
            float y = 3F + (i % 2) * 4F;
            PartDefinition leg = r.addOrReplaceChild("sleg" + i, CubeListBuilder.create().texOffs(0, 48).addBox(left ? 0F : -9F, -0.5F, -0.5F, 9F, 1F, 1F),
                    PartPose.offsetAndRotation(sx * 2F, y, 2.2F, 0F, sx * -0.6F, sx * -0.6F));
            leg.addOrReplaceChild("low", CubeListBuilder.create().texOffs(0, 48).addBox(left ? 0F : -10F, -0.5F, -0.5F, 10F, 1F, 1F)
                            .texOffs(0, 4).addBox(left ? 9.5F : -10.5F, -0.5F, -0.5F, 1F, 2F, 1F),
                    PartPose.offsetAndRotation(left ? 9F : -9F, 0F, 0F, 0F, 0F, sx * 1.3F));
        }
        // Хвост из трёх сегментов
        PartDefinition t0 = r.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 52).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F),
                PartPose.offsetAndRotation(0F, 11F, 2F, -0.6F, 0F, 0F));
        PartDefinition t1 = t0.addOrReplaceChild("t1", CubeListBuilder.create().texOffs(0, 52).addBox(-1F, -1F, 0F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, 0F, 5.5F, 0.3F, 0F, 0F));
        t1.addOrReplaceChild("t2", CubeListBuilder.create().texOffs(0, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F)
                .texOffs(0, 4).addBox(-1F, -1F, 5F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 0F, 5.5F, 0.3F, 0F, 0F));
        // Рога
        PartDefinition horns = r.addOrReplaceChild("horns", CubeListBuilder.create(), PartPose.ZERO);
        horns.addOrReplaceChild("l", CubeListBuilder.create().texOffs(0, 4).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F).texOffs(0, 4).addBox(-0.5F, -7F, 1F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-3F, -8F, -1F, -0.4F, 0F, -0.4F));
        horns.addOrReplaceChild("r", CubeListBuilder.create().texOffs(0, 4).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F).texOffs(0, 4).addBox(-0.5F, -7F, 1F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(3F, -8F, -1F, -0.4F, 0F, 0.4F));
        // Панцирь на спине
        r.addOrReplaceChild("shell", CubeListBuilder.create()
                .texOffs(30, 48).addBox(-5F, 0F, 2F, 10F, 11F, 3F)
                .texOffs(0, 4).addBox(-3F, 1F, 5F, 1F, 2F, 1F).texOffs(0, 4).addBox(2F, 1F, 5F, 1F, 2F, 1F)
                .texOffs(0, 4).addBox(-0.5F, 4F, 5F, 1F, 3F, 1F).texOffs(0, 4).addBox(-3F, 7F, 5F, 1F, 2F, 1F).texOffs(0, 4).addBox(2F, 7F, 5F, 1F, 2F, 1F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
