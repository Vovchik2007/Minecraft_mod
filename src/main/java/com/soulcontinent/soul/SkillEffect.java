package com.soulcontinent.soul;

import com.soulcontinent.entity.ShockwaveEntity;
import com.soulcontinent.entity.SoulBoltEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * Типы навыков колец души. Конкретное имя навыка зависит от боевой души и номера кольца,
 * а сила — от уровня, возраста кольца и множителя души.
 */
public enum SkillEffect {
    DASH_STRIKE(8, 60) {
        @Override
        boolean cast(Ctx c) {
            Vec3 look = c.p.getLookAngle().multiply(1, 0.15, 1).normalize();
            Vec3 start = c.p.position().add(0, 1, 0);
            double dist = 6 + c.power * 0.6;
            c.p.setDeltaMovement(look.scale(1.6 + Math.min(c.power * 0.08, 1.4)).add(0, 0.25, 0));
            c.p.hurtMarked = true;
            c.p.fallDistance = 0;
            Vec3 end = start.add(look.scale(dist));
            AABB box = new AABB(start, end).inflate(1.5);
            for (LivingEntity e : c.level.getEntitiesOfClass(LivingEntity.class, box, e -> isEnemy(c.p, e))) {
                c.hurt(e, (float) (6 * c.power));
                e.knockback(0.8, -look.x, -look.z);
            }
            SoulFX.line(c.level, start, end, 24, c.color, 0.7f);
            c.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2f);
            return true;
        }
    },
    ROAR(12, 160) {
        @Override
        boolean cast(Ctx c) {
            double r = 6 + c.power * 0.5;
            for (LivingEntity e : c.around(r)) {
                Vec3 d = e.position().subtract(c.p.position()).normalize();
                c.hurt(e, (float) (3 * c.power));
                e.knockback(1.2 + c.power * 0.05, -d.x, -d.z);
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100 + c.ring * 20, 1));
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60 + c.ring * 10, 2));
            }
            for (int i = 0; i < 4; i++) SoulFX.ring(c.level, c.p.position().add(0, 0.3 + i * 0.5, 0), 1.5 + i * 1.5, 36, c.color, 0.8f);
            c.sound(SoundEvents.RAVAGER_ROAR, 0.8f);
            return true;
        }
    },
    EMPOWER(15, 400) {
        @Override
        boolean cast(Ctx c) {
            int dur = 200 + c.ring * 40;
            int amp = Math.min(4, (int) (c.power / 3));
            c.p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, amp));
            c.p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, Math.min(3, amp)));
            c.p.addEffect(new MobEffectInstance(MobEffects.JUMP, dur, 1));
            c.d.empowerTicks = dur;
            SoulFX.column(c.level, c.p.position(), 2.6, 30, c.color);
            SoulFX.runes(c.level, c.p.position().add(0, 1, 0), 20, 1.0, c.color);
            c.sound(SoundEvents.BEACON_POWER_SELECT, 1.4f);
            return true;
        }
    },
    BOLT(6, 30) {
        @Override
        boolean cast(Ctx c) {
            Vec3 dir = c.p.getLookAngle();
            int kind = c.d.soul == MartialSoul.FROST_LILY ? SoulBoltEntity.FROST
                    : c.d.soul == MartialSoul.JADE_SERPENT ? SoulBoltEntity.POISON : SoulBoltEntity.PLAIN;
            SoulBoltEntity.shoot(c.level, c.p, dir, 1.6f, (float) (7 * c.power), c.color, 0.6f + (float) c.power * 0.03f, kind);
            c.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.6f);
            return true;
        }
    },
    BARRAGE(14, 120) {
        @Override
        boolean cast(Ctx c) {
            int n = 5 + c.ring;
            Vec3 look = c.p.getLookAngle();
            for (int i = 0; i < n; i++) {
                double off = (i - (n - 1) / 2.0) * 0.12;
                Vec3 dir = look.yRot((float) off).add(0, (c.level.random.nextDouble() - 0.5) * 0.08, 0);
                int kind = c.d.soul == MartialSoul.FROST_LILY ? SoulBoltEntity.FROST : SoulBoltEntity.PLAIN;
                SoulBoltEntity.shoot(c.level, c.p, dir, 1.4f, (float) (4 * c.power), c.color, 0.45f, kind);
            }
            c.sound(SoundEvents.TRIDENT_THROW, 1.3f);
            return true;
        }
    },
    BLINK(10, 80) {
        @Override
        boolean cast(Ctx c) {
            Vec3 eye = c.p.getEyePosition();
            double range = 8 + c.power * 0.6;
            Vec3 target = eye.add(c.p.getLookAngle().scale(range));
            BlockHitResult hit = c.level.clip(new ClipContext(eye, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, c.p));
            Vec3 dest = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation().subtract(c.p.getLookAngle().scale(0.8)) : target;
            SoulFX.burst(c.level, c.p.position().add(0, 1, 0), 40, 0.4, c.color, 0.6f);
            c.p.teleportTo(dest.x, dest.y - 1.0, dest.z);
            c.p.fallDistance = 0;
            SoulFX.burst(c.level, dest, 40, 0.4, c.color, 0.6f);
            c.p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 40, 0, false, false));
            c.sound(SoundEvents.ENDERMAN_TELEPORT, 1.5f);
            return true;
        }
    },
    SLAM(16, 140) {
        @Override
        boolean cast(Ctx c) {
            ShockwaveEntity.spawn(c.level, c.p, c.p.position(), (float) (6 + c.power * 0.6), (float) (8 * c.power), c.color, 18, ShockwaveEntity.WAVE);
            c.p.setDeltaMovement(c.p.getDeltaMovement().add(0, 0.3, 0));
            c.p.hurtMarked = true;
            c.sound(SoundEvents.GENERIC_EXPLODE, 0.7f);
            return true;
        }
    },
    ROOT(12, 140) {
        @Override
        boolean cast(Ctx c) {
            double r = 5 + c.power * 0.5;
            for (LivingEntity e : c.around(r)) {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80 + c.ring * 20, 6));
                e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                c.hurt(e, (float) (2.5 * c.power));
                e.setDeltaMovement(0, -0.2, 0);
                SoulFX.spiral(c.level, e.position(), 0.8, 2.0, 24, c.color, c.level.random.nextDouble() * 6);
            }
            c.sound(SoundEvents.VINE_STEP, 0.6f);
            return true;
        }
    },
    HEAL(14, 200) {
        @Override
        boolean cast(Ctx c) {
            float amount = (float) (4 + 2.5 * c.power);
            for (LivingEntity e : c.level.getEntitiesOfClass(LivingEntity.class, c.p.getBoundingBox().inflate(8), e -> e == c.p || !isEnemy(c.p, e))) {
                e.heal(amount);
                e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
                SoulFX.spiral(c.level, e.position(), 0.9, 2.2, 30, c.color, 0);
            }
            c.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.8f);
            return true;
        }
    },
    SHIELD(14, 300) {
        @Override
        boolean cast(Ctx c) {
            int dur = 200 + c.ring * 30;
            c.p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, dur, Math.min(3, 1 + (int) (c.power / 5))));
            c.p.setAbsorptionAmount(c.p.getAbsorptionAmount() + (float) (4 + c.power * 2));
            for (int i = 0; i < 3; i++) SoulFX.ring(c.level, c.p.position().add(0, 0.4 + i * 0.7, 0), 1.2, 28, c.color, 0.6f);
            c.sound(SoundEvents.ARMOR_EQUIP_NETHERITE, 1.0f);
            return true;
        }
    },
    LIGHTNING(18, 160) {
        @Override
        boolean cast(Ctx c) {
            List<LivingEntity> list = c.around(10 + c.power * 0.5);
            list.sort(Comparator.comparingDouble(e -> e.distanceToSqr(c.p)));
            int n = Math.min(list.size(), 2 + c.ring / 2);
            if (n == 0) {
                Vec3 at = c.lookPoint(16);
                strike(c, at);
                return true;
            }
            for (int i = 0; i < n; i++) {
                LivingEntity e = list.get(i);
                strike(c, e.position());
                c.hurt(e, (float) (6 * c.power));
            }
            return true;
        }

        private void strike(Ctx c, Vec3 at) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(c.level);
            if (bolt != null) {
                bolt.moveTo(at);
                bolt.setVisualOnly(true);
                c.level.addFreshEntity(bolt);
            }
            SoulFX.burst(c.level, at.add(0, 0.5, 0), 30, 0.6, c.color, 0.7f);
        }
    },
    FROST_NOVA(16, 180) {
        @Override
        boolean cast(Ctx c) {
            double r = 6 + c.power * 0.5;
            for (LivingEntity e : c.around(r)) {
                e.setTicksFrozen(Math.max(e.getTicksFrozen(), 200));
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 4));
                c.hurt(e, (float) (5 * c.power));
            }
            ShockwaveEntity.spawn(c.level, c.p, c.p.position(), (float) r, 0, c.color, 14, ShockwaveEntity.WAVE);
            c.level.sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, c.p.getX(), c.p.getY() + 1, c.p.getZ(), 120, r / 2, 1, r / 2, 0.05);
            c.sound(SoundEvents.GLASS_BREAK, 0.6f);
            return true;
        }
    },
    POISON_CLOUD(14, 200) {
        @Override
        boolean cast(Ctx c) {
            Vec3 at = c.lookPoint(10);
            ShockwaveEntity.spawn(c.level, c.p, at, (float) (3 + c.power * 0.3), (float) (1.5 * c.power), c.color, 120, ShockwaveEntity.POISON_FIELD);
            c.sound(SoundEvents.BREWING_STAND_BREW, 0.8f);
            return true;
        }
    },
    FLAME_BURST(14, 120) {
        @Override
        boolean cast(Ctx c) {
            Vec3 look = c.p.getLookAngle();
            for (LivingEntity e : c.cone(7 + c.power * 0.4, 0.6)) {
                e.setSecondsOnFire(5 + c.ring);
                c.hurt(e, (float) (5 * c.power));
            }
            Vec3 eye = c.p.getEyePosition();
            for (int i = 0; i < 60; i++) {
                Vec3 d = look.add((c.level.random.nextDouble() - 0.5) * 0.5, (c.level.random.nextDouble() - 0.5) * 0.4, (c.level.random.nextDouble() - 0.5) * 0.5).normalize();
                double s = 0.5 + c.level.random.nextDouble() * 0.6;
                c.level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, eye.x, eye.y - 0.2, eye.z, 0, d.x, d.y, d.z, s);
            }
            c.sound(SoundEvents.BLAZE_SHOOT, 0.7f);
            return true;
        }
    },
    WEAKEN(12, 200) {
        @Override
        boolean cast(Ctx c) {
            for (LivingEntity e : c.around(10)) {
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 2));
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, Math.min(2, c.ring / 3)));
                SoulFX.runes(c.level, e.position().add(0, e.getBbHeight() + 0.3, 0), 8, 0.3, c.color);
            }
            c.sound(SoundEvents.EVOKER_CAST_SPELL, 1.0f);
            return true;
        }
    },
    REFLECT(18, 400) {
        @Override
        boolean cast(Ctx c) {
            c.d.reflectTicks = 120 + c.ring * 20;
            for (int i = 0; i < 4; i++) SoulFX.ring(c.level, c.p.position().add(0, 0.2 + i * 0.6, 0), 1.0, 32, c.color, 0.7f);
            c.sound(SoundEvents.AMETHYST_CLUSTER_PLACE, 1.4f);
            return true;
        }
    },
    TOOL_STRIKE(8, 40) {
        @Override
        boolean cast(Ctx c) {
            Vec3 look = c.p.getLookAngle();
            boolean hitAny = false;
            for (LivingEntity e : c.cone(4.5, 0.5)) {
                c.hurt(e, (float) (9 * c.power));
                e.knockback(1.5 + c.power * 0.05, -look.x, -look.z);
                e.setDeltaMovement(e.getDeltaMovement().add(0, 0.4, 0));
                SoulFX.burst(c.level, e.position().add(0, e.getBbHeight() / 2, 0), 20, 0.3, c.color, 0.6f);
                hitAny = true;
            }
            c.p.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
            c.sound(hitAny ? SoundEvents.ANVIL_LAND : SoundEvents.PLAYER_ATTACK_SWEEP, 0.9f);
            return true;
        }
    },
    PULL(14, 160) {
        @Override
        boolean cast(Ctx c) {
            Vec3 center = c.lookPoint(8);
            for (LivingEntity e : c.level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(9), e -> isEnemy(c.p, e))) {
                Vec3 v = c.p.position().subtract(e.position()).normalize().scale(1.4);
                e.setDeltaMovement(v.x, 0.35, v.z);
                e.hurtMarked = true;
                c.hurt(e, (float) (3 * c.power));
                SoulFX.line(c.level, c.p.position().add(0, 1, 0), e.position().add(0, 1, 0), 14, c.color, 0.35f);
            }
            c.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 0.6f);
            return true;
        }
    },
    SPIRIT_SWARM(16, 180) {
        @Override
        boolean cast(Ctx c) {
            // Рой духовных огоньков: самонаводящиеся снаряды к ближайшим врагам
            List<LivingEntity> list = c.around(16);
            list.sort(Comparator.comparingDouble(e -> e.distanceToSqr(c.p)));
            int n = 4 + c.ring;
            for (int i = 0; i < n; i++) {
                Vec3 dir;
                if (!list.isEmpty()) {
                    LivingEntity t = list.get(i % list.size());
                    dir = t.position().add(0, t.getBbHeight() / 2, 0).subtract(c.p.getEyePosition()).normalize();
                } else dir = c.p.getLookAngle();
                dir = dir.add((c.level.random.nextDouble() - 0.5) * 0.25, 0.1 + c.level.random.nextDouble() * 0.15, (c.level.random.nextDouble() - 0.5) * 0.25);
                SoulBoltEntity.shoot(c.level, c.p, dir, 0.9f + c.level.random.nextFloat() * 0.3f, (float) (3.5 * c.power), c.color, 0.4f, SoulBoltEntity.PLAIN);
            }
            c.sound(SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 1.3f);
            return true;
        }
    },
    BLADE_STORM(18, 220) {
        @Override
        boolean cast(Ctx c) {
            // Вихрь клинков/когтей/лепестков вокруг мастера
            ShockwaveEntity.spawn(c.level, c.p, c.p.position(), (float) (3.5 + c.power * 0.15), (float) (2.2 * c.power), c.color, 70, ShockwaveEntity.DOMAIN);
            c.p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 70, 1));
            c.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.5f);
            return true;
        }
    },
    LEAP_SLAM(16, 160) {
        @Override
        boolean cast(Ctx c) {
            Vec3 look = c.p.getLookAngle().multiply(1, 0, 1).normalize();
            c.p.setDeltaMovement(look.x * 1.2, 1.15, look.z * 1.2);
            c.p.hurtMarked = true;
            c.d.slamPending = true;
            c.sound(SoundEvents.RAVAGER_ROAR, 1.3f);
            return true;
        }
    },
    GRAVITY_WELL(40, 1600) {
        @Override
        boolean cast(Ctx c) {
            Vec3 at = c.lookPoint(20);
            ShockwaveEntity.spawn(c.level, c.p, at, (float) (7 + c.power * 0.3), (float) (3 * c.power), c.color, 120, ShockwaveEntity.GRAVITY);
            c.sound(SoundEvents.PORTAL_TRIGGER, 0.5f);
            return true;
        }
    },
    STARFALL(60, 2400) {
        @Override
        boolean cast(Ctx c) {
            Vec3 at = c.lookPoint(36);
            int n = 7 + c.ring;
            for (int i = 0; i < n; i++) {
                double a = c.level.random.nextDouble() * Math.PI * 2, r = c.level.random.nextDouble() * 8;
                Vec3 target = at.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                Vec3 from = target.add((c.level.random.nextDouble() - 0.5) * 6, 26 + i * 2.5, (c.level.random.nextDouble() - 0.5) * 6);
                SoulBoltEntity b = SoulBoltEntity.shoot(c.level, c.p, target.subtract(from).normalize(), 1.1f, (float) (8 * c.power), c.color, 1.3f, SoulBoltEntity.METEOR);
                b.moveTo(from.x, from.y, from.z);
            }
            c.sound(SoundEvents.ELDER_GUARDIAN_CURSE, 0.8f);
            return true;
        }
    },
    DOMAIN(30, 900) {
        @Override
        boolean cast(Ctx c) {
            int dur = 200 + c.ring * 20;
            c.d.domainTicks = dur;
            ShockwaveEntity.spawn(c.level, c.p, c.p.position(), (float) (8 + c.power * 0.3), (float) (1.0 * c.power), c.color, dur, ShockwaveEntity.DOMAIN);
            c.sound(SoundEvents.END_PORTAL_SPAWN, 0.9f);
            return true;
        }
    },
    TRUE_BODY(40, 1800) {
        @Override
        boolean cast(Ctx c) {
            int dur = 600 + c.ring * 60;
            c.d.trueBodyTicks = dur;
            c.p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 3));
            c.p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, dur, 2));
            c.p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 1));
            c.p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 1));
            c.p.heal(c.p.getMaxHealth());
            SoulFX.column(c.level, c.p.position(), 8, 80, c.color);
            for (int i = 0; i < 6; i++) SoulFX.ring(c.level, c.p.position().add(0, i, 0), 3 - i * 0.3, 48, c.color, 1.0f);
            c.sound(SoundEvents.ENDER_DRAGON_GROWL, 0.7f);
            c.sound(SoundEvents.WITHER_SPAWN, 1.2f);
            return true;
        }
    },
    METEOR(60, 2400) {
        @Override
        boolean cast(Ctx c) {
            Vec3 at = c.lookPoint(40);
            Vec3 from = at.add(-6, 30, -6);
            SoulBoltEntity bolt = SoulBoltEntity.shoot(c.level, c.p, at.subtract(from).normalize(), 1.2f, (float) (20 * c.power), c.color, 3.0f, SoulBoltEntity.METEOR);
            bolt.moveTo(from.x, from.y, from.z);
            SoulFX.ring(c.level, at.add(0, 0.2, 0), 6, 64, c.color, 1.2f);
            SoulFX.runes(c.level, at.add(0, 0.5, 0), 40, 3, c.color);
            c.sound(SoundEvents.ELDER_GUARDIAN_CURSE, 0.6f);
            return true;
        }
    };

    public final int manaCost;
    public final int cooldown;

    SkillEffect(int manaCost, int cooldown) {
        this.manaCost = manaCost;
        this.cooldown = cooldown;
    }

    abstract boolean cast(Ctx c);

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public int cost(int ringIndex) {
        return (int) (manaCost * (1 + ringIndex * 0.35));
    }

    /** Запуск навыка. Возвращает true, если навык сработал. */
    public boolean execute(ServerPlayer p, SoulData d, int ringIndex) {
        int age = d.ringAge(ringIndex);
        double power = (1 + d.level * 0.04) * RingAge.power(age) * d.soul.powerMult * (d.ringDivine(ringIndex) ? 2.0 : 1.0);
        if (d.trueBodyTicks > 0) power *= 1.5;
        Aspect aspect = d.ringAspect(ringIndex);
        int color = mix(mix(d.soul.color, aspect.color, 0.45), RingAge.glowColor(age), 0.25);
        Ctx c = new Ctx(p, (ServerLevel) p.level(), d, ringIndex, power, color);
        c.aspect = aspect;
        boolean ok = cast(c);
        if (ok) {
            SkillMod mod = d.soul.mod(ringIndex);
            if (mod != null) mod.onCast(p, this, d, ringIndex, power, color);
            if (ringIndex == 8) UltimateCinematic.start(p, d, power, color);
            // Кольцо, которое использовано, вспыхивает вокруг игрока
            SoulFX.ring(c.level, p.position().add(0, 0.2 + ringIndex * 0.22, 0), 0.9, 30, RingAge.glowColor(age), 0.55f);
            SoulFX.fx(c.level, SoulFX.Fx.CAST_POSE, p.position(), Vec3.ZERO, color, 1, this == TRUE_BODY ? 40 : 14, p.getId(), poseFor(this));
            visual(c, age);
            c.level.sendParticles(c.aspect.particle(), p.getX(), p.getY() + 1, p.getZ(), 30, 0.6, 0.8, 0.6, 0.04);
        }
        return ok;
    }

    /** Повтор навыка модификатором «Эхо» (без затрат силы души). */
    void castEcho(ServerPlayer p, SoulData d, int ringIndex, double power) {
        Aspect aspect = d.ringAspect(ringIndex);
        int color = mix(mix(d.soul.color, aspect.color, 0.45), RingAge.glowColor(d.ringAge(ringIndex)), 0.25);
        Ctx c = new Ctx(p, (ServerLevel) p.level(), d, ringIndex, power, color);
        c.aspect = aspect;
        if (this != TRUE_BODY && this != DOMAIN && cast(c)) visual(c, d.ringAge(ringIndex));
    }

    /** Поза мастера при касте: 0 — рука вперёд, 1 — обе руки вперёд, 2 — руки вверх, 3 — удар сверху. */
    private static int poseFor(SkillEffect s) {
        return switch (s) {
            case BOLT, BARRAGE, LIGHTNING, WEAKEN, POISON_CLOUD, PULL, SPIRIT_SWARM -> 0;
            case ROAR, FROST_NOVA, FLAME_BURST, HEAL, SHIELD, REFLECT, ROOT -> 1;
            case EMPOWER, DOMAIN, TRUE_BODY, METEOR, STARFALL, GRAVITY_WELL -> 2;
            default -> 3;
        };
    }

    /** Объёмные эффекты навыка (меши на клиенте). */
    private void visual(Ctx c, int age) {
        ServerPlayer p = c.p;
        Vec3 pos = p.position();
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        int col = c.color;
        int glow = RingAge.glowColor(age);
        float pw = (float) Math.min(3.0, 0.7 + c.power * 0.08);
        // Вихрь энергии души вокруг мастера на каждом навыке (растёт с номером кольца)
        SoulFX.fx(c.level, SoulFX.Fx.SPIRAL, pos, Vec3.ZERO, col, 0.9f + c.ring * 0.25f, 26 + c.ring * 3, p.getId(), c.ring);
        switch (this) {
            case DASH_STRIKE -> {
                SoulFX.fx(c.level, SoulFX.Fx.SLASH, eye.add(look.scale(2)), look, col, 2.5f * pw, 10, -1, 0);
                SoulFX.fx(c.level, SoulFX.Fx.BEAM, pos.add(0, 1, 0), look.multiply(1, 0.15, 1).normalize(), col, 7, 8, -1);
                SoulFX.fx(c.level, SoulFX.Fx.SHAKE, pos, Vec3.ZERO, 0, 0.3f, 8, -1);
            }
            case ROAR -> {
                SoulFX.fx(c.level, SoulFX.Fx.SPHERE, eye, Vec3.ZERO, col, 7 * pw, 14, -1);
                for (int i = 0; i < 3; i++) SoulFX.fx(c.level, SoulFX.Fx.RING_BURST, pos.add(0, 0.4 + i * 0.6, 0), Vec3.ZERO, col, 5 + i * 2, 12 + i * 3, -1);
                SoulFX.fx(c.level, SoulFX.Fx.SHAKE, pos, Vec3.ZERO, 0, 0.5f, 12, -1);
            }
            case EMPOWER -> {
                SoulFX.fx(c.level, SoulFX.Fx.PILLAR, pos, Vec3.ZERO, col, 4, 30, p.getId());
                SoulFX.fx(c.level, SoulFX.Fx.GLYPH_CIRCLE, pos, Vec3.ZERO, glow, 2.5f, 40, p.getId());
            }
            case BOLT, BARRAGE -> SoulFX.fx(c.level, SoulFX.Fx.GLYPH_CIRCLE, eye.add(look.scale(1.2)), look, col, 1.0f, 12, -1, 1);
            case BLINK -> {
                SoulFX.fx(c.level, SoulFX.Fx.SPHERE, pos.add(0, 1, 0), Vec3.ZERO, col, 1.5f, 10, -1);
                SoulFX.fx(c.level, SoulFX.Fx.SLASH, eye, look, col, 3, 8, -1, 0);
            }
            case SLAM, TOOL_STRIKE -> {
                SoulFX.fx(c.level, SoulFX.Fx.SLASH, eye.add(look.scale(1.5)), look, col, 3.2f * pw, 10, -1, 2);
                SoulFX.fx(c.level, SoulFX.Fx.RING_BURST, pos.add(0, 0.1, 0), Vec3.ZERO, col, 6 * pw, 14, -1);
                SoulFX.fx(c.level, SoulFX.Fx.SHAKE, pos, Vec3.ZERO, 0, 0.6f, 12, -1);
            }
            case ROOT, POISON_CLOUD, WEAKEN -> SoulFX.fx(c.level, SoulFX.Fx.GLYPH_CIRCLE, this == POISON_CLOUD ? c.lookPoint(10) : pos, Vec3.ZERO, col, 5 * pw, 50, -1);
            case HEAL -> {
                SoulFX.fx(c.level, SoulFX.Fx.PILLAR, pos, Vec3.ZERO, 0x9CFFB0, 3, 30, p.getId());
                SoulFX.fx(c.level, SoulFX.Fx.GLYPH_CIRCLE, pos, Vec3.ZERO, col, 8, 40, -1);
            }
            case SHIELD, REFLECT -> SoulFX.fx(c.level, SoulFX.Fx.SPHERE, pos.add(0, 1, 0), Vec3.ZERO, col, 1.5f, this == REFLECT ? 120 : 60, p.getId());
            case LIGHTNING -> SoulFX.fx(c.level, SoulFX.Fx.SHAKE, pos, Vec3.ZERO, 0, 0.4f, 10, -1);
            case FROST_NOVA -> {
                SoulFX.fx(c.level, SoulFX.Fx.SPHERE, pos.add(0, 1, 0), Vec3.ZERO, 0xD8F6FF, 7 * pw, 16, -1);
                SoulFX.fx(c.level, SoulFX.Fx.GLYPH_CIRCLE, pos, Vec3.ZERO, col, 6 * pw, 30, -1);
            }
            case FLAME_BURST -> SoulFX.fx(c.level, SoulFX.Fx.BEAM, eye.subtract(0, 0.2, 0), look, 0xFF7A1E, 8, 12, -1, 1);
            case DOMAIN -> {
                SoulFX.fx(c.level, SoulFX.Fx.PILLAR, pos, Vec3.ZERO, col, 8, 40, p.getId());
                SoulFX.fx(c.level, SoulFX.Fx.SHAKE, pos, Vec3.ZERO, 0, 0.5f, 20, -1);
            }
            case TRUE_BODY -> {
                SoulFX.fx(c.level, SoulFX.Fx.PILLAR, pos, Vec3.ZERO, col, 14, 60, p.getId());
                SoulFX.fx(c.level, SoulFX.Fx.GLYPH_CIRCLE, pos, Vec3.ZERO, glow, 6, 80, p.getId());
                SoulFX.fx(c.level, SoulFX.Fx.SPHERE, pos.add(0, 1, 0), Vec3.ZERO, col, 10, 25, -1);
                SoulFX.fx(c.level, SoulFX.Fx.SHAKE, pos, Vec3.ZERO, 0, 1.2f, 30, -1);
            }
            case PULL -> SoulFX.fx(c.level, SoulFX.Fx.GLYPH_CIRCLE, c.lookPoint(8), Vec3.ZERO, col, 5, 20, -1);
            case SPIRIT_SWARM -> SoulFX.fx(c.level, SoulFX.Fx.GLYPH_CIRCLE, eye.add(0, 0.5, 0), Vec3.ZERO, col, 1.8f, 20, p.getId(), 0);
            case BLADE_STORM -> {
                for (int i = 0; i < 3; i++) SoulFX.fx(c.level, SoulFX.Fx.SLASH, pos.add(0, 0.6 + i * 0.5, 0), new Vec3(0, 1, 0), col, 3.5f, 20 + i * 8, p.getId(), 1);
                SoulFX.fx(c.level, SoulFX.Fx.SHAKE, pos, Vec3.ZERO, 0, 0.3f, 10, -1);
            }
            case LEAP_SLAM -> SoulFX.fx(c.level, SoulFX.Fx.RING_BURST, pos.add(0, 0.1, 0), Vec3.ZERO, col, 3, 10, -1);
            case GRAVITY_WELL -> {
                Vec3 at = c.lookPoint(20);
                SoulFX.fx(c.level, SoulFX.Fx.GLYPH_CIRCLE, at, Vec3.ZERO, col, 8, 120, -1);
                SoulFX.fx(c.level, SoulFX.Fx.SPHERE, at.add(0, 2, 0), Vec3.ZERO, 0x100818, 2.5f, 120, -1);
                SoulFX.fx(c.level, SoulFX.Fx.PILLAR, pos, Vec3.ZERO, col, 6, 30, p.getId());
            }
            case STARFALL -> {
                Vec3 at = c.lookPoint(36);
                SoulFX.fx(c.level, SoulFX.Fx.GLYPH_CIRCLE, at, Vec3.ZERO, col, 9, 80, -1);
                SoulFX.fx(c.level, SoulFX.Fx.PILLAR, pos, Vec3.ZERO, col, 10, 40, p.getId());
                SoulFX.fx(c.level, SoulFX.Fx.SHAKE, pos, Vec3.ZERO, 0, 0.6f, 40, -1);
            }
            case METEOR -> {
                Vec3 at = c.lookPoint(40);
                SoulFX.fx(c.level, SoulFX.Fx.GLYPH_CIRCLE, at, Vec3.ZERO, col, 7, 60, -1);
                SoulFX.fx(c.level, SoulFX.Fx.PILLAR, pos, Vec3.ZERO, col, 10, 40, p.getId());
                SoulFX.fx(c.level, SoulFX.Fx.SHAKE, pos, Vec3.ZERO, 0, 0.8f, 30, -1);
            }
            default -> {}
        }
    }

    public static int mix(int a, int b, double t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (g << 8) | bl;
    }

    /** Применяет урон и дополнительный эффект аспекта (используется и снарядами, и волнами). */
    public static void hit(Player p, LivingEntity e, float amount, Aspect aspect, int ring) {
        var src = p.damageSources();
        SkillMod smod = SoulCapability.get(p).soul.mod(ring);
        if (smod != null) amount = smod.onHit(p, e, amount, aspect, ring);
        switch (aspect) {
            case FIRE -> { e.hurt(src.playerAttack(p), amount); e.setSecondsOnFire(3 + ring / 2); }
            case FROST -> { e.hurt(src.playerAttack(p), amount); e.setTicksFrozen(Math.max(e.getTicksFrozen(), 160)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2)); }
            case THUNDER -> {
                e.hurt(src.playerAttack(p), amount * 1.1f);
                if (p.getRandom().nextInt(4) == 0 && p.level() instanceof ServerLevel sl) {
                    LightningBolt b = EntityType.LIGHTNING_BOLT.create(sl);
                    if (b != null) { b.moveTo(e.position()); b.setVisualOnly(true); sl.addFreshEntity(b); }
                    e.hurt(src.lightningBolt(), amount * 0.3f);
                }
            }
            case POISON -> { e.hurt(src.playerAttack(p), amount * 0.85f); e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1 + ring / 3)); }
            case SHADOW -> { e.hurt(src.playerAttack(p), amount); e.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, ring / 4)); e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0)); }
            case EARTH -> { e.hurt(src.playerAttack(p), amount * 1.15f); e.setDeltaMovement(e.getDeltaMovement().add(0, 0.35, 0)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1)); }
            case WIND -> { e.hurt(src.playerAttack(p), amount * 0.9f); Vec3 k = e.position().subtract(p.position()).normalize(); e.knockback(1.2, -k.x, -k.z); }
            case LIGHT -> { e.hurt(src.playerAttack(p), e.isInvertedHealAndHarm() ? amount * 1.8f : amount); e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0)); }
            case LIFE -> { e.hurt(src.playerAttack(p), amount * 0.9f); p.heal(amount * 0.2f); }
            case MOON -> { e.hurt(src.playerAttack(p), p.level().isNight() ? amount * 1.4f : amount); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0)); }
            case WATER -> {
                e.hurt(src.playerAttack(p), e.isInWaterOrRain() ? amount * 1.35f : amount);
                Vec3 k = e.position().subtract(p.position()).normalize();
                e.knockback(0.8, -k.x, -k.z);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
                e.clearFire();
            }
            case DRAGON -> {
                // Драконья мощь: чистый урон + страх (слабость и медлительность)
                e.hurt(src.playerAttack(p), amount * 1.2f);
                e.hurt(src.magic(), amount * 0.15f);
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
            }
        }
        // Особая сила кольца мутанта
        com.soulcontinent.entity.Mutation mu = SoulCapability.get(p).ringMutation(ring);
        switch (mu) {
            case GIANT -> e.setDeltaMovement(e.getDeltaMovement().add(0, 0.5, 0));
            case BLOODLUST -> p.heal(amount * 0.15f);
            case CRYSTAL -> p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 0));
            case STORM -> { if (p.getRandom().nextInt(3) == 0) e.hurt(src.lightningBolt(), amount * 0.4f); }
            case INFERNO -> e.setSecondsOnFire(6);
            case FROST -> { e.setTicksFrozen(Math.max(e.getTicksFrozen(), 200)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3)); }
            case SPECTRAL -> e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
            case VOID -> e.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
            case GOLDEN -> e.hurt(src.magic(), amount * 0.25f);
            default -> {}
        }
        if (p.level() instanceof ServerLevel sl) {
            if (mu != com.soulcontinent.entity.Mutation.NONE)
                sl.sendParticles(com.soulcontinent.particle.SoulParticleOptions.flare(mu.color, 0.5f, 20), e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 6, 0.3, 0.3, 0.3, 0.05);
            sl.sendParticles(aspect.particle(), e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 8, 0.3, 0.3, 0.3, 0.03);
        }
    }

    public static boolean isEnemy(Player p, LivingEntity e) {
        if (e == p || !e.isAlive() || e.isAlliedTo(p)) return false;
        if (e instanceof TamableAnimal t && t.isOwnedBy(p)) return false;
        if (e instanceof Player other) {
            return p.getServer() != null && p.getServer().isPvpAllowed() && p.canHarmPlayer(other);
        }
        return !(e instanceof net.minecraft.world.entity.decoration.ArmorStand);
    }

    static final class Ctx {
        final ServerPlayer p;
        final ServerLevel level;
        final SoulData d;
        final int ring;
        final double power;
        final int color;
        Aspect aspect = Aspect.MOON;

        Ctx(ServerPlayer p, ServerLevel level, SoulData d, int ring, double power, int color) {
            this.p = p;
            this.level = level;
            this.d = d;
            this.ring = ring;
            this.power = power;
            this.color = color;
        }

        List<LivingEntity> around(double r) {
            return level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r), e -> isEnemy(p, e) && e.distanceToSqr(p) <= r * r);
        }

        List<LivingEntity> cone(double range, double minDot) {
            Vec3 eye = p.getEyePosition();
            Vec3 look = p.getLookAngle();
            return level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range), e -> {
                if (!isEnemy(p, e)) return false;
                Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
                double len = to.length();
                return len <= range && (len < 1.5 || to.normalize().dot(look) >= minDot);
            });
        }

        Vec3 lookPoint(double range) {
            Vec3 eye = p.getEyePosition();
            BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            return hit.getLocation();
        }

        /** Урон навыка с эффектом аспекта кольца. */
        void hurt(LivingEntity e, float amount) {
            hit(p, e, amount, aspect, ring);
        }

        void sound(SoundEvent s, float pitch) {
            level.playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, 1.2f, pitch);
        }
    }
}
