package com.soulcontinent.soul;

import com.soulcontinent.entity.ShockwaveEntity;
import com.soulcontinent.entity.SoulBoltEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Locale;

/**
 * Модификатор навыка — то, что делает навык одной души непохожим на «тот же» навык другой.
 * Каждой паре (душа, кольцо) назначен свой модификатор так, что сочетание «тип навыка + модификатор»
 * не повторяется ни у одной другой души. Часть модификаторов срабатывает при касте, часть — при каждом попадании.
 */
public enum SkillMod {
    /** Через секунду навык повторяется с силой 50%. */
    ECHO,
    /** Попадание разлетается тремя осколками в соседних врагов. */
    SPLIT,
    /** Урон перескакивает на следующего врага (до 3 раз). */
    CHAIN,
    /** Лечит на 15% урона. */
    LIFESTEAL,
    /** +60% урона по целям с здоровьем ниже 35%. */
    EXECUTE,
    /** Кровотечение: иссушение и урон со временем. */
    BLEED,
    /** Заморозка на 3 секунды. */
    FREEZE,
    /** Оглушение на 1.5 секунды. */
    STUN,
    /** Подбрасывает цель в воздух. */
    KNOCKUP,
    /** Воронка затягивает врагов вокруг цели. */
    VORTEX,
    /** Метка: следующий урон по цели +30%, цель подсвечена. */
    MARK,
    /** Орбита из клинков души вокруг мастера на 5 секунд. */
    ORBIT,
    /** После каста — скорость и спешка. */
    HASTE,
    /** После каста — щит поглощения. */
    BARRIER,
    /** Через 1.5 с в точке каста — взрыв. */
    DETONATE,
    /** Призрачный двойник повторяет удар по тем же целям. */
    CLONE,
    /** Огонь души: горение и слабость. */
    SOULBURN,
    /** Восстанавливает силу души за каждое попадание. */
    MANA_LEECH;

    private static final ThreadLocal<Boolean> NESTED = ThreadLocal.withInitial(() -> false);

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("skillmod.soulcontinent." + id());
    }

    public Component description() {
        return Component.translatable("skillmod.soulcontinent." + id() + ".desc");
    }

    /** Срабатывает при попадании навыка. Возвращает изменённый урон. */
    public float onHit(Player p, LivingEntity e, float amount, Aspect aspect, int ring) {
        if (NESTED.get()) return amount;
        ServerLevel sl = p.level() instanceof ServerLevel l ? l : null;
        switch (this) {
            case LIFESTEAL -> p.heal(amount * 0.15f);
            case EXECUTE -> { if (e.getHealth() < e.getMaxHealth() * 0.35f) return amount * 1.6f; }
            case BLEED -> {
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
                if (sl != null) for (int i = 1; i <= 4; i++) SoulScheduler.later(i * 20, () -> { if (e.isAlive()) e.hurt(p.damageSources().magic(), amount * 0.08f); });
            }
            case FREEZE -> { e.setTicksFrozen(Math.max(e.getTicksFrozen(), 220)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 5)); }
            case STUN -> { e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 10)); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 3)); e.setDeltaMovement(Vec3.ZERO); }
            case KNOCKUP -> e.setDeltaMovement(e.getDeltaMovement().add(0, 0.8, 0));
            case MARK -> {
                if (e.getPersistentData().getLong("sc_mark") > e.level().getGameTime()) {
                    e.getPersistentData().remove("sc_mark");
                    return amount * 1.3f;
                }
                e.getPersistentData().putLong("sc_mark", e.level().getGameTime() + 200);
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
            }
            case SOULBURN -> { e.setSecondsOnFire(5); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0)); }
            case MANA_LEECH -> { SoulData d = SoulCapability.get(p); d.mana = Math.min(d.maxMana(), d.mana + 2 + ring); }
            case CHAIN -> {
                if (sl == null) break;
                LivingEntity from = e;
                float dmg = amount * 0.6f;
                NESTED.set(true);
                try {
                    java.util.Set<LivingEntity> hit = new java.util.HashSet<>();
                    hit.add(e);
                    for (int j = 0; j < 3; j++) {
                        final LivingEntity src = from;
                        List<LivingEntity> near = sl.getEntitiesOfClass(LivingEntity.class, src.getBoundingBox().inflate(6), x -> SkillEffect.isEnemy(p, x) && !hit.contains(x));
                        if (near.isEmpty()) break;
                        LivingEntity nx = near.get(0);
                        SoulFX.fx(sl, SoulFX.Fx.BEAM, src.position().add(0, src.getBbHeight() / 2, 0), nx.position().subtract(src.position()).normalize(),
                                aspect.color, (float) src.distanceTo(nx), 6, -1);
                        SkillEffect.hit(p, nx, dmg, aspect, ring);
                        hit.add(nx);
                        from = nx;
                        dmg *= 0.75f;
                    }
                } finally { NESTED.set(false); }
            }
            case SPLIT -> {
                if (sl == null) break;
                NESTED.set(true);
                try {
                    for (int j = 0; j < 3; j++) {
                        double a = Math.PI * 2 * j / 3 + p.getRandom().nextDouble();
                        SoulBoltEntity b = SoulBoltEntity.shoot(sl, p, new Vec3(Math.cos(a), 0.1, Math.sin(a)), 0.7f, amount * 0.3f, aspect.color, 0.4f, SoulBoltEntity.PLAIN);
                        b.moveTo(e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ());
                    }
                } finally { NESTED.set(false); }
            }
            case VORTEX -> {
                if (sl == null) break;
                for (LivingEntity o : sl.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(5), x -> SkillEffect.isEnemy(p, x) && x != e)) {
                    Vec3 d = e.position().subtract(o.position()).normalize().scale(0.6);
                    o.setDeltaMovement(o.getDeltaMovement().add(d.x, 0.1, d.z));
                }
            }
            default -> {}
        }
        return amount;
    }

    /** Срабатывает после успешного каста. */
    public void onCast(ServerPlayer p, SkillEffect skill, SoulData d, int ring, double power, int color) {
        ServerLevel sl = p.serverLevel();
        switch (this) {
            case ECHO -> {
                if (NESTED.get()) return;
                SoulScheduler.later(20, () -> {
                    if (!p.isAlive()) return;
                    NESTED.set(true);
                    try { skill.castEcho(p, d, ring, power * 0.5); } finally { NESTED.set(false); }
                });
            }
            case ORBIT -> {
                for (int t = 0; t < 10; t++) {
                    final int tt = t;
                    SoulScheduler.later(10 + t * 10, () -> {
                        if (!p.isAlive()) return;
                        double a = tt * 0.9;
                        for (int k = 0; k < 3; k++) {
                            double ang = a + k * Math.PI * 2 / 3;
                            sl.sendParticles(com.soulcontinent.particle.SoulParticleOptions.flare(color, 0.6f, 12),
                                    p.getX() + Math.cos(ang) * 2.2, p.getY() + 1, p.getZ() + Math.sin(ang) * 2.2, 3, 0.05, 0.05, 0.05, 0);
                        }
                        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(2.8), x -> SkillEffect.isEnemy(p, x)))
                            e.hurt(p.damageSources().playerAttack(p), (float) (1.5 + power * 0.6));
                    });
                }
            }
            case HASTE -> {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1));
                p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 1));
            }
            case BARRIER -> p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, Math.min(4, 1 + ring / 2)));
            case DETONATE -> {
                Vec3 at = p.position();
                SoulFX.fx(sl, SoulFX.Fx.GLYPH_CIRCLE, at, Vec3.ZERO, color, 3f, 30, -1);
                SoulScheduler.later(30, () -> {
                    ShockwaveEntity.spawn(sl, p, at, 5.5f, (float) (4 + power * 2.5), color, 14, ShockwaveEntity.WAVE);
                    SoulFX.fx(sl, SoulFX.Fx.SPHERE, at.add(0, 1, 0), Vec3.ZERO, color, 5f, 12, -1);
                });
            }
            case CLONE -> {
                List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(8), x -> SkillEffect.isEnemy(p, x));
                SoulScheduler.later(12, () -> {
                    for (LivingEntity e : targets) {
                        if (!e.isAlive()) continue;
                        SoulFX.fx(sl, SoulFX.Fx.CLAWS, e.position().add(0, 1, 0), p.getLookAngle(), color, 2f, 10, -1);
                        e.hurt(p.damageSources().playerAttack(p), (float) (2 + power * 1.5));
                    }
                });
            }
            default -> {}
        }
    }

    /** Назначение модификаторов: сочетание (тип навыка, модификатор) уникально для всех душ. */
    static SkillMod[][] assign(MartialSoul[] souls) {
        SkillMod[] all = values();
        SkillMod[][] res = new SkillMod[souls.length][9];
        java.util.Set<String> used = new java.util.HashSet<>();
        for (MartialSoul s : souls) {
            int start = Math.floorMod(s.id.hashCode(), all.length);
            for (int i = 0; i < 9; i++) {
                SkillEffect sk = s.skill(i);
                if (sk == null) continue;
                SkillMod pick = null;
                for (int k = 0; k < all.length; k++) {
                    SkillMod m = all[(start + i * 5 + k) % all.length];
                    if (used.add(sk.name() + "/" + m.name())) { pick = m; break; }
                }
                if (pick == null) pick = all[(start + i) % all.length];
                res[s.ordinal()][i] = pick;
            }
        }
        return res;
    }
}
