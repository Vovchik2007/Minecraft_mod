package com.soulcontinent.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.soulcontinent.SoulContinent;
import com.soulcontinent.client.render.RingDraw;
import com.soulcontinent.network.FxPacket;
import com.soulcontinent.soul.MartialSoul;
import com.soulcontinent.soul.Motif;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Кинематографичный ульт 9-го кольца (6 секунд):
 * 0.00–0.20 — мастер взмывает, небо темнеет, по земле расходится круг печатей;
 * 0.15–0.75 — широкий экран и название навыка; в небе загораются печати души (циферблаты, созвездия, глаза…);
 * 0.30–0.85 — море пламени/лепестков/клинков/снега по всей области;
 * 0.55–0.70 — линии скорости, столп света с небес;
 * 0.75–0.80 — белая вспышка удара; 0.80–0.92 — «застывший кадр» в сепии; затем всё гаснет.
 */
public final class UltimateClient {
    private UltimateClient() {}

    private static final ResourceLocation FLAME = SoulContinent.id("textures/effect/flame.png");
    private static final ResourceLocation PETAL = SoulContinent.id("textures/effect/petal.png");
    private static final ResourceLocation FEATHER = SoulContinent.id("textures/effect/feather.png");
    private static final ResourceLocation STAR = SoulContinent.id("textures/effect/star.png");
    private static final ResourceLocation SNOW = SoulContinent.id("textures/effect/snow.png");
    private static final ResourceLocation NOTE = SoulContinent.id("textures/effect/note.png");
    private static final ResourceLocation BONE = SoulContinent.id("textures/effect/bone_spike.png");
    private static final ResourceLocation EYE = SoulContinent.id("textures/effect/eye.png");

    static final class Ult {
        final int caster;
        final long start;
        final int duration;
        final int color;
        final MartialSoul soul;
        final Motif motif;
        final Vec3 origin;
        final float radius;
        final List<Vec3> ground = new ArrayList<>();
        final List<float[]> sky = new ArrayList<>();
        final List<float[]> fall = new ArrayList<>();

        Ult(FxPacket p, long start) {
            this.caster = p.entityId;
            this.start = start;
            this.duration = p.duration;
            this.color = p.color;
            MartialSoul[] all = MartialSoul.values();
            this.soul = p.data >= 0 && p.data < all.length ? all[p.data] : MartialSoul.MOON_WOLF;
            this.motif = Motif.of(soul);
            this.origin = new Vec3(p.x, p.y, p.z);
            this.radius = Math.min(26, 14 + p.scale * 0.8f);
            RandomSource rnd = RandomSource.create(start ^ caster);
            Minecraft mc = Minecraft.getInstance();
            for (int i = 0; i < 260; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = Math.sqrt(rnd.nextDouble()) * radius;
                int x = Mth.floor(origin.x + Math.cos(a) * r), z = Mth.floor(origin.z + Math.sin(a) * r);
                int y = mc.level == null ? (int) origin.y : mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                if (Math.abs(y - origin.y) > 12) y = (int) origin.y;
                ground.add(new Vec3(x + rnd.nextDouble(), y, z + rnd.nextDouble()));
            }
            for (int i = 0; i < 14; i++) {
                // печати в небе: азимут, высота, дистанция, размер, скорость вращения
                sky.add(new float[]{(float) (rnd.nextDouble() * Math.PI * 2), 5 + rnd.nextFloat() * 12, 7 + rnd.nextFloat() * 10,
                        0.8f + rnd.nextFloat() * 2.2f, (rnd.nextFloat() - 0.5f) * 4});
            }
            for (int i = 0; i < 160; i++) {
                fall.add(new float[]{(float) (rnd.nextDouble() * Math.PI * 2), (float) Math.sqrt(rnd.nextDouble()) * radius,
                        rnd.nextFloat() * 18, 0.3f + rnd.nextFloat() * 0.5f, rnd.nextFloat() * 360});
            }
        }

        float t(float partial) {
            Minecraft mc = Minecraft.getInstance();
            return mc.level == null ? 1 : (mc.level.getGameTime() - start + partial) / duration;
        }
    }

    private static final List<Ult> ACTIVE = new ArrayList<>();
    private static CameraType savedCamera;

    public static void start(FxPacket p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        ACTIVE.add(new Ult(p, mc.level.getGameTime()));
        if (mc.player != null && p.entityId == mc.player.getId() && savedCamera == null) {
            savedCamera = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
    }

    public static void clear() {
        ACTIVE.clear();
        restoreCamera();
    }

    private static void restoreCamera() {
        if (savedCamera != null) {
            Minecraft.getInstance().options.setCameraType(savedCamera);
            savedCamera = null;
        }
    }

    /** Ближайший к игроку активный ульт (для экранных эффектов). */
    private static Ult nearest(float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return null;
        Ult best = null;
        for (Ult u : ACTIVE) {
            if (u.t(partial) > 1) continue;
            if (u.origin.distanceTo(mc.player.position()) < u.radius + 24) { best = u; break; }
        }
        return best;
    }

    // ------------------------------------------------------------------ мир

    public static void renderWorld(PoseStack pose, MultiBufferSource buf, Vec3 cam, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ACTIVE.isEmpty()) return;
        Iterator<Ult> it = ACTIVE.iterator();
        boolean mine = false;
        while (it.hasNext()) {
            Ult u = it.next();
            float t = u.t(partial);
            if (t > 1) { it.remove(); continue; }
            if (mc.player != null && u.caster == mc.player.getId()) mine = true;
            Vec3 c = u.origin;
            Entity e = mc.level.getEntity(u.caster);
            Vec3 body = e != null ? e.getPosition(partial) : c;
            float age = t * u.duration;
            float fadeIn = Mth.clamp(t / 0.15f, 0, 1), fadeOut = 1 - Mth.clamp((t - 0.88f) / 0.12f, 0, 1);
            float a = fadeIn * fadeOut;
            pose.pushPose();
            pose.translate(c.x - cam.x, c.y - cam.y, c.z - cam.z);
            drawGroundCircle(u, pose, buf, age, t, a);
            drawSky(u, pose, buf, age, t, a, cam.subtract(c));
            drawFalling(u, pose, buf, age, t, a);
            pose.popPose();
            drawGroundFx(u, pose, buf, cam, age, t, a);
            // столп света и корона над мастером
            pose.pushPose();
            pose.translate(body.x - cam.x, body.y - cam.y, body.z - cam.z);
            drawCaster(u, pose, buf, age, t, a);
            pose.popPose();
        }
        if (!mine) restoreCamera();
    }

    private static void drawGroundCircle(Ult u, PoseStack pose, MultiBufferSource buf, float age, float t, float a) {
        float grow = easeOut(Mth.clamp(t / 0.25f, 0, 1));
        float r = u.radius * grow;
        pose.pushPose();
        pose.translate(0, 0.08, 0);
        pose.mulPose(Axis.YP.rotationDegrees(age * 1.2f));
        RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), r, u.color, 0.85f * a);
        pose.mulPose(Axis.YP.rotationDegrees(-age * 2.6f));
        RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), r * 0.55f, 0xFFFFFF, 0.6f * a);
        for (int k = 0; k < 4; k++) {
            float rr = r * (0.3f + k * 0.23f);
            RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), rr, 0.25f + k * 0.08f, u.color, 0.8f * a, age * 0.02f * (k % 2 == 0 ? 1 : -1), 0.02f * k);
        }
        RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), r * 0.98f, 1.2f, u.color, 0.7f * a, age * 0.004f);
        pose.popPose();
    }

    private static void drawSky(Ult u, PoseStack pose, MultiBufferSource buf, float age, float t, float a, Vec3 camRel) {
        float appear = Mth.clamp((t - 0.12f) / 0.2f, 0, 1);
        if (appear <= 0) return;
        for (int i = 0; i < u.sky.size(); i++) {
            float[] s = u.sky.get(i);
            float local = Mth.clamp(appear * 1.6f - i * 0.04f, 0, 1);
            if (local <= 0) continue;
            double x = Math.cos(s[0] + age * 0.002f) * s[2], z = Math.sin(s[0] + age * 0.002f) * s[2];
            float y = s[1];
            pose.pushPose();
            pose.translate(x, y, z);
            // печать смотрит на центр сцены
            pose.mulPose(Axis.YP.rotation((float) Math.atan2(-x, -z)));
            pose.mulPose(Axis.XP.rotationDegrees(70));
            float sz = s[3] * easeOut(local);
            pose.mulPose(Axis.ZP.rotationDegrees(age * s[4]));
            drawSeal(u, pose, buf, sz, age, a * local);
            pose.popPose();
        }
        // Огромная печать прямо над мастером
        pose.pushPose();
        pose.translate(0, 16 + Mth.sin(age * 0.05f) * 0.3f, 0);
        pose.mulPose(Axis.XP.rotationDegrees(180));
        float big = u.radius * 0.7f * easeOut(appear);
        pose.mulPose(Axis.YP.rotationDegrees(-age * 0.8f));
        RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), big, u.color, 0.7f * a);
        RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), big * 1.05f, 0.5f, 0xFFFFFF, 0.6f * a, age * 0.01f, 0);
        pose.popPose();
    }

    /** Одна «печать» в небе по образу души. */
    private static void drawSeal(Ult u, PoseStack pose, MultiBufferSource buf, float sz, float age, float a) {
        int c = u.color;
        RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), sz, sz * 0.08f, c, 0.9f * a, age * 0.01f, 0);
        RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), sz * 0.78f, sz * 0.03f, 0xFFFFFF, 0.7f * a, -age * 0.02f, 0);
        switch (u.motif) {
            case CLOCK -> {
                // деления и две стрелки
                for (int k = 0; k < 12; k++) {
                    pose.pushPose();
                    pose.mulPose(Axis.YP.rotationDegrees(k * 30));
                    pose.translate(0, 0, sz * 0.85f);
                    RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.ORB)), sz * 0.05f, 0xFFFFFF, a);
                    pose.popPose();
                }
                for (int h = 0; h < 2; h++) {
                    pose.pushPose();
                    pose.mulPose(Axis.YP.rotationDegrees(age * (h == 0 ? 6 : 0.5f)));
                    pose.mulPose(Axis.XP.rotationDegrees(90));
                    RingDraw.beam(pose, buf.getBuffer(RenderType.eyes(RingDraw.BEAM)), sz * (h == 0 ? 0.75f : 0.5f), sz * 0.03f, c, a, 0);
                    pose.popPose();
                }
            }
            case EYES -> {
                pose.pushPose();
                pose.mulPose(Axis.XP.rotationDegrees(-90));
                RingDraw.billboard(pose, buf.getBuffer(RenderType.eyes(EYE)), sz * 0.7f, c, a);
                pose.popPose();
            }
            case STARS, HOLY -> {
                for (int k = 0; k < 6; k++) {
                    pose.pushPose();
                    pose.mulPose(Axis.YP.rotationDegrees(k * 60 + age));
                    pose.translate(0, 0, sz * 0.55f);
                    pose.mulPose(Axis.XP.rotationDegrees(-90));
                    RingDraw.billboard(pose, buf.getBuffer(RenderType.eyes(STAR)), sz * 0.18f, u.motif == Motif.HOLY ? 0xFFF0A0 : 0xFFFFFF, a);
                    pose.popPose();
                }
            }
            default -> RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), sz * 0.9f, sz * 0.2f, c, 0.8f * a, age * 0.01f);
        }
    }

    private static ResourceLocation fallTex(Motif m) {
        return switch (m) {
            case PETALS -> PETAL;
            case FEATHERS, HOLY -> FEATHER;
            case SNOW -> SNOW;
            case NOTES -> NOTE;
            case STARS, CLOCK, EYES -> STAR;
            case BLADES -> RingDraw.SLASH;
            case BONES -> BONE;
            default -> FLAME;
        };
    }

    /** Падающие/кружащиеся частицы образа (лепестки, перья, снег, клинки, ноты, звёзды). */
    private static void drawFalling(Ult u, PoseStack pose, MultiBufferSource buf, float age, float t, float a) {
        if (u.motif == Motif.FLAMES || u.motif == Motif.SHADOW || u.motif == Motif.THUNDER || u.motif == Motif.WAVES) return;
        float appear = Mth.clamp((t - 0.2f) / 0.15f, 0, 1);
        if (appear <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        Quaternionf camRot = mc.gameRenderer.getMainCamera().rotation();
        ResourceLocation tex = fallTex(u.motif);
        var vc = buf.getBuffer(RenderType.eyes(tex));
        for (float[] f : u.fall) {
            float y = 18 - ((f[2] + age * f[3]) % 18);
            float ang = f[0] + age * 0.01f * (u.motif == Motif.PETALS ? 3 : 1);
            pose.pushPose();
            pose.translate(Math.cos(ang) * f[1], y, Math.sin(ang) * f[1]);
            if (u.motif == Motif.BLADES || u.motif == Motif.BONES) {
                // клинки падают остриём вниз
                pose.mulPose(Axis.YP.rotationDegrees(f[4]));
                RingDraw.beam(pose, buf.getBuffer(RenderType.eyes(RingDraw.BEAM)), 2.2f, 0.12f, u.color, a * appear, 0);
            } else {
                pose.mulPose(camRot);
                pose.mulPose(Axis.ZP.rotationDegrees(f[4] + age * 4));
                RingDraw.billboard(pose, vc, 0.35f + f[3] * 0.4f, u.motif == Motif.SNOW ? 0xE8F8FF : u.color, a * appear);
            }
            pose.popPose();
        }
    }

    /** Море пламени (или тьмы, молний, воды) прямо на блоках земли. */
    private static void drawGroundFx(Ult u, PoseStack pose, MultiBufferSource buf, Vec3 cam, float age, float t, float a) {
        float grow = Mth.clamp((t - 0.25f) / 0.25f, 0, 1);
        if (grow <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        Quaternionf camRot = mc.gameRenderer.getMainCamera().rotation();
        float maxR = u.radius * easeOut(grow);
        var flame = buf.getBuffer(RenderType.eyes(FLAME));
        int col = switch (u.motif) {
            case SHADOW -> 0x8030FF;
            case SNOW -> 0xA8E8FF;
            case THUNDER -> 0x80D8FF;
            case WAVES -> 0x40A8FF;
            case HOLY -> 0xFFE070;
            default -> u.color;
        };
        for (int i = 0; i < u.ground.size(); i++) {
            Vec3 g = u.ground.get(i);
            if (g.distanceTo(new Vec3(u.origin.x, g.y, u.origin.z)) > maxR) continue;
            float flick = 0.75f + 0.25f * Mth.sin(age * 0.6f + i);
            float h = (0.7f + (i % 5) * 0.25f) * flick * (u.motif == Motif.WAVES ? 0.6f : 1f);
            pose.pushPose();
            pose.translate(g.x - cam.x, g.y - cam.y + h * 0.5f, g.z - cam.z);
            pose.mulPose(Axis.YP.rotation((float) Math.atan2(cam.x - g.x, cam.z - g.z)));
            pose.scale(0.55f, h, 0.55f);
            RingDraw.billboard(pose, flame, 0.5f, col, a * 0.9f);
            pose.popPose();
            if (u.motif == Motif.THUNDER && (i + (int) (age / 3)) % 37 == 0) {
                pose.pushPose();
                pose.translate(g.x - cam.x, g.y - cam.y, g.z - cam.z);
                RingDraw.beam(pose, buf.getBuffer(RenderType.eyes(RingDraw.BEAM)), 22, 0.18f, 0xD0F0FF, a, age * 0.2f);
                pose.popPose();
            }
        }
    }

    private static void drawCaster(Ult u, PoseStack pose, MultiBufferSource buf, float age, float t, float a) {
        // корона-нимб из колец
        pose.pushPose();
        pose.translate(0, 2.3, 0);
        pose.mulPose(Axis.YP.rotationDegrees(age * 4));
        RingDraw.torus(pose, buf.getBuffer(RenderType.eyes(RingDraw.TUBE)), 0.6f, 0.05f, u.color, a, age * 0.05f);
        pose.popPose();
        for (int k = 0; k < 3; k++) {
            pose.pushPose();
            pose.translate(0, 1, 0);
            pose.mulPose(Axis.XP.rotationDegrees(60 * k + age * 3));
            pose.mulPose(Axis.ZP.rotationDegrees(age * 2));
            RingDraw.torus(pose, buf.getBuffer(RenderType.eyes(RingDraw.TUBE)), 1.6f, 0.04f, k == 1 ? 0xFFFFFF : u.color, 0.8f * a, age * 0.03f);
            pose.popPose();
        }
        // столп света с небес на кульминации
        float beam = Mth.clamp((t - 0.55f) / 0.08f, 0, 1) * (1 - Mth.clamp((t - 0.82f) / 0.1f, 0, 1));
        if (beam > 0) {
            RingDraw.beam(pose, buf.getBuffer(RenderType.eyes(RingDraw.BEAM)), 120, 0.6f + beam * 2.4f, u.color, beam, age * 0.1f);
            RingDraw.beam(pose, buf.getBuffer(RenderType.eyes(RingDraw.BEAM)), 120, 0.3f + beam * 1.0f, 0xFFFFFF, beam, -age * 0.15f);
        }
    }

    // ------------------------------------------------------------------ экран

    public static void renderHud(GuiGraphics g, float partial) {
        Ult u = nearest(partial);
        if (u == null) return;
        Minecraft mc = Minecraft.getInstance();
        int w = g.guiWidth(), h = g.guiHeight();
        float t = u.t(partial);
        int col = u.color & 0xFFFFFF;
        // затемнение и тон образа
        float dark = Mth.clamp(t / 0.15f, 0, 1) * (1 - Mth.clamp((t - 0.85f) / 0.15f, 0, 1));
        g.fill(0, 0, w, h, ((int) (dark * 110) << 24));
        g.fill(0, 0, w, h, ((int) (dark * 45) << 24) | col);
        // широкий экран
        float bars = easeOut(Mth.clamp((t - 0.05f) / 0.12f, 0, 1)) * (1 - Mth.clamp((t - 0.88f) / 0.1f, 0, 1));
        int bh = (int) (h * 0.11f * bars);
        g.fill(0, 0, w, bh, 0xFF000000);
        g.fill(0, h - bh, w, h, 0xFF000000);
        // название навыка разрядкой
        float title = Mth.clamp((t - 0.15f) / 0.08f, 0, 1) * (1 - Mth.clamp((t - 0.72f) / 0.06f, 0, 1));
        if (title > 0.02f) {
            Font font = mc.font;
            String name = u.soul.skillName(8).getString().toUpperCase();
            StringBuilder sb = new StringBuilder();
            for (char ch : name.toCharArray()) sb.append(ch).append(' ');
            String spaced = sb.toString().trim();
            int alpha = (int) (title * 255);
            float sc = 1.6f;
            int tw = (int) (font.width(spaced) * sc);
            int ty = (int) (h * 0.72f);
            g.pose().pushPose();
            g.pose().translate(w / 2f - tw / 2f, ty, 0);
            g.pose().scale(sc, sc, 1);
            g.drawString(font, spaced, 0, 0, (alpha << 24) | 0xFFFFFF, true);
            g.pose().popPose();
            int lineW = (int) (w * 0.18f * title);
            g.fill(w / 2 - tw / 2 - 12 - lineW, ty + 6, w / 2 - tw / 2 - 12, ty + 7, (alpha << 24) | col);
            g.fill(w / 2 + tw / 2 + 12, ty + 6, w / 2 + tw / 2 + 12 + lineW, ty + 7, (alpha << 24) | col);
            Component sub = u.soul.displayName();
            g.drawCenteredString(font, sub, w / 2, ty + 20, (alpha << 24) | col);
        }
        // линии скорости
        float speed = Mth.clamp((t - 0.55f) / 0.04f, 0, 1) * (1 - Mth.clamp((t - 0.72f) / 0.05f, 0, 1));
        if (speed > 0) {
            RandomSource rnd = RandomSource.create((long) (t * 40));
            g.pose().pushPose();
            g.pose().translate(w / 2f, h / 2f, 0);
            for (int i = 0; i < 90; i++) {
                g.pose().pushPose();
                g.pose().mulPose(Axis.ZP.rotationDegrees(rnd.nextFloat() * 360));
                int r0 = (int) (Math.min(w, h) * (0.25f + rnd.nextFloat() * 0.2f));
                int len = (int) (Math.max(w, h) * (0.3f + rnd.nextFloat() * 0.5f));
                g.fill(r0, 0, r0 + len, 1 + rnd.nextInt(2), ((int) (speed * 200) << 24) | 0xFFFFFF);
                g.pose().popPose();
            }
            g.pose().popPose();
        }
        // вспышка удара
        float flash = 1 - Math.abs(t - 0.77f) / 0.04f;
        if (flash > 0) g.fill(0, 0, w, h, ((int) (Mth.clamp(flash, 0, 1) * 230) << 24) | 0xFFFFFF);
        // застывший кадр в сепии
        float sepia = Mth.clamp((t - 0.79f) / 0.02f, 0, 1) * (1 - Mth.clamp((t - 0.9f) / 0.04f, 0, 1));
        if (sepia > 0) g.fill(0, 0, w, h, ((int) (sepia * 120) << 24) | 0xC89A50);
    }

    /** Лёгкое отдаление камеры на кульминации. */
    public static double fovMultiplier(float partial) {
        Ult u = nearest(partial);
        if (u == null) return 1;
        float t = u.t(partial);
        return 1 + 0.18 * Mth.sin(Mth.clamp((t - 0.1f) / 0.8f, 0, 1) * Mth.PI);
    }

    private static float easeOut(float x) {
        return 1 - (1 - x) * (1 - x) * (1 - x);
    }
}
