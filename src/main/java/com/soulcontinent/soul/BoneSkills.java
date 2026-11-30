package com.soulcontinent.soul;

import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.entity.ShockwaveEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.phys.Vec3;

/**
 * Способности костей души. Каждая кость даёт свою активную способность (клавиша B) и пассивный эффект:
 * левая нога — двойной прыжок, внешняя кость с крыльями — полёт при выпущенной душе, с лапами паука — лазание по стенам.
 */
public final class BoneSkills {
    private BoneSkills() {}

    public static final int[] COOLDOWNS = {300, 600, 160, 200, 120, 240, 400};
    public static final int[] COSTS = {20, 30, 18, 22, 10, 25, 30};

    public static BeastSpecies.External externalOf(SoulData d) {
        SoulData.Bone b = d.bones.get(SoulBoneType.EXTERNAL);
        return b == null ? null : BeastSpecies.byId(b.species()).external;
    }

    public static void cast(ServerPlayer p, SoulData d) {
        if (d.bones.isEmpty()) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.no_bones").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        SoulBoneType[] owned = d.bones.keySet().toArray(new SoulBoneType[0]);
        SoulBoneType t = owned[Math.floorMod(d.selectedBone, owned.length)];
        int i = t.ordinal();
        if (d.boneCooldowns[i] > 0) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.cooldown", String.format("%.1f", d.boneCooldowns[i] / 20f)).withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (d.mana < COSTS[i]) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.no_mana").withStyle(ChatFormatting.BLUE), true);
            return;
        }
        SoulData.Bone bone = d.bones.get(t);
        double power = RingAge.power(bone.age()) * (1 + d.level * 0.03);
        int col = RingAge.glowColor(bone.age());
        ServerLevel sl = p.serverLevel();
        Vec3 look = p.getLookAngle();
        switch (t) {
            case HEAD -> {
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(40), e -> e != p)) {
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 240, 0));
                    if (e.distanceTo(p) < 9 && SkillEffect.isEnemy(p, e)) {
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 5));
                        e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 2));
                        e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
                        e.hurt(p.damageSources().magic(), (float) (3 * power));
                    }
                }
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0));
                SoulFX.fx(sl, SoulFX.Fx.SPHERE, p.getEyePosition(), Vec3.ZERO, col, 9, 18, -1);
                SoulFX.fx(sl, SoulFX.Fx.GLYPH_CIRCLE, p.position(), Vec3.ZERO, col, 4, 30, p.getId());
                sound(p, SoundEvents.WARDEN_SONIC_BOOM, 1.6f);
            }
            case TORSO -> {
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 3));
                p.setAbsorptionAmount(p.getAbsorptionAmount() + (float) (6 + power * 3));
                SoulFX.fx(sl, SoulFX.Fx.SPHERE, p.position().add(0, 1, 0), Vec3.ZERO, 0xFFD700, 1.6f, 100, p.getId());
                sound(p, SoundEvents.ARMOR_EQUIP_NETHERITE, 0.7f);
            }
            case LEFT_ARM -> {
                for (int k = 0; k < 3; k++) {
                    SoulFX.fx(sl, SoulFX.Fx.CLAWS, p.getEyePosition().add(look.scale(1.5)), look, col, 2.2f, 10 + k * 3, p.getId(), k);
                }
                for (LivingEntity e : cone(p, 5.5, 0.4)) {
                    e.hurt(p.damageSources().playerAttack(p), (float) (8 * power));
                    e.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                }
                sound(p, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6f);
            }
            case RIGHT_ARM -> {
                SoulFX.fx(sl, SoulFX.Fx.FIST, p.getEyePosition(), look, col, 2.5f, 14, p.getId());
                for (LivingEntity e : cone(p, 7, 0.55)) {
                    e.hurt(p.damageSources().playerAttack(p), (float) (11 * power));
                    e.knockback(2.2, -look.x, -look.z);
                    e.setDeltaMovement(e.getDeltaMovement().add(0, 0.6, 0));
                }
                SoulFX.fx(sl, SoulFX.Fx.SHAKE, p.position(), Vec3.ZERO, 0, 0.7f, 12, -1);
                sound(p, SoundEvents.IRON_GOLEM_ATTACK, 0.6f);
            }
            case LEFT_LEG -> {
                Vec3 dash = look.multiply(1, 0, 1).normalize().scale(2.2).add(0, 0.35, 0);
                p.setDeltaMovement(dash);
                p.hurtMarked = true;
                p.fallDistance = 0;
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 2));
                SoulFX.fx(sl, SoulFX.Fx.RING_BURST, p.position().add(0, 0.2, 0), Vec3.ZERO, col, 2.5f, 10, -1);
                sound(p, SoundEvents.PHANTOM_FLAP, 1.4f);
            }
            case RIGHT_LEG -> {
                p.setDeltaMovement(p.getDeltaMovement().x, 1.25, p.getDeltaMovement().z);
                p.hurtMarked = true;
                d.slamPending = true;
                sound(p, SoundEvents.WARDEN_ATTACK_IMPACT, 0.8f);
            }
            case EXTERNAL -> externalSkill(p, d, bone, power, col);
        }
        d.mana -= COSTS[i];
        d.boneCooldowns[i] = COOLDOWNS[i];
        SoulFX.fx(sl, SoulFX.Fx.CAST_POSE, p.position(), Vec3.ZERO, col, 1, 14, p.getId(), 1);
        p.displayClientMessage(Component.translatable("boneskill.soulcontinent." + t.id).withStyle(s -> s.withColor(col)), true);
    }

    private static void externalSkill(ServerPlayer p, SoulData d, SoulData.Bone bone, double power, int col) {
        ServerLevel sl = p.serverLevel();
        BeastSpecies.External ext = BeastSpecies.byId(bone.species()).external;
        switch (ext) {
            case WINGS -> {
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(8), e -> SkillEffect.isEnemy(p, e))) {
                    Vec3 k = e.position().subtract(p.position()).normalize();
                    e.knockback(2.5, -k.x, -k.z);
                    e.hurt(p.damageSources().playerAttack(p), (float) (6 * power));
                }
                p.setDeltaMovement(p.getDeltaMovement().add(0, 1.0, 0));
                p.hurtMarked = true;
                SoulFX.fx(sl, SoulFX.Fx.WINGS_GUST, p.position().add(0, 1, 0), Vec3.ZERO, col, 6, 16, p.getId());
                sound(p, SoundEvents.ENDER_DRAGON_FLAP, 1.0f);
            }
            case LEGS -> {
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(8), e -> SkillEffect.isEnemy(p, e))) {
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 6));
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                    e.hurt(p.damageSources().playerAttack(p), (float) (4 * power));
                    SoulFX.line(sl, p.position().add(0, 1, 0), e.position().add(0, 1, 0), 16, 0xEDE6FF, 0.35f);
                }
                SoulFX.fx(sl, SoulFX.Fx.GLYPH_CIRCLE, p.position(), Vec3.ZERO, 0xEDE6FF, 8, 40, -1);
                sound(p, SoundEvents.SPIDER_AMBIENT, 0.5f);
            }
            case TAIL -> {
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(5), e -> SkillEffect.isEnemy(p, e))) {
                    Vec3 k = e.position().subtract(p.position()).normalize();
                    e.knockback(1.8, -k.x, -k.z);
                    e.hurt(p.damageSources().playerAttack(p), (float) (9 * power));
                }
                SoulFX.fx(sl, SoulFX.Fx.SLASH, p.position().add(0, 0.6, 0), new Vec3(0, 1, 0), col, 4.5f, 12, p.getId(), 1);
                sound(p, SoundEvents.PLAYER_ATTACK_SWEEP, 0.5f);
            }
            case HORNS -> {
                Vec3 look = p.getLookAngle().multiply(1, 0, 1).normalize();
                p.setDeltaMovement(look.scale(2.4).add(0, 0.2, 0));
                p.hurtMarked = true;
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().expandTowards(look.scale(8)).inflate(1.5), e -> SkillEffect.isEnemy(p, e))) {
                    e.hurt(p.damageSources().playerAttack(p), (float) (10 * power));
                    e.knockback(2.5, -look.x, -look.z);
                }
                SoulFX.fx(sl, SoulFX.Fx.BEAM, p.position().add(0, 1, 0), look, col, 8, 10, -1);
                sound(p, SoundEvents.RAVAGER_ROAR, 1.2f);
            }
            case SHELL -> {
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 2));
                d.reflectTicks = Math.max(d.reflectTicks, 160);
                SoulFX.fx(sl, SoulFX.Fx.SPHERE, p.position().add(0, 1, 0), Vec3.ZERO, 0x9ACF80, 1.8f, 160, p.getId());
                sound(p, SoundEvents.SHULKER_CLOSE, 0.7f);
            }
        }
    }

    /** Тик пассивных эффектов костей. */
    public static void tick(ServerPlayer p, SoulData d) {
        for (int i = 0; i < d.boneCooldowns.length; i++) if (d.boneCooldowns[i] > 0) d.boneCooldowns[i]--;
        if (p.onGround()) d.doubleJumpUsed = false;
        // Громовой топот: удар при приземлении
        if (d.slamPending && p.onGround() && p.tickCount % 1 == 0 && p.getDeltaMovement().y <= 0.01) {
            d.slamPending = false;
            SoulData.Bone b = d.bones.get(SoulBoneType.RIGHT_LEG);
            double power = b == null ? 1 : RingAge.power(b.age()) * (1 + d.level * 0.03);
            int col = b == null ? 0x66D9FF : RingAge.glowColor(b.age());
            ShockwaveEntity.spawn(p.level(), p, p.position(), (float) (7 + power), (float) (10 * power), col, 16, ShockwaveEntity.WAVE);
            for (int k = 0; k < 4; k++) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(p.level());
                if (bolt != null) {
                    double a = Math.PI / 2 * k;
                    bolt.moveTo(p.getX() + Math.cos(a) * 4, p.getY(), p.getZ() + Math.sin(a) * 4);
                    bolt.setVisualOnly(true);
                    p.level().addFreshEntity(bolt);
                }
            }
            SoulFX.fx(p.serverLevel(), SoulFX.Fx.SHAKE, p.position(), Vec3.ZERO, 0, 1.2f, 18, -1);
            p.fallDistance = 0;
        }
        if (d.slamPending) p.fallDistance = 0;

        BeastSpecies.External ext = externalOf(d);
        boolean creative = p.isCreative() || p.isSpectator();
        // Крылья: полёт всегда (в полёте медленно тратится сила души; при нуле — только планирование)
        boolean shouldFly = ext == BeastSpecies.External.WINGS && (d.mana > 1 || p.onGround());
        if (ext == BeastSpecies.External.WINGS && p.getAbilities().flying && !creative && p.tickCount % 10 == 0) d.mana = Math.max(0, d.mana - 1);
        if (!creative && p.getAbilities().mayfly != shouldFly) {
            p.getAbilities().mayfly = shouldFly;
            if (!shouldFly) p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
        if (shouldFly && p.getAbilities().flying && p.tickCount % 3 == 0) {
            SoulFX.burst(p.serverLevel(), p.position().add(0, 1.2, 0), 2, 0.6, RingAge.glowColor(d.bones.get(SoulBoneType.EXTERNAL).age()), 0.3f);
        }
        // Паучьи лапы: лазание по стенам
        if (ext == BeastSpecies.External.LEGS && p.horizontalCollision && !p.onGround()) {
            Vec3 m = p.getDeltaMovement();
            p.setDeltaMovement(m.x, Math.max(m.y, p.isShiftKeyDown() ? 0 : 0.22), m.z);
            p.fallDistance = 0;
            p.hurtMarked = true;
        }
        // Внешняя кость: планирование при приседании в воздухе (кроме крыльев — у них полёт)
        if (ext != null && ext != BeastSpecies.External.WINGS && !p.onGround() && p.isShiftKeyDown() && p.getDeltaMovement().y < -0.1) {
            p.setDeltaMovement(p.getDeltaMovement().multiply(1.02, 0.6, 1.02));
            p.fallDistance = 0;
            p.hurtMarked = true;
        }
        // Хвост: ловкость в воде и на суше; рога: устойчивость; панцирь: стойкость
        if (ext != null && p.tickCount % 80 == 0) {
            switch (ext) {
                case TAIL -> {
                    p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 120, 0, true, false));
                    p.addEffect(new MobEffectInstance(MobEffects.JUMP, 120, 0, true, false));
                }
                case HORNS -> p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0, true, false));
                case SHELL -> p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0, true, false));
                case LEGS -> p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 0, true, false));
                default -> {}
            }
            BeastSpecies src = BeastSpecies.byId(d.bones.get(SoulBoneType.EXTERNAL).species());
            if (src.aquatic()) p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 120, 0, true, false));
            if (src == BeastSpecies.FIRE_PHOENIX || src == BeastSpecies.LAVA_LIZARD || src == BeastSpecies.FLAME_CRANE)
                p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, true, false));
        }
        // Голова: ночное зрение при выпущенной душе
        if (d.released && d.bones.containsKey(SoulBoneType.HEAD) && p.tickCount % 100 == 0) {
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 320, 0, false, false));
        }
    }

    /** Двойной прыжок (кость левой ноги), запрос приходит с клиента при нажатии прыжка в воздухе. */
    public static void doubleJump(ServerPlayer p, SoulData d) {
        if (!d.bones.containsKey(SoulBoneType.LEFT_LEG) || d.doubleJumpUsed || p.onGround() || p.getAbilities().flying) return;
        d.doubleJumpUsed = true;
        Vec3 m = p.getDeltaMovement();
        Vec3 look = p.getLookAngle().multiply(1, 0, 1).normalize().scale(0.35);
        p.setDeltaMovement(m.x + look.x, 0.75, m.z + look.z);
        p.hurtMarked = true;
        p.fallDistance = 0;
        SoulFX.fx(p.serverLevel(), SoulFX.Fx.RING_BURST, p.position(), Vec3.ZERO, RingAge.glowColor(d.bones.get(SoulBoneType.LEFT_LEG).age()), 1.6f, 10, -1);
        sound(p, SoundEvents.PHANTOM_FLAP, 1.6f);
    }

    private static java.util.List<LivingEntity> cone(ServerPlayer p, double range, double minDot) {
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        return p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range), e -> {
            if (!SkillEffect.isEnemy(p, e)) return false;
            Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
            double len = to.length();
            return len <= range && (len < 1.5 || to.normalize().dot(look) >= minDot);
        });
    }

    private static void sound(ServerPlayer p, SoundEvent s, float pitch) {
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, 1.1f, pitch);
    }
}
