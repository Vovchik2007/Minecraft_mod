package com.soulcontinent.entity;

import com.soulcontinent.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;

/** Метательная игла: быстрый снаряд, отравляет и замедляет. */
public class ThrownNeedleEntity extends ThrowableItemProjectile {
    public ThrownNeedleEntity(EntityType<? extends ThrownNeedleEntity> type, Level level) {
        super(type, level);
    }

    public ThrownNeedleEntity(Level level, LivingEntity owner) {
        super(com.soulcontinent.registry.ModEntities.NEEDLE.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.THROWING_NEEDLES.get();
    }

    @Override
    protected float getGravity() {
        return 0.005f;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        hit.getEntity().hurt(damageSources().thrown(this, getOwner()), 5.0f);
        if (hit.getEntity() instanceof LivingEntity le) {
            le.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
            le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide) discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) level().addParticle(ParticleTypes.CRIT, getX(), getY(), getZ(), 0, 0, 0);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
