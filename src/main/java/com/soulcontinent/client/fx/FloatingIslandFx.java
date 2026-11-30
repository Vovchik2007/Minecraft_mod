package com.soulcontinent.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.soulcontinent.client.render.RingDraw;
import com.soulcontinent.network.FxPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Подъём и погружение Парящего города: огромная каменная скала с белыми чертогами выходит из-под земли
 * (или уходит вниз), вокруг — пыль, кольца рун и сияние.
 */
public final class FloatingIslandFx {
    private FloatingIslandFx() {}

    private static final ResourceLocation STONE = new ResourceLocation("textures/block/stone.png");
    private static final ResourceLocation QUARTZ = new ResourceLocation("textures/block/quartz_block_side.png");
    private static final ResourceLocation DEEP = new ResourceLocation("textures/block/deepslate.png");

    public static void render(FxPacket p, PoseStack pose, MultiBufferSource buf, float age, float t, boolean rise) {
        float R = p.scale;
        float k = rise ? ease(t) : 1 - ease(t);
        float depth = 120;
        float offset = -depth * (1 - k);
        // чем выше поднялась скала, тем прозрачнее призрак (настоящие блоки появятся в конце)
        float alpha = rise ? (t < 0.95f ? 1f : (1 - t) * 20) : (t < 0.05f ? t * 20 : 1f);
        pose.pushPose();
        pose.translate(0, offset, 0);
        // каменный конус: стопка цилиндров убывающего радиуса
        int layers = 12;
        for (int i = 0; i < layers; i++) {
            float f = i / (float) layers;
            float rr = R * (float) Math.pow(1 - f, 0.7);
            pose.pushPose();
            pose.translate(0, -f * 48 - 4, 0);
            RingDraw.cylinder(pose, buf.getBuffer(RenderType.entityCutoutNoCull(i > layers - 4 ? DEEP : STONE)), Math.max(1.5f, rr), 4.2f, 0xFFFFFF, alpha, i * 0.37f);
            pose.popPose();
        }
        // верх: белая платформа и дворец
        RingDraw.groundQuad(pose, buf.getBuffer(RenderType.entityCutoutNoCull(QUARTZ)), R, 0xFFFFFF, alpha);
        pose.pushPose();
        RingDraw.cylinder(pose, buf.getBuffer(RenderType.entityCutoutNoCull(QUARTZ)), 9, 10, 0xFFFFFF, alpha, 0);
        pose.translate(0, 10, 0);
        RingDraw.cylinder(pose, buf.getBuffer(RenderType.eyes(RingDraw.BEAM)), 2, 12, 0xFFE070, alpha * 0.9f, age * 0.05f);
        pose.popPose();
        // светящиеся пояса рун по борту
        for (int i = 0; i < 3; i++) {
            pose.pushPose();
            pose.translate(0, -8 - i * 12, 0);
            pose.mulPose(Axis.YP.rotationDegrees(age * (i % 2 == 0 ? 1 : -1)));
            RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), R * (0.9f - i * 0.22f) + 0.3f, 2.2f, p.color, 0.85f * alpha, age * 0.01f);
            pose.popPose();
        }
        pose.popPose();
        // пыль и обломки у земли во время движения
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && t < 0.97f) {
            var r = mc.level.random;
            for (int i = 0; i < 6; i++) {
                double a = r.nextDouble() * Math.PI * 2, rr = R * (0.5 + r.nextDouble() * 0.7);
                mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE, p.x + Math.cos(a) * rr, p.y + offset - 50 + r.nextDouble() * 10,
                        p.z + Math.sin(a) * rr, 0, 0.05, 0);
            }
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, p.x + (r.nextDouble() - 0.5) * R * 2, p.y + offset + r.nextDouble() * 4,
                    p.z + (r.nextDouble() - 0.5) * R * 2, 0, 0.2, 0);
        }
        // ореол-кольцо в небе на месте будущего города
        pose.pushPose();
        pose.translate(0, 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(age * 0.6f));
        RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), R * 1.4f, p.color, 0.6f * (rise ? k : 1 - t));
        pose.popPose();
    }

    private static float ease(float x) {
        x = Mth.clamp(x, 0, 1);
        return x < 0.5f ? 4 * x * x * x : 1 - (float) Math.pow(-2 * x + 2, 3) / 2;
    }
}
