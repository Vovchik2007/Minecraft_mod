package com.soulcontinent.soul;

import com.soulcontinent.particle.SoulParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Серверные хелперы визуальных эффектов (частицы рассылаются всем рядом). */
public final class SoulFX {
    private SoulFX() {}

    /** Объёмные клиентские эффекты (рисуются мешами, а не частицами). */
    public enum Fx {
        SLASH, BEAM, PILLAR, GLYPH_CIRCLE, SPHERE, RING_BURST, SHAKE, SOUL_RISE, CAST_POSE, CLAWS, FIST, WINGS_GUST, ULTIMATE, WAVE, FLOAT_RISE, FLOAT_SINK, SPIRAL
    }

    public static void fx(ServerLevel level, Fx type, Vec3 pos, Vec3 dir, int color, float scale, int duration, int entityId) {
        fx(level, type, pos, dir, color, scale, duration, entityId, 0);
    }

    public static void fx(ServerLevel level, Fx type, Vec3 pos, Vec3 dir, int color, float scale, int duration, int entityId, int data) {
        com.soulcontinent.network.FxPacket pkt = new com.soulcontinent.network.FxPacket(type, pos, dir, color, scale, duration, entityId, data);
        com.soulcontinent.network.ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.NEAR.with(
                () -> new net.minecraftforge.network.PacketDistributor.TargetPoint(pos.x, pos.y, pos.z, 128, level.dimension())), pkt);
    }

    public static void ring(ServerLevel level, Vec3 c, double radius, int count, int color, float scale) {
        ParticleOptions p = SoulParticleOptions.flare(color, scale, 20);
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * i / count;
            level.sendParticles(p, c.x + Math.cos(a) * radius, c.y, c.z + Math.sin(a) * radius, 1, 0, 0.02, 0, 0.01);
        }
    }

    public static void burst(ServerLevel level, Vec3 c, int count, double spread, int color, float scale) {
        level.sendParticles(SoulParticleOptions.flare(color, scale, 25), c.x, c.y, c.z, count, spread, spread, spread, 0.15);
    }

    public static void runes(ServerLevel level, Vec3 c, int count, double spread, int color) {
        level.sendParticles(SoulParticleOptions.rune(color, 0.35f, 40), c.x, c.y, c.z, count, spread, spread * 0.5, spread, 0.02);
    }

    public static void column(ServerLevel level, Vec3 base, double height, int count, int color) {
        ParticleOptions p = SoulParticleOptions.flare(color, 0.5f, 30);
        for (int i = 0; i < count; i++) {
            double y = height * i / count;
            level.sendParticles(p, base.x, base.y + y, base.z, 2, 0.25, 0.05, 0.25, 0.02);
        }
    }

    public static void spiral(ServerLevel level, Vec3 base, double radius, double height, int count, int color, double phase) {
        ParticleOptions p = SoulParticleOptions.flare(color, 0.4f, 18);
        for (int i = 0; i < count; i++) {
            double t = (double) i / count;
            double a = phase + t * Math.PI * 6;
            double r = radius * (1 - t * 0.6);
            level.sendParticles(p, base.x + Math.cos(a) * r, base.y + t * height, base.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
    }

    public static void line(ServerLevel level, Vec3 from, Vec3 to, int count, int color, float scale) {
        ParticleOptions p = SoulParticleOptions.flare(color, scale, 15);
        for (int i = 0; i <= count; i++) {
            Vec3 v = from.lerp(to, (double) i / count);
            level.sendParticles(p, v.x, v.y, v.z, 1, 0.05, 0.05, 0.05, 0.0);
        }
    }
}
