package com.soulcontinent.client.render;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/**
 * Черты зверя, проступающие на теле мастера при выпуске звериной боевой души:
 * уши, хвост, рога, гребень; у растительных душ — венок из лепестков.
 * Белая текстура окрашивается цветом души.
 */
public class SoulAccessoryModel {
    public final ModelPart earsPointy, earsRound, horns, crest, tail, tailLong, crown;

    public SoulAccessoryModel(ModelPart root) {
        earsPointy = root.getChild("ears_pointy");
        earsRound = root.getChild("ears_round");
        horns = root.getChild("horns");
        crest = root.getChild("crest");
        tail = root.getChild("tail");
        tailLong = root.getChild("tail_long");
        crown = root.getChild("crown");
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        // Голова игрока: куб -4..4 по X, -8..0 по Y
        PartDefinition ep = r.addOrReplaceChild("ears_pointy", CubeListBuilder.create(), PartPose.ZERO);
        ep.addOrReplaceChild("l", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -4F, -1F, 3F, 4F, 2F), PartPose.offsetAndRotation(-3F, -8F, 0F, 0F, 0F, -0.35F));
        ep.addOrReplaceChild("r", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.5F, -4F, -1F, 3F, 4F, 2F), PartPose.offsetAndRotation(3F, -8F, 0F, 0F, 0F, 0.35F));
        PartDefinition er = r.addOrReplaceChild("ears_round", CubeListBuilder.create(), PartPose.ZERO);
        er.addOrReplaceChild("l", CubeListBuilder.create().texOffs(10, 0).addBox(-1.5F, -2.5F, -0.5F, 3F, 3F, 1F), PartPose.offset(-3.2F, -8F, 0F));
        er.addOrReplaceChild("r", CubeListBuilder.create().texOffs(10, 0).mirror().addBox(-1.5F, -2.5F, -0.5F, 3F, 3F, 1F), PartPose.offset(3.2F, -8F, 0F));
        PartDefinition h = r.addOrReplaceChild("horns", CubeListBuilder.create(), PartPose.ZERO);
        h.addOrReplaceChild("l", CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F), PartPose.offsetAndRotation(-2.5F, -8F, -1F, -0.5F, 0F, -0.25F));
        h.addOrReplaceChild("r", CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F), PartPose.offsetAndRotation(2.5F, -8F, -1F, -0.5F, 0F, 0.25F));
        r.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(4, 8).addBox(-0.5F, -3F, -4F, 1F, 3F, 8F), PartPose.offset(0F, -8F, 0F));
        // Тело игрока: куб -4..4, 0..12, -2..2
        PartDefinition t = r.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 20).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 7F), PartPose.offsetAndRotation(0F, 10.5F, 2F, -0.7F, 0F, 0F));
        t.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(20, 20).addBox(-1F, -1F, 0F, 2F, 2F, 5F), PartPose.offsetAndRotation(0F, 0F, 6.5F, 0.4F, 0F, 0F));
        PartDefinition tl = r.addOrReplaceChild("tail_long", CubeListBuilder.create().texOffs(0, 30).addBox(-1F, -1F, 0F, 2F, 2F, 9F), PartPose.offsetAndRotation(0F, 10.5F, 2F, -0.3F, 0F, 0F));
        tl.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(22, 30).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 8F), PartPose.offsetAndRotation(0F, 0F, 8.5F, 0.3F, 0F, 0F));
        PartDefinition c = r.addOrReplaceChild("crown", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 8; i++) {
            float a = (float) (Math.PI * 2 * i / 8);
            c.addOrReplaceChild("p" + i, CubeListBuilder.create().texOffs(30, 0).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F),
                    PartPose.offsetAndRotation((float) Math.sin(a) * 4.3F, -7.5F, (float) Math.cos(a) * 4.3F, -0.3F, a, 0F));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }
}
