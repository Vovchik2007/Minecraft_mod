package com.soulcontinent.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.soulcontinent.entity.SoulRingEntity;
import com.soulcontinent.soul.RingAge;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Свободное кольцо души над телом убитого зверя. Медленно вращается и покачивается;
 * при поглощении сжимается, ускоряется и скользит вверх-вниз вдоль тела мастера.
 */
public class SoulRingRenderer extends EntityRenderer<SoulRingEntity> {
    public SoulRingRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0;
    }

    @Override
    public void render(SoulRingEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        int age = e.getRingAge();
        int tier = RingAge.tier(age);
        float t = e.tickCount + partial;
        boolean absorbing = e.getAbsorber() >= 0;
        float k = Mth.clamp((e.absorbAnim + (absorbing ? partial : 0)) / 60f, 0, 1);
        float radius = Mth.lerp(k, 1.0f + tier * 0.18f, 0.75f);
        float width = 0.16f + tier * 0.03f;
        float fade = e.fade(partial);
        float flicker = fade < 1f ? (0.6f + 0.4f * Mth.sin(t * 0.8f)) : 1f;
        float alpha = 0.95f * fade * flicker;

        pose.pushPose();
        if (absorbing) {
            // Скольжение по телу: от ног до головы
            float slide = Mth.sin(t * 0.12f) * 0.8f;
            pose.translate(0, slide, 0);
        } else {
            pose.translate(0, Mth.sin(t * 0.05f) * 0.15f, 0);
            pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(t * 0.03f) * 8f));
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.cos(t * 0.027f) * 8f));
        }
        float spinSpeed = absorbing ? 0.08f + k * 0.2f : 0.015f;
        RingDraw.soulRing(pose, buf, radius, width, RingAge.color(age), RingAge.glowColor(age), alpha, t * spinSpeed);
        // 100000-летнее кольцо — второй, внешний пылающий контур
        if (tier >= 4) {
            RingDraw.annulus(pose, buf.getBuffer(net.minecraft.client.renderer.RenderType.eyes(RingDraw.RING_GLOW)),
                    radius * 1.25f, width * 0.8f, 0xFFB040, alpha * (0.5f + 0.3f * Mth.sin(t * 0.2f)), -t * 0.03f, 0f);
        }
        if (RingAge.golden(age)) {
            // Кольцо миллиона лет: золотое, с огненно-алыми прожилками, тройным поясом рун и короной лучей
            var eyes = buf.getBuffer(net.minecraft.client.renderer.RenderType.eyes(RingDraw.GLYPHS));
            RingDraw.glyphBand(pose, eyes, radius * 1.18f, 0.3f, 0xFF5020, alpha, t * 0.03f);
            RingDraw.glyphBand(pose, eyes, radius * 0.86f, 0.2f, 0xFFF2A0, alpha, -t * 0.04f);
            RingDraw.annulus(pose, buf.getBuffer(net.minecraft.client.renderer.RenderType.eyes(RingDraw.RING_GLOW)), radius * 1.6f, width * 1.6f, 0xFFB000,
                    alpha * (0.6f + 0.3f * Mth.sin(t * 0.2f)), t * 0.02f, 0f);
            for (int ray = 0; ray < 12; ray++) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(ray * 30 + t * 1.5f));
                pose.translate(radius * 1.3f, 0, 0);
                pose.mulPose(Axis.ZP.rotationDegrees(90));
                RingDraw.beam(pose, buf.getBuffer(net.minecraft.client.renderer.RenderType.eyes(RingDraw.BEAM)), 0.6f + 0.25f * Mth.sin(t * 0.3f + ray), 0.06f, 0xFFD040, alpha, t * 0.1f);
                pose.popPose();
            }
        }
        com.soulcontinent.entity.Mutation mu = com.soulcontinent.entity.Mutation.ofSpecies(e.getSpecies());
        if (mu != com.soulcontinent.entity.Mutation.NONE) {
            // Кольцо мутанта: второй пояс иероглифов цвета мутации и пульсирующий ореол
            RingDraw.glyphBand(pose, buf.getBuffer(net.minecraft.client.renderer.RenderType.eyes(RingDraw.GLYPHS)), radius * 1.12f, 0.22f, mu.color, alpha, -t * 0.02f);
            RingDraw.annulus(pose, buf.getBuffer(net.minecraft.client.renderer.RenderType.eyes(RingDraw.RING_GLOW)),
                    radius * 1.4f, width * 0.6f, mu.color, alpha * (0.5f + 0.4f * Mth.sin(t * 0.25f)), t * 0.05f, 0f);
        }
        pose.popPose();
        super.render(e, yaw, partial, pose, buf, light);
    }

    @Override
    public ResourceLocation getTextureLocation(SoulRingEntity e) {
        return RingDraw.RING;
    }
}
