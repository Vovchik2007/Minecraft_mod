package com.soulcontinent.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.soulcontinent.client.ClientSoulCache;
import com.soulcontinent.client.render.RingDraw;
import com.soulcontinent.network.FxPacket;
import com.soulcontinent.soul.SoulFX;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Клиентские объёмные эффекты навыков: серпы ударов, лучи, столпы света с поясами иероглифов,
 * магические круги, сферы-волны, кольцевые взрывы, тряска камеры, подъём боевой души при пробуждении.
 */
public final class ClientFx {
    private ClientFx() {}

    static final class Active {
        final FxPacket p;
        final long start;
        Active(FxPacket p, long start) { this.p = p; this.start = start; }
    }

    private static final List<Active> ACTIVE = new ArrayList<>();
    /** Текущая сила тряски камеры. */
    private static float shake;
    private static long shakeUntil;
    private static long shakeStart;

    public static void add(FxPacket p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        long now = mc.level.getGameTime();
        switch (p.type) {
            case SHAKE -> {
                if (mc.player != null && mc.player.position().distanceTo(new Vec3(p.x, p.y, p.z)) < 24 + p.scale * 10) {
                    double dist = mc.player.position().distanceTo(new Vec3(p.x, p.y, p.z));
                    float k = (float) Math.max(0.2, 1 - dist / (24 + p.scale * 10));
                    // Тряска считается по реальному времени, а не по времени мира:
                    // иначе после смены мира (меньшее время) она не прекращалась
                    long nowMs = System.currentTimeMillis();
                    if (shakeUntil < nowMs) shake = 0;
                    shake = Math.min(1.5f, Math.max(shake, p.scale * k));
                    shakeUntil = Math.max(shakeUntil, nowMs + Math.min(p.duration, 40) * 50L);
                    shakeStart = nowMs;
                }
                return;
            }
            case SPIRAL -> {
                // вспышка экрана у самого мастера на сильных навыках
                if (mc.player != null && p.entityId == mc.player.getId() && p.data >= 4) SkillFxPlus.flash(p.color, Math.min(1f, 0.35f + p.data * 0.08f));
            }
            case ULTIMATE -> {
                UltimateClient.start(p);
                return;
            }
            case CAST_POSE -> {
                ClientSoulCache.Visual v = ClientSoulCache.getOrCreate(p.entityId);
                v.pose = p.data;
                v.poseUntil = now + p.duration;
                v.poseColor = p.color;
                return;
            }
            default -> {}
        }
        ACTIVE.add(new Active(p, now));
        if (ACTIVE.size() > 300) ACTIVE.remove(0);
    }

    public static void clear() {
        ACTIVE.clear();
        UltimateClient.clear();
        shake = 0;
        shakeUntil = 0;
    }

    /** Смещение камеры: (pitch, yaw, roll). */
    public static float[] cameraShake(float partial) {
        if (shake <= 0) return null;
        long nowMs = System.currentTimeMillis();
        if (nowMs >= shakeUntil) {
            shake = 0;
            return null;
        }
        float t = (nowMs - shakeStart) / 50f;
        // плавное затухание к концу тряски
        float left = Mth.clamp((shakeUntil - nowMs) / 500f, 0, 1);
        float s = shake * left;
        return new float[]{(float) Math.sin(t * 2.7) * 1.6f * s, (float) Math.cos(t * 3.3) * 1.2f * s, (float) Math.sin(t * 4.1) * 0.8f * s};
    }

    public static void render(PoseStack pose, MultiBufferSource buf, Vec3 cam, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ACTIVE.isEmpty()) return;
        long now = mc.level.getGameTime();
        Iterator<Active> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Active a = it.next();
            FxPacket p = a.p;
            float age = now - a.start + partial;
            if (age > p.duration) {
                it.remove();
                continue;
            }
            float t = age / Math.max(1, p.duration);
            Vec3 pos = new Vec3(p.x, p.y, p.z);
            if (p.entityId >= 0) {
                Entity e = mc.level.getEntity(p.entityId);
                if (e != null) pos = e.getPosition(partial).add(p.type == SoulFX.Fx.SPHERE ? new Vec3(0, e.getBbHeight() / 2, 0) : Vec3.ZERO);
            }
            // От первого лица объёмные оболочки вокруг самого игрока закрывают обзор — пропускаем их
            if (mc.options.getCameraType().isFirstPerson() && mc.player != null) {
                boolean aroundSelf = p.entityId == mc.player.getId() || pos.distanceTo(cam) < 2.5;
                if (aroundSelf && (p.type == SoulFX.Fx.SPHERE || p.type == SoulFX.Fx.PILLAR || p.type == SoulFX.Fx.WINGS_GUST
                        || p.type == SoulFX.Fx.SOUL_RISE && age > 30)) continue;
            }
            pose.pushPose();
            pose.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z);
            draw(p, pose, buf, age, t, partial);
            pose.popPose();
        }
    }

    private static void faceDir(PoseStack pose, float dx, float dy, float dz) {
        double h = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.atan2(dx, dz);
        float pitch = (float) Math.atan2(-dy, h);
        pose.mulPose(Axis.YP.rotation(yaw));
        pose.mulPose(Axis.XP.rotation(pitch));
    }

    private static void draw(FxPacket p, PoseStack pose, MultiBufferSource buf, float age, float t, float partial) {
        int col = p.color;
        float fade = t < 0.15f ? t / 0.15f : 1 - Math.max(0, (t - 0.6f) / 0.4f);
        switch (p.type) {
            case SLASH, CLAWS -> {
                faceDir(pose, p.dx, p.dy, p.dz);
                if (p.data == 1) pose.mulPose(Axis.XP.rotationDegrees(90));     // горизонтальный круговой взмах
                if (p.data == 2) pose.mulPose(Axis.ZP.rotationDegrees(90));     // удар сверху вниз
                if (p.type == SoulFX.Fx.CLAWS) {
                    pose.mulPose(Axis.ZP.rotationDegrees(70 + p.data * 6));
                    pose.translate((p.data - 1) * 0.35, 0, 0);
                }
                float sweep = Mth.lerp(Math.min(1, t * 2.5f), 0.2f, 1f);
                float r = p.scale * (0.8f + t * 0.4f);
                float a0 = (float) (-Math.PI * 0.6), a1 = (float) (a0 + Math.PI * 1.2 * sweep);
                if (p.data == 1 && p.type == SoulFX.Fx.SLASH) { a0 = 0; a1 = (float) (Math.PI * 2 * sweep); }
                RingDraw.arc(pose, buf.getBuffer(RenderType.eyes(RingDraw.SLASH)), r, r * 0.35f, a0, a1, col, fade);
                RingDraw.arc(pose, buf.getBuffer(RenderType.entityTranslucentEmissive(RingDraw.SLASH)), r * 0.98f, r * 0.12f, a0, a1, 0xFFFFFF, fade * 0.9f);
            }
            case BEAM -> {
                faceDir(pose, p.dx, p.dy, p.dz);
                float w = (p.data == 1 ? 0.9f : 0.35f) * (1 - t * 0.5f);
                RingDraw.beam(pose, buf.getBuffer(RenderType.eyes(RingDraw.BEAM)), p.scale, w * 1.8f, col, fade * 0.8f, -age * 0.4f);
                RingDraw.beam(pose, buf.getBuffer(RenderType.entityTranslucentEmissive(RingDraw.BEAM)), p.scale, w * 0.5f, 0xFFFFFF, fade, -age * 0.6f);
            }
            case PILLAR -> {
                float h = p.scale * 3;
                float grow = Math.min(1, t * 4);
                pose.pushPose();
                pose.mulPose(Axis.XP.rotationDegrees(-90));
                RingDraw.beam(pose, buf.getBuffer(RenderType.eyes(RingDraw.BEAM)), h * grow, 0.9f + p.scale * 0.08f, col, fade * 0.7f, -age * 0.25f);
                RingDraw.beam(pose, buf.getBuffer(RenderType.eyes(RingDraw.BEAM)), h * grow, 0.35f, 0xFFFFFF, fade, -age * 0.4f);
                pose.popPose();
                // Пояса иероглифов, поднимающиеся по столпу
                for (int i = 0; i < 3; i++) {
                    float yy = ((age * 0.08f + i / 3f) % 1f) * h * grow;
                    pose.pushPose();
                    pose.translate(0, yy, 0);
                    pose.mulPose(Axis.YP.rotationDegrees(age * (i % 2 == 0 ? 4 : -4)));
                    RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), 1.3f + i * 0.2f, 0.5f, col, fade * (1 - yy / Math.max(1, h)), age * 0.01f);
                    pose.popPose();
                }
            }
            case GLYPH_CIRCLE -> {
                if (p.data == 1) {
                    faceDir(pose, p.dx, p.dy, p.dz);
                    pose.mulPose(Axis.XP.rotationDegrees(90));
                }
                float r = p.scale * Math.min(1, t * 6);
                pose.translate(0, 0.06, 0);
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(age * 1.5f));
                RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), r, col, fade * 0.9f);
                pose.popPose();
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(-age * 2.5f));
                RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), r * 0.6f, col, fade * 0.7f);
                pose.popPose();
                // Вертикальный пояс иероглифов по краю круга
                pose.pushPose();
                pose.translate(0, 0.25, 0);
                pose.mulPose(Axis.YP.rotationDegrees(age * 1.2f));
                RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), r * 0.92f, Math.max(0.3f, r * 0.12f), col, fade, 0);
                pose.popPose();
            }
            case SPHERE -> {
                boolean follow = p.entityId >= 0;
                float r = follow ? p.scale * (1 + 0.04f * Mth.sin(age * 0.3f)) : p.scale * (0.2f + 0.8f * (float) Math.sqrt(t));
                float a = follow ? fade * 0.45f : (1 - t) * 0.6f;
                RingDraw.sphere(pose, buf.getBuffer(RenderType.eyes(RingDraw.SHELL)), r, col, a, age * 0.02f);
                if (follow) {
                    pose.mulPose(Axis.YP.rotationDegrees(age * 3));
                    RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), r * 1.02f, 0.35f, col, fade * 0.8f, 0);
                }
            }
            case RING_BURST -> {
                float r = p.scale * (0.15f + 0.85f * (float) Math.sqrt(t));
                RingDraw.torus(pose, buf.getBuffer(RenderType.eyes(RingDraw.TUBE)), r, 0.12f + p.scale * 0.03f, col, (1 - t), age * 0.1f);
                RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), r, 0.8f + p.scale * 0.15f, col, (1 - t) * 0.7f, 0, 0.02f);
            }
            case FIST -> {
                // Гигантский призрачный кулак: сфера, летящая вперёд, + ударная дуга
                faceDir(pose, p.dx, p.dy, p.dz);
                pose.translate(0, 0, 1 + t * 7);
                RingDraw.sphere(pose, buf.getBuffer(RenderType.eyes(RingDraw.SHELL)), p.scale * 0.6f, col, fade * 0.8f, age * 0.05f);
                RingDraw.torus(pose, buf.getBuffer(RenderType.eyes(RingDraw.TUBE)), p.scale * (0.6f + t), 0.1f, col, fade, 0);
            }
            case WINGS_GUST -> {
                for (int i = 0; i < 3; i++) {
                    float r = p.scale * Math.min(1, t * 1.5f + i * 0.15f);
                    pose.pushPose();
                    pose.translate(0, -0.6 + i * 0.5, 0);
                    RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), r, 1.2f, col, (1 - t) * 0.6f, age * 0.05f, 0);
                    pose.popPose();
                }
            }
            case SOUL_RISE -> SoulRiseRenderer.render(p, pose, buf, age, t, partial);
            case FLOAT_RISE, FLOAT_SINK -> FloatingIslandFx.render(p, pose, buf, age, t, p.type == SoulFX.Fx.FLOAT_RISE);
            case SPIRAL -> SkillFxPlus.spiral(p, pose, buf, age, t);
            case WAVE -> {
                // Накатывающая волна у Острова Бога Моря: стена воды сходится к игроку
                float r = p.scale * (1 - t) + 1.5f;
                float hgt = 4.5f * Mth.sin(t * Mth.PI);
                pose.pushPose();
                pose.translate(0, -0.6, 0);
                RingDraw.cylinder(pose, buf.getBuffer(RenderType.entityTranslucent(RingDraw.WALL)), r, hgt, 0x3A8CFF, 0.55f * fade, age * 0.02f);
                RingDraw.cylinder(pose, buf.getBuffer(RenderType.eyes(RingDraw.WALL)), r * 0.98f, hgt * 1.05f, 0xC8F0FF, 0.35f * fade, -age * 0.03f);
                RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), r, 0.6f, 0xFFFFFF, 0.6f * fade, age * 0.05f, hgt);
                pose.popPose();
            }
            default -> {}
        }
    }
}
