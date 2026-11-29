package com.soulcontinent.entity;

import com.soulcontinent.particle.SoulParticleOptions;
import com.soulcontinent.soul.SkillEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Ударная волна (расходящееся кольцо), домен (поле вокруг мастера) или ядовитое облако.
 */
public class ShockwaveEntity extends Entity {
    public static final int WAVE = 0, DOMAIN = 1, POISON_FIELD = 2, GRAVITY = 3;

    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(ShockwaveEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(ShockwaveEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(ShockwaveEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(ShockwaveEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(ShockwaveEntity.class, EntityDataSerializers.INT);

    private float damage;
    private UUID ownerUUID;
    private final Set<UUID> hit = new HashSet<>();

    public ShockwaveEntity(EntityType<? extends ShockwaveEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static ShockwaveEntity spawn(Level level, LivingEntity owner, Vec3 pos, float radius, float damage, int color, int duration, int mode) {
        ShockwaveEntity e = new ShockwaveEntity(com.soulcontinent.registry.ModEntities.SHOCKWAVE.get(), level);
        e.moveTo(pos.x, pos.y + 0.05, pos.z);
        e.damage = damage;
        if (owner != null) {
            e.ownerUUID = owner.getUUID();
            e.entityData.set(OWNER, owner.getId());
        }
        e.entityData.set(RADIUS, radius);
        e.entityData.set(COLOR, color);
        e.entityData.set(DURATION, Math.max(1, duration));
        e.entityData.set(MODE, mode);
        level.addFreshEntity(e);
        return e;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(RADIUS, 5f);
        entityData.define(COLOR, 0xFFFFFF);
        entityData.define(DURATION, 20);
        entityData.define(MODE, WAVE);
        entityData.define(OWNER, -1);
    }

    public float getMaxRadius() { return entityData.get(RADIUS); }
    public int getColor() { return entityData.get(COLOR); }
    public int getDuration() { return entityData.get(DURATION); }
    public int getMode() { return entityData.get(MODE); }
    public int getOwnerId() { return entityData.get(OWNER); }

    /** Текущий радиус: волна расширяется, домен «разворачивается» за 10 тиков. */
    public float currentRadius(float partial) {
        float t = tickCount + partial;
        if (getMode() == WAVE) return getMaxRadius() * Math.min(1f, t / getDuration());
        return getMaxRadius() * Math.min(1f, t / 10f);
    }

    private LivingEntity owner() {
        Entity e = level().getEntity(getOwnerId());
        return e instanceof LivingEntity le ? le : null;
    }

    private boolean isTarget(LivingEntity owner, LivingEntity e) {
        if (owner == null) return e.isAlive();
        if (owner instanceof Player p) return SkillEffect.isEnemy(p, e);
        return e != owner && !(e instanceof SpiritBeastEntity) && e.isAlive();
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity owner = owner();
        int mode = getMode();
        if (mode == DOMAIN && owner != null) setPos(owner.getX(), owner.getY() + 0.05, owner.getZ());
        if (level().isClientSide) {
            clientFx(mode);
            return;
        }
        if (tickCount > getDuration() || (mode == DOMAIN && (owner == null || !owner.isAlive()))) {
            discard();
            return;
        }
        ServerLevel sl = (ServerLevel) level();
        float r = currentRadius(0);
        switch (mode) {
            case WAVE -> {
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(r, 2, r), e -> isTarget(owner, e))) {
                    double d = Math.sqrt(e.distanceToSqr(getX(), e.getY(), getZ()));
                    if (d <= r && d >= r - 2.0 && Math.abs(e.getY() - getY()) < 3 && hit.add(e.getUUID())) {
                        if (damage > 0) e.hurt(damageSources().indirectMagic(this, owner), damage);
                        Vec3 dir = e.position().subtract(position()).normalize();
                        e.knockback(0.9, -dir.x, -dir.z);
                        e.setDeltaMovement(e.getDeltaMovement().add(0, 0.45, 0));
                    }
                }
                // Летящие из земли обломки
                for (int i = 0; i < 6; i++) {
                    double a = random.nextDouble() * Math.PI * 2;
                    BlockPos bp = BlockPos.containing(getX() + Math.cos(a) * r, getY() - 0.5, getZ() + Math.sin(a) * r);
                    BlockState st = sl.getBlockState(bp);
                    if (!st.isAir()) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), bp.getX() + 0.5, bp.getY() + 1.1, bp.getZ() + 0.5, 3, 0.2, 0.1, 0.2, 0.15);
                }
            }
            case DOMAIN -> {
                if (tickCount % 20 == 0) {
                    for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(r, 3, r), e -> e.distanceToSqr(this) <= r * r)) {
                        if (isTarget(owner, e)) {
                            if (damage > 0) e.hurt(damageSources().indirectMagic(this, owner), damage);
                            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
                            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 1));
                        } else if (e == owner || (owner instanceof Player p && e instanceof Player)) {
                            e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 30, 1));
                            e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 30, 0));
                        }
                    }
                }
            }
            case GRAVITY -> {
                // Гравитационный колодец: затягивает врагов к центру и сдавливает
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(r, 4, r), e -> isTarget(owner, e) && e.distanceToSqr(this) <= r * r)) {
                    Vec3 v = position().add(0, 1.5, 0).subtract(e.position());
                    double len = Math.max(0.5, v.length());
                    e.setDeltaMovement(e.getDeltaMovement().scale(0.6).add(v.normalize().scale(Math.min(0.5, 2.0 / len))));
                    e.hurtMarked = true;
                    e.fallDistance = 0;
                    if (tickCount % 15 == 0 && damage > 0) e.hurt(damageSources().indirectMagic(this, owner), damage);
                }
                if (tickCount == getDuration() - 1) {
                    sl.explode(this, getX(), getY() + 1.5, getZ(), 3.0f, Level.ExplosionInteraction.NONE);
                }
            }
            case POISON_FIELD -> {
                if (tickCount % 10 == 0) {
                    for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(r, 2, r), e -> isTarget(owner, e) && e.distanceToSqr(this) <= r * r)) {
                        e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1));
                        if (damage > 0) e.hurt(damageSources().indirectMagic(this, owner), damage * 0.5f);
                    }
                }
            }
        }
    }

    private void clientFx(int mode) {
        float r = currentRadius(0);
        int col = getColor();
        if (mode == GRAVITY) {
            for (int i = 0; i < 6; i++) {
                double a = random.nextDouble() * Math.PI * 2;
                double rr = r * (0.5 + random.nextDouble() * 0.5);
                double px = getX() + Math.cos(a) * rr, pz = getZ() + Math.sin(a) * rr;
                level().addParticle(SoulParticleOptions.flare(col, 0.35f, 20), px, getY() + random.nextDouble() * 3, pz,
                        (getX() - px) * 0.08, 0.02, (getZ() - pz) * 0.08);
            }
        } else if (mode == DOMAIN) {
            for (int i = 0; i < 3; i++) {
                double a = random.nextDouble() * Math.PI * 2;
                double rr = Math.sqrt(random.nextDouble()) * r;
                level().addParticle(SoulParticleOptions.flare(col, 0.3f, 40), getX() + Math.cos(a) * rr, getY() + 0.1, getZ() + Math.sin(a) * rr, 0, 0.03 + random.nextDouble() * 0.04, 0);
            }
            if (random.nextInt(4) == 0) {
                double a = random.nextDouble() * Math.PI * 2;
                level().addParticle(SoulParticleOptions.rune(col, 0.4f, 50), getX() + Math.cos(a) * r, getY() + 0.2, getZ() + Math.sin(a) * r, 0, 0.02, 0);
            }
        } else if (mode == POISON_FIELD) {
            for (int i = 0; i < 4; i++) {
                double a = random.nextDouble() * Math.PI * 2;
                double rr = Math.sqrt(random.nextDouble()) * r;
                level().addParticle(ParticleTypes.ENTITY_EFFECT, getX() + Math.cos(a) * rr, getY() + random.nextDouble(), getZ() + Math.sin(a) * rr,
                        ((col >> 16) & 255) / 255.0, ((col >> 8) & 255) / 255.0, (col & 255) / 255.0);
            }
        }
    }

    @Override
    public boolean isPickable() { return false; }

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean shouldRenderAtSqrDistance(double dist) { return dist < 160 * 160; }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        // Волны кратковременны — после перезагрузки мира просто исчезают
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
