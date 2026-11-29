package com.soulcontinent.entity;

import com.soulcontinent.particle.SoulParticleOptions;
import com.soulcontinent.soul.SkillEffect;
import com.soulcontinent.soul.SoulFX;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** Снаряд из энергии души: лепестки, клинки, плевки яда, метеор 9-го кольца. */
public class SoulBoltEntity extends AbstractHurtingProjectile {
    public static final int PLAIN = 0, FROST = 1, POISON = 2, FIRE = 3, METEOR = 4;

    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(SoulBoltEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(SoulBoltEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(SoulBoltEntity.class, EntityDataSerializers.INT);

    private float damage = 4;
    private int lifetime;

    public SoulBoltEntity(EntityType<? extends SoulBoltEntity> type, Level level) {
        super(type, level);
    }

    public static SoulBoltEntity shoot(Level level, LivingEntity owner, Vec3 dir, float speed, float damage, int color, float size, int kind) {
        SoulBoltEntity b = new SoulBoltEntity(com.soulcontinent.registry.ModEntities.SOUL_BOLT.get(), level);
        b.setOwner(owner);
        Vec3 eye = owner.getEyePosition().add(dir.scale(0.8)).subtract(0, 0.2, 0);
        b.moveTo(eye.x, eye.y, eye.z, owner.getYRot(), owner.getXRot());
        b.setDeltaMovement(dir.normalize().scale(speed));
        b.xPower = 0;
        b.yPower = kind == METEOR ? -0.02 : 0;
        b.zPower = 0;
        b.damage = damage;
        b.entityData.set(COLOR, color);
        b.entityData.set(SIZE, size);
        b.entityData.set(KIND, kind);
        level.addFreshEntity(b);
        return b;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(COLOR, 0xFFFFFF);
        entityData.define(SIZE, 0.5f);
        entityData.define(KIND, PLAIN);
    }

    public int getColor() {
        return entityData.get(COLOR);
    }

    public float getSize() {
        return entityData.get(SIZE);
    }

    public int getKind() {
        return entityData.get(KIND);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && ++lifetime > (getKind() == METEOR ? 200 : 80)) {
            impact(position());
        }
        if (level().isClientSide && getKind() == METEOR) {
            for (int i = 0; i < 4; i++)
                level().addParticle(net.minecraft.core.particles.ParticleTypes.FLAME, getRandomX(1.2), getRandomY(), getRandomZ(1.2), 0, 0.05, 0);
        }
    }

    @Override
    protected float getInertia() {
        return 1.0f;
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return SoulParticleOptions.flare(getColor(), Math.max(0.25f, getSize() * 0.6f), 12);
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        Entity owner = getOwner();
        if (e == owner) return false;
        if (owner instanceof SpiritBeastEntity && e instanceof SpiritBeastEntity) return false;
        if (owner instanceof Player p && e instanceof LivingEntity le && !SkillEffect.isEnemy(p, le)) return false;
        return super.canHitEntity(e);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (level().isClientSide) return;
        Entity target = hit.getEntity();
        Entity owner = getOwner();
        DamageSource src = damageSources().indirectMagic(this, owner);
        target.hurt(src, damage);
        if (target instanceof LivingEntity le) {
            switch (getKind()) {
                case FROST -> {
                    le.setTicksFrozen(Math.max(le.getTicksFrozen(), 160));
                    le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                }
                case POISON -> le.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                case FIRE -> le.setSecondsOnFire(5);
                default -> {}
            }
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide) impact(result.getLocation());
    }

    private void impact(Vec3 at) {
        if (isRemoved()) return;
        ServerLevel sl = (ServerLevel) level();
        if (getKind() == METEOR) {
            sl.explode(this, at.x, at.y, at.z, 4.0f, Level.ExplosionInteraction.NONE);
            Entity owner = getOwner();
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9), e -> canHitEntity(e))) {
                double d = e.distanceToSqr(at);
                if (d < 81) e.hurt(damageSources().indirectMagic(this, owner), (float) (damage * (1 - Math.sqrt(d) / 10)));
            }
            ShockwaveEntity.spawn(sl, owner instanceof LivingEntity le ? le : null, at, 10, 0, getColor(), 20, ShockwaveEntity.WAVE);
            SoulFX.burst(sl, at, 160, 2.0, getColor(), 1.2f);
        } else {
            SoulFX.burst(sl, at, 16, 0.25, getColor(), Math.max(0.3f, getSize()));
            sl.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS, 0.8f, 1.5f);
        }
        discard();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Damage", damage);
        tag.putInt("Color", getColor());
        tag.putFloat("Size", getSize());
        tag.putInt("Kind", getKind());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        damage = tag.getFloat("Damage");
        entityData.set(COLOR, tag.getInt("Color"));
        entityData.set(SIZE, tag.getFloat("Size"));
        entityData.set(KIND, tag.getInt("Kind"));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
