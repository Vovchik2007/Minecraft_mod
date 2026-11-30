package com.soulcontinent.soul;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Ульт 9-го кольца: 6-секундная кинематографичная сцена (на клиенте — затемнение, широкий экран, название навыка,
 * небо из печатей души, море пламени на земле, линии скорости, вспышка) и настоящая мощь на сервере:
 * мастер парит, враги вокруг скованы, четыре волны урона и финальный удар.
 */
public final class UltimateCinematic {
    public static final int DURATION = 120;

    private UltimateCinematic() {}

    public static void start(ServerPlayer p, SoulData d, double power, int color) {
        ServerLevel sl = p.serverLevel();
        Vec3 c = p.position();
        SoulFX.fx(sl, SoulFX.Fx.ULTIMATE, c, Vec3.ZERO, color, (float) power, DURATION, p.getId(), d.soul.ordinal());
        p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30, 0, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, DURATION, 0, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, DURATION, 3, false, false));
        sl.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 3f, 0.5f);
        sl.playSound(null, p.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 2f, 0.6f);
        float radius = (float) Math.min(26, 14 + power * 0.8);
        // Скованность врагов: время будто замирает вокруг мастера
        for (LivingEntity e : enemies(sl, p, c, radius)) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 6));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 2));
        }
        for (int wave = 0; wave < 4; wave++) {
            final int w = wave;
            SoulScheduler.later(36 + wave * 12, () -> {
                if (!p.isAlive()) return;
                float dmg = (float) (6 + power * 3.2) * (1 + w * 0.15f);
                for (LivingEntity e : enemies(sl, p, c, radius * (0.5f + w * 0.17f))) SkillEffect.hit(p, e, dmg, d.ringAspect(8), 8);
                SoulFX.fx(sl, SoulFX.Fx.RING_BURST, c.add(0, 0.3, 0), Vec3.ZERO, color, radius * (0.5f + w * 0.17f), 14, -1);
                sl.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 3f, 0.5f + w * 0.2f);
            });
        }
        SoulScheduler.later(92, () -> {
            if (!p.isAlive()) return;
            float dmg = (float) (18 + power * 7);
            for (LivingEntity e : enemies(sl, p, c, radius)) {
                SkillEffect.hit(p, e, dmg, d.ringAspect(8), 8);
                e.setDeltaMovement(e.getDeltaMovement().add(0, 1.1, 0));
            }
            SoulFX.fx(sl, SoulFX.Fx.PILLAR, c, Vec3.ZERO, color, radius * 0.6f, 40, -1);
            SoulFX.fx(sl, SoulFX.Fx.SPHERE, c.add(0, 1, 0), Vec3.ZERO, color, radius, 20, -1);
            SoulFX.fx(sl, SoulFX.Fx.SHAKE, c, Vec3.ZERO, 0, 1.4f, 30, -1);
            sl.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 4f, 0.5f);
            sl.playSound(null, p.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 3f, 0.7f);
        });
    }

    private static List<LivingEntity> enemies(ServerLevel sl, ServerPlayer p, Vec3 c, float r) {
        return sl.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(c, c).inflate(r, 10, r),
                e -> SkillEffect.isEnemy(p, e) && e.position().distanceToSqr(c) <= r * r);
    }
}
