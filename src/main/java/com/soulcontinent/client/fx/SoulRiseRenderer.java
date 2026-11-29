package com.soulcontinent.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.soulcontinent.client.SoulAvatars;
import com.soulcontinent.client.render.RingDraw;
import com.soulcontinent.network.FxPacket;
import com.soulcontinent.soul.MartialSoul;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/** Пробуждение: над ладонью мастера поднимается и вращается его боевая душа, окружённая кольцом иероглифов. */
final class SoulRiseRenderer {
    private SoulRiseRenderer() {}

    static void render(FxPacket p, PoseStack pose, MultiBufferSource buf, float age, float t, float partial) {
        MartialSoul[] souls = MartialSoul.values();
        MartialSoul soul = souls[Mth.clamp(p.data, 0, souls.length - 1)];
        float rise = Math.min(1, t * 3);
        float fade = t > 0.8f ? (1 - t) / 0.2f : 1;
        pose.pushPose();
        pose.translate(0, 1.6 + rise * 1.4 + Mth.sin(age * 0.1f) * 0.08f, 0);
        pose.mulPose(Axis.YP.rotationDegrees(age * 3f));
        float s = 0.35f + rise * 0.35f;
        SoulAvatars.renderSoul(soul, pose, buf, s, age, fade);
        pose.popPose();
        pose.pushPose();
        pose.translate(0, 1.9 + rise * 1.4, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-age * 2f));
        RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), 1.0f, 0.35f, soul.color, fade, age * 0.01f);
        RingDraw.torus(pose, buf.getBuffer(RenderType.eyes(RingDraw.TUBE)), 1.0f, 0.04f, soul.color, fade, age * 0.05f);
        pose.popPose();
    }
}
