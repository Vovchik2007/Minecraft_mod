package com.soulcontinent.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.soulcontinent.SoulContinent;
import com.soulcontinent.client.render.RingDraw;
import com.soulcontinent.network.FxPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Эффекты высокого качества для всех навыков: огненно-энергетические спиральные ленты вокруг мастера
 * (как вихрь на видео), вспышка ядра, волны-кольца и короткая вспышка экрана у самого мастера.
 */
public final class SkillFxPlus {
    private SkillFxPlus() {}

    public static final ResourceLocation RIBBON = SoulContinent.id("textures/effect/ribbon.png");
    public static final ResourceLocation SMOKE = SoulContinent.id("textures/effect/smoke.png");
    private static final int FULL = 0xF000F0;

    private static int flashColor;
    private static long flashStart = -1000;
    private static float flashStrength;

    /** Спиральный вихрь при касте: 3 ленты закручиваются вверх и расходятся. */
    public static void spiral(FxPacket p, PoseStack pose, MultiBufferSource buf, float age, float t) {
        float r0 = Math.max(0.8f, p.scale);
        float fade = t < 0.15f ? t / 0.15f : 1 - (t - 0.15f) / 0.85f;
        fade = Mth.clamp(fade, 0, 1);
        VertexConsumer vc = buf.getBuffer(RenderType.eyes(RIBBON));
        for (int k = 0; k < 3; k++) {
            float phase = k * Mth.TWO_PI / 3 + age * 0.22f;
            float rad = r0 * (0.6f + t * 0.9f);
            helix(pose, vc, rad, 2.6f + t * 1.5f, 1.6f, p.color, fade * 0.9f, phase, 0.35f + r0 * 0.08f, age * 0.03f);
        }
        // тонкие белые нити внутри
        helix(pose, vc, r0 * 0.45f, 2.4f, 2.2f, 0xFFFFFF, fade * 0.5f, -age * 0.3f, 0.12f, age * 0.05f);
        // вспышка ядра и волна по земле
        if (t < 0.35f) {
            float k = 1 - t / 0.35f;
            pose.pushPose();
            pose.translate(0, 1.0, 0);
            pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
            RingDraw.billboard(pose, buf.getBuffer(RenderType.eyes(RingDraw.ORB)), 1.4f + r0 * 0.4f, p.color, k);
            RingDraw.billboard(pose, buf.getBuffer(RenderType.eyes(RingDraw.ORB)), 0.6f + r0 * 0.15f, 0xFFFFFF, k);
            pose.popPose();
        }
        RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), r0 * (0.5f + t * 2.6f), 0.4f + r0 * 0.1f, p.color, fade * 0.8f, age * 0.02f, 0.05f);
        RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), r0 * (0.3f + t * 1.6f), 0.2f, 0xFFFFFF, fade * 0.5f, -age * 0.03f, 0.08f);
    }

    /** Лента-спираль: radius, height, turns, ширина ленты. */
    public static void helix(PoseStack pose, VertexConsumer vc, float radius, float height, float turns, int color, float alpha, float phase, float width, float uOff) {
        int seg = 40;
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        for (int i = 0; i < seg; i++) {
            float f0 = (float) i / seg, f1 = (float) (i + 1) / seg;
            float a0 = phase + f0 * turns * Mth.TWO_PI, a1 = phase + f1 * turns * Mth.TWO_PI;
            float y0 = f0 * height, y1 = f1 * height;
            float rr0 = radius * (1 - f0 * 0.35f), rr1 = radius * (1 - f1 * 0.35f);
            float w0 = width * Mth.sin(f0 * Mth.PI), w1 = width * Mth.sin(f1 * Mth.PI);
            float al0 = alpha * Mth.sin(f0 * Mth.PI), al1 = alpha * Mth.sin(f1 * Mth.PI);
            float x0 = Mth.cos(a0) * rr0, z0 = Mth.sin(a0) * rr0, x1 = Mth.cos(a1) * rr1, z1 = Mth.sin(a1) * rr1;
            float u0 = f0 + uOff, u1 = f1 + uOff;
            v(vc, m, n, x0, y0 - w0, z0, u0, 1, r, g, b, al0);
            v(vc, m, n, x1, y1 - w1, z1, u1, 1, r, g, b, al1);
            v(vc, m, n, x1, y1 + w1, z1, u1, 0, r, g, b, al1);
            v(vc, m, n, x0, y0 + w0, z0, u0, 0, r, g, b, al0);
        }
    }

    private static void v(VertexConsumer vc, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float vv, float r, float g, float b, float a) {
        vc.vertex(m, x, y, z).color(r, g, b, a).uv(u, vv).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(n, 0, 1, 0).endVertex();
    }

    /** Вспышка экрана у мастера (сильные навыки). */
    public static void flash(int color, float strength) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        flashColor = color & 0xFFFFFF;
        flashStart = mc.level.getGameTime();
        flashStrength = strength;
    }

    public static void renderHud(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float t = (mc.level.getGameTime() - flashStart + partial) / 10f;
        if (t < 0 || t > 1) return;
        float a = (1 - t) * (1 - t) * flashStrength;
        int w = g.guiWidth(), h = g.guiHeight();
        g.fill(0, 0, w, h, ((int) (a * 120) << 24) | flashColor);
        // мягкая виньетка цвета навыка
        int edge = (int) (Math.min(w, h) * 0.18f);
        for (int i = 0; i < edge; i += 4) {
            int al = (int) (a * 90 * (1 - i / (float) edge));
            int c = (al << 24) | flashColor;
            g.fill(0, i, w, i + 4, c);
            g.fill(0, h - i - 4, w, h - i, c);
        }
    }
}
