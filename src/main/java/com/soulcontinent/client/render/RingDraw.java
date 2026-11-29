package com.soulcontinent.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.soulcontinent.SoulContinent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Рисование колец души, кругов доменов и светящихся сфер. */
public final class RingDraw {
    private RingDraw() {}

    public static final ResourceLocation RING = SoulContinent.id("textures/effect/ring.png");
    public static final ResourceLocation RING_GLOW = SoulContinent.id("textures/effect/ring_glow.png");
    public static final ResourceLocation ORB = SoulContinent.id("textures/effect/orb.png");
    public static final ResourceLocation CIRCLE = SoulContinent.id("textures/effect/domain_circle.png");
    public static final ResourceLocation WALL = SoulContinent.id("textures/effect/domain_wall.png");
    public static final ResourceLocation GLYPHS = SoulContinent.id("textures/effect/glyphs.png");
    public static final ResourceLocation TUBE = SoulContinent.id("textures/effect/ring_tube.png");
    public static final ResourceLocation SLASH = SoulContinent.id("textures/effect/slash.png");
    public static final ResourceLocation BEAM = SoulContinent.id("textures/effect/beam.png");
    public static final ResourceLocation SHELL = SoulContinent.id("textures/effect/sphere.png");
    private static final int FULL = 0xF000F0;

    /**
     * Полное кольцо души: тёмное/цветное ядро + аддитивный ореол.
     * @param color   цвет ядра (у чёрных колец — почти чёрный)
     * @param glow    цвет свечения кромки
     * @param spin    поворот текстуры по окружности (руны бегут по кольцу)
     */
    public static void soulRing(PoseStack pose, MultiBufferSource buf, float radius, float width, int color, int glow, float alpha, float spin) {
        // 1) объёмное ядро кольца (тор) с бегущим узором
        torus(pose, buf.getBuffer(RenderType.entityTranslucentEmissive(TUBE)), radius, width * 0.42f, color, alpha, spin * 2f);
        // 2) светящаяся оболочка
        torus(pose, buf.getBuffer(RenderType.eyes(TUBE)), radius, width * 0.62f, glow, alpha * 0.55f, -spin);
        // 3) плоский ореол
        annulus(pose, buf.getBuffer(RenderType.eyes(RING_GLOW)), radius, width * 2.6f, glow, alpha * 0.5f, -spin * 0.5f, 0f);
        // 4) пояс иероглифов, вращающийся навстречу кольцу
        glyphBand(pose, buf.getBuffer(RenderType.eyes(GLYPHS)), radius, width * 1.5f, glow, alpha * 0.95f, -spin * 0.7f);
    }

    /** Тор (объёмное кольцо): major — радиус кольца, minor — толщина трубки. */
    public static void torus(PoseStack pose, VertexConsumer vc, float major, float minor, int color, float alpha, float uOffset) {
        int seg = Math.max(32, (int) (major * 36));
        int sides = 8;
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        float uRepeat = Math.max(3, Math.round(major * 6));
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
            for (int j = 0; j < sides; j++) {
                double b0 = Math.PI * 2 * j / sides, b1 = Math.PI * 2 * (j + 1) / sides;
                float u0 = (float) i / seg * uRepeat + uOffset, u1 = (float) (i + 1) / seg * uRepeat + uOffset;
                float v0 = (float) j / sides, v1 = (float) (j + 1) / sides;
                tv(vc, m, n, a0, b0, major, minor, u0, v0, r, g, b, alpha);
                tv(vc, m, n, a1, b0, major, minor, u1, v0, r, g, b, alpha);
                tv(vc, m, n, a1, b1, major, minor, u1, v1, r, g, b, alpha);
                tv(vc, m, n, a0, b1, major, minor, u0, v1, r, g, b, alpha);
            }
        }
    }

    private static void tv(VertexConsumer vc, Matrix4f m, Matrix3f n, double a, double bb, float major, float minor, float u, float v, float r, float g, float b, float al) {
        float cx = (float) Math.cos(a), cz = (float) Math.sin(a);
        float cb = (float) Math.cos(bb), sb = (float) Math.sin(bb);
        float rr = major + minor * cb;
        float x = cx * rr, y = minor * sb, z = cz * rr;
        vc.vertex(m, x, y, z).color(r, g, b, al).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(n, cx * cb, sb, cz * cb).endVertex();
    }

    /** Вертикальный пояс иероглифов вокруг кольца (видно с обеих сторон). */
    public static void glyphBand(PoseStack pose, VertexConsumer vc, float radius, float height, int color, float alpha, float uOffset) {
        int seg = Math.max(32, (int) (radius * 36));
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        // Один иероглиф ≈ height по ширине; текстура содержит 16 иероглифов
        float glyphs = (float) (Math.PI * 2 * radius / height);
        float uRepeat = Math.max(4, Math.round(glyphs)) / 16f;
        float h = height / 2;
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
            float x0 = (float) Math.cos(a0) * radius, z0 = (float) Math.sin(a0) * radius;
            float x1 = (float) Math.cos(a1) * radius, z1 = (float) Math.sin(a1) * radius;
            float u0 = (float) i / seg * uRepeat + uOffset, u1 = (float) (i + 1) / seg * uRepeat + uOffset;
            v(vc, m, n, x0, -h, z0, u0, 1, r, g, b, alpha);
            v(vc, m, n, x1, -h, z1, u1, 1, r, g, b, alpha);
            v(vc, m, n, x1, h, z1, u1, 0, r, g, b, alpha);
            v(vc, m, n, x0, h, z0, u0, 0, r, g, b, alpha);
            v(vc, m, n, x0, h, z0, u0, 0, r, g, b, alpha);
            v(vc, m, n, x1, h, z1, u1, 0, r, g, b, alpha);
            v(vc, m, n, x1, -h, z1, u1, 1, r, g, b, alpha);
            v(vc, m, n, x0, -h, z0, u0, 1, r, g, b, alpha);
        }
    }

    /** Сфера (оболочка щита/ударной волны). */
    public static void sphere(PoseStack pose, VertexConsumer vc, float radius, int color, float alpha, float uOffset) {
        int lat = 12, lon = 24;
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        for (int i = 0; i < lat; i++) {
            double t0 = Math.PI * i / lat - Math.PI / 2, t1 = Math.PI * (i + 1) / lat - Math.PI / 2;
            for (int j = 0; j < lon; j++) {
                double p0 = Math.PI * 2 * j / lon, p1 = Math.PI * 2 * (j + 1) / lon;
                sv(vc, m, n, t0, p0, radius, (float) j / lon * 2 + uOffset, (float) i / lat, r, g, b, alpha);
                sv(vc, m, n, t0, p1, radius, (float) (j + 1) / lon * 2 + uOffset, (float) i / lat, r, g, b, alpha);
                sv(vc, m, n, t1, p1, radius, (float) (j + 1) / lon * 2 + uOffset, (float) (i + 1) / lat, r, g, b, alpha);
                sv(vc, m, n, t1, p0, radius, (float) j / lon * 2 + uOffset, (float) (i + 1) / lat, r, g, b, alpha);
            }
        }
    }

    private static void sv(VertexConsumer vc, Matrix4f m, Matrix3f n, double t, double p, float rad, float u, float v, float r, float g, float b, float a) {
        float x = (float) (Math.cos(t) * Math.cos(p)), y = (float) Math.sin(t), z = (float) (Math.cos(t) * Math.sin(p));
        vc.vertex(m, x * rad, y * rad, z * rad).color(r, g, b, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(n, x, y, z).endVertex();
    }

    /** Луч-цилиндр вдоль оси +Z длиной len. */
    public static void beam(PoseStack pose, VertexConsumer vc, float len, float radius, int color, float alpha, float vOffset) {
        int sides = 10;
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        for (int j = 0; j < sides; j++) {
            double a0 = Math.PI * 2 * j / sides, a1 = Math.PI * 2 * (j + 1) / sides;
            float x0 = (float) Math.cos(a0) * radius, y0 = (float) Math.sin(a0) * radius;
            float x1 = (float) Math.cos(a1) * radius, y1 = (float) Math.sin(a1) * radius;
            float u0 = (float) j / sides, u1 = (float) (j + 1) / sides;
            v(vc, m, n, x0, y0, 0, u0, vOffset, r, g, b, alpha);
            v(vc, m, n, x1, y1, 0, u1, vOffset, r, g, b, alpha);
            v(vc, m, n, x1 * 0.6f, y1 * 0.6f, len, u1, vOffset + len / 4, r, g, b, alpha * 0.4f);
            v(vc, m, n, x0 * 0.6f, y0 * 0.6f, len, u0, vOffset + len / 4, r, g, b, alpha * 0.4f);
        }
    }

    /** Дуга-полумесяц (след удара) в плоскости XZ, открыта по +Z: от angle0 до angle1. */
    public static void arc(PoseStack pose, VertexConsumer vc, float radius, float width, float angle0, float angle1, int color, float alpha) {
        int seg = 24;
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        for (int i = 0; i < seg; i++) {
            float t0 = (float) i / seg, t1 = (float) (i + 1) / seg;
            double a0 = angle0 + (angle1 - angle0) * t0, a1 = angle0 + (angle1 - angle0) * t1;
            // толщина серпа: максимум в середине
            float w0 = width * (float) Math.sin(Math.PI * t0), w1 = width * (float) Math.sin(Math.PI * t1);
            float ri0 = radius - w0, ri1 = radius - w1;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float al0 = alpha * (0.3f + 0.7f * t0), al1 = alpha * (0.3f + 0.7f * t1);
            v(vc, m, n, s0 * ri0, 0, c0 * ri0, t0, 1, r, g, b, al0);
            v(vc, m, n, s0 * radius, 0, c0 * radius, t0, 0, r, g, b, al0);
            v(vc, m, n, s1 * radius, 0, c1 * radius, t1, 0, r, g, b, al1);
            v(vc, m, n, s1 * ri1, 0, c1 * ri1, t1, 1, r, g, b, al1);
            v(vc, m, n, s1 * ri1, 0, c1 * ri1, t1, 1, r, g, b, al1);
            v(vc, m, n, s1 * radius, 0, c1 * radius, t1, 0, r, g, b, al1);
            v(vc, m, n, s0 * radius, 0, c0 * radius, t0, 0, r, g, b, al0);
            v(vc, m, n, s0 * ri0, 0, c0 * ri0, t0, 1, r, g, b, al0);
        }
    }

    /** Кольцо (плоское, в плоскости XZ) из сегментов. */
    public static void annulus(PoseStack pose, VertexConsumer vc, float radius, float width, int color, float alpha, float uOffset, float y) {
        int seg = Math.max(24, (int) (radius * 28));
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        float ri = Math.max(0.01f, radius - width / 2), ro = radius + width / 2;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        float uRepeat = Math.max(2, Math.round(radius * 4));
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float u0 = (float) i / seg * uRepeat + uOffset, u1 = (float) (i + 1) / seg * uRepeat + uOffset;
            v(vc, m, n, c0 * ri, y, s0 * ri, u0, 1, r, g, b, alpha);
            v(vc, m, n, c0 * ro, y, s0 * ro, u0, 0, r, g, b, alpha);
            v(vc, m, n, c1 * ro, y, s1 * ro, u1, 0, r, g, b, alpha);
            v(vc, m, n, c1 * ri, y, s1 * ri, u1, 1, r, g, b, alpha);
            // обратная сторона
            v(vc, m, n, c1 * ri, y, s1 * ri, u1, 1, r, g, b, alpha);
            v(vc, m, n, c1 * ro, y, s1 * ro, u1, 0, r, g, b, alpha);
            v(vc, m, n, c0 * ro, y, s0 * ro, u0, 0, r, g, b, alpha);
            v(vc, m, n, c0 * ri, y, s0 * ri, u0, 1, r, g, b, alpha);
        }
    }

    /** Квадрат на земле (круг рун домена). */
    public static void groundQuad(PoseStack pose, VertexConsumer vc, float half, int color, float alpha) {
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        v(vc, m, n, -half, 0, -half, 0, 0, r, g, b, alpha);
        v(vc, m, n, -half, 0, half, 0, 1, r, g, b, alpha);
        v(vc, m, n, half, 0, half, 1, 1, r, g, b, alpha);
        v(vc, m, n, half, 0, -half, 1, 0, r, g, b, alpha);
        v(vc, m, n, half, 0, -half, 1, 0, r, g, b, alpha);
        v(vc, m, n, half, 0, half, 1, 1, r, g, b, alpha);
        v(vc, m, n, -half, 0, half, 0, 1, r, g, b, alpha);
        v(vc, m, n, -half, 0, -half, 0, 0, r, g, b, alpha);
    }

    /** Вертикальная стена-цилиндр (граница домена), прозрачная кверху. */
    public static void cylinder(PoseStack pose, VertexConsumer vc, float radius, float height, int color, float alpha, float uOffset) {
        int seg = Math.max(24, (int) (radius * 10));
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
            float x0 = (float) Math.cos(a0) * radius, z0 = (float) Math.sin(a0) * radius;
            float x1 = (float) Math.cos(a1) * radius, z1 = (float) Math.sin(a1) * radius;
            float u0 = (float) i / seg * 8 + uOffset, u1 = (float) (i + 1) / seg * 8 + uOffset;
            v(vc, m, n, x0, 0, z0, u0, 1, r, g, b, alpha);
            v(vc, m, n, x1, 0, z1, u1, 1, r, g, b, alpha);
            v(vc, m, n, x1, height, z1, u1, 0, r, g, b, alpha);
            v(vc, m, n, x0, height, z0, u0, 0, r, g, b, alpha);
            v(vc, m, n, x0, height, z0, u0, 0, r, g, b, alpha);
            v(vc, m, n, x1, height, z1, u1, 0, r, g, b, alpha);
            v(vc, m, n, x1, 0, z1, u1, 1, r, g, b, alpha);
            v(vc, m, n, x0, 0, z0, u0, 1, r, g, b, alpha);
        }
    }

    /** Квадрат, повёрнутый к камере (вызывать после поворота pose на ориентацию камеры). */
    public static void billboard(PoseStack pose, VertexConsumer vc, float half, int color, float alpha) {
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        v(vc, m, n, -half, -half, 0, 0, 1, r, g, b, alpha);
        v(vc, m, n, half, -half, 0, 1, 1, r, g, b, alpha);
        v(vc, m, n, half, half, 0, 1, 0, r, g, b, alpha);
        v(vc, m, n, -half, half, 0, 0, 0, r, g, b, alpha);
    }

    private static void v(VertexConsumer vc, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float vv, float r, float g, float b, float a) {
        vc.vertex(m, x, y, z).color(r, g, b, a).uv(u, vv).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(n, 0, 1, 0).endVertex();
    }
}
