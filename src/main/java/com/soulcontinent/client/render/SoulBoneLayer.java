package com.soulcontinent.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.soulcontinent.SoulContinent;
import com.soulcontinent.client.ClientSoulCache;
import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.soul.RingAge;
import com.soulcontinent.soul.SoulBoneType;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Кости души, слившиеся с телом: видны всегда, ярче светятся при выпущенной боевой душе. */
public class SoulBoneLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEX = SoulContinent.id("textures/entity/soul_bones.png");
    private static final ResourceLocation GLOW = SoulContinent.id("textures/entity/soul_bones_glow.png");
    private final SoulBoneModel m;

    public SoulBoneLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, ModelPart root) {
        super(parent);
        this.m = new SoulBoneModel(root);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer p, float limbSwing, float limbAmount,
                       float partial, float age, float headYaw, float headPitch) {
        ClientSoulCache.Visual v = ClientSoulCache.get(p.getId());
        if (v == null || v.boneSpecies.length == 0 || p.isInvisible()) return;
        PlayerModel<AbstractClientPlayer> pm = getParentModel();
        VertexConsumer solid = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        VertexConsumer glow = buf.getBuffer(RenderType.eyes(GLOW));
        float pulse = (v.released ? 0.9f : 0.45f) + 0.1f * Mth.sin(age * 0.15f);

        for (SoulBoneType t : SoulBoneType.values()) {
            if (!v.hasBone(t)) continue;
            int boneAge = v.boneAges[t.ordinal()];
            int gc = RingAge.glowColor(boneAge);
            float gr = ((gc >> 16) & 255) / 255f * pulse, gg = ((gc >> 8) & 255) / 255f * pulse, gb = (gc & 255) / 255f * pulse;
            // 100 000 лет — золотистые кости
            float tint = boneAge >= 100000 ? 0.85f : 1f;
            ModelPart host;
            ModelPart part;
            switch (t) {
                case HEAD -> { host = pm.head; part = m.crown; }
                case TORSO -> { host = pm.body; part = m.ribs; }
                case LEFT_ARM -> { host = pm.leftArm; part = m.gauntletL; }
                case RIGHT_ARM -> { host = pm.rightArm; part = m.gauntletR; }
                case LEFT_LEG -> { host = pm.leftLeg; part = m.greaveL; }
                case RIGHT_LEG -> { host = pm.rightLeg; part = m.greaveR; }
                default -> { host = null; part = null; }
            }
            if (t == SoulBoneType.EXTERNAL) {
                BeastSpecies sp = v.boneSpecies(t);
                // внешняя кость принимает облик и цвет зверя-источника; светится его цветом
                int sc = sp == null ? 0xFFFFFF : sp.color;
                float sr = ((sc >> 16) & 255) / 255f, sg = ((sc >> 8) & 255) / 255f, sb = (sc & 255) / 255f;
                float big = sp != null && (sp.name().contains("DRAGON") || sp.name().contains("PHOENIX")) ? 1.35f : 1f;
                pose.pushPose();
                if (big != 1f) { pose.translate(0, 0.2, 0); pose.scale(big, big, big); }
                renderExternal(sp == null ? BeastSpecies.External.TAIL : sp.external, pose, solid, glow, light, p, pm, limbSwing, limbAmount, age,
                        sr * 0.6f + 0.4f, sr * pulse, sg * pulse, sb * pulse, sg * 0.6f + 0.4f, sb * 0.6f + 0.4f);
                pose.popPose();
                continue;
            }
            pose.pushPose();
            host.translateAndRotate(pose);
            part.render(pose, solid, light, OverlayTexture.NO_OVERLAY, 1f, tint, tint * 0.92f, 1f);
            part.render(pose, glow, 0xF000F0, OverlayTexture.NO_OVERLAY, gr, gg, gb, 1f);
            pose.popPose();
        }
    }

    private void renderExternal(BeastSpecies.External ext, PoseStack pose, VertexConsumer solid, VertexConsumer glow, int light,
                                AbstractClientPlayer p, PlayerModel<AbstractClientPlayer> pm, float limbSwing, float limbAmount, float age,
                                float tr, float gr, float gg, float gb, float tg, float tb) {
        float tint = tg;
        boolean airborne = !p.onGround() || p.getAbilities().flying;
        ModelPart[] parts;
        switch (ext) {
            case WINGS -> {
                if (airborne) {
                    float flap = Mth.sin(age * (p.getAbilities().flying ? 0.35f : 0.6f));
                    m.wingL.yRot = -0.2f + flap * 0.15f;
                    m.wingR.yRot = 0.2f - flap * 0.15f;
                    m.wingL.zRot = -0.1f + flap * 0.7f;
                    m.wingR.zRot = 0.1f - flap * 0.7f;
                    m.wingTipL.zRot = Mth.sin(age * 0.35f - 0.7f) * 0.4f;
                    m.wingTipR.zRot = -Mth.sin(age * 0.35f - 0.7f) * 0.4f;
                } else {
                    // Сложены за спиной
                    m.wingL.yRot = -1.25f;
                    m.wingR.yRot = 1.25f;
                    m.wingL.zRot = -0.5f + Mth.sin(age * 0.05f) * 0.03f;
                    m.wingR.zRot = 0.5f;
                    m.wingTipL.zRot = 0.3f;
                    m.wingTipR.zRot = -0.3f;
                }
                parts = new ModelPart[]{m.wingL, m.wingR};
            }
            case LEGS -> {
                for (int i = 0; i < 4; i++) {
                    float ph = Mth.sin(age * 0.15f + i * 1.6f + limbSwing * 0.8f);
                    float sx = i < 2 ? 1 : -1;
                    m.spiderLegs[i].yRot = sx * (-0.6f + ph * 0.2f);
                    m.spiderLegs[i].zRot = sx * (-0.6f + ph * 0.15f);
                }
                parts = m.spiderLegs;
            }
            case TAIL -> {
                float sw = Mth.sin(age * 0.12f) * 0.4f + Mth.cos(limbSwing * 0.6f) * 0.3f * limbAmount;
                m.tailSegs[0].yRot = sw;
                m.tailSegs[1].yRot = sw * 0.8f;
                m.tailSegs[2].yRot = sw * 0.6f;
                m.tailSegs[0].xRot = -0.6f + limbAmount * 0.3f;
                parts = new ModelPart[]{m.tail};
            }
            case HORNS -> {
                pose.pushPose();
                pm.head.translateAndRotate(pose);
                m.horns.render(pose, solid, light, OverlayTexture.NO_OVERLAY, tr, tg, tb, 1f);
                m.horns.render(pose, glow, 0xF000F0, OverlayTexture.NO_OVERLAY, gr, gg, gb, 1f);
                pose.popPose();
                return;
            }
            default -> parts = new ModelPart[]{m.shell};
        }
        pose.pushPose();
        pm.body.translateAndRotate(pose);
        for (ModelPart part : parts) {
            part.render(pose, solid, light, OverlayTexture.NO_OVERLAY, tr, tg, tb, 1f);
            part.render(pose, glow, 0xF000F0, OverlayTexture.NO_OVERLAY, gr, gg, gb, 1f);
        }
        pose.popPose();
    }
}
