package com.soulcontinent.entity;

import com.soulcontinent.particle.SoulParticleOptions;
import com.soulcontinent.soul.RingAge;
import com.soulcontinent.soul.SoulManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/**
 * Кольцо души, оставшееся после смерти зверя духа. Висит в воздухе ~60 секунд и рассеивается,
 * если его не поглотить (ПКМ по кольцу).
 */
public class SoulRingEntity extends Entity {
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(SoulRingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ABSORBER = SynchedEntityData.defineId(SoulRingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> SPECIES = SynchedEntityData.defineId(SoulRingEntity.class, EntityDataSerializers.STRING);
    public static final int LIFETIME = 1200;

    private int life;
    /** Клиентский счётчик для анимации поглощения. */
    public int absorbAnim;

    public SoulRingEntity(EntityType<? extends SoulRingEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(AGE, 10);
        this.entityData.define(ABSORBER, -1);
        this.entityData.define(SPECIES, "moon_wolf");
    }

    public int getRingAge() {
        return entityData.get(AGE);
    }

    public void setRingAge(int age) {
        entityData.set(AGE, age);
    }

    public String getSpecies() {
        return entityData.get(SPECIES);
    }

    public void setSpecies(String s) {
        entityData.set(SPECIES, s);
    }

    public int getAbsorber() {
        return entityData.get(ABSORBER);
    }

    public void setAbsorber(int id) {
        entityData.set(ABSORBER, id);
    }

    public int getLife() {
        return life;
    }

    @Override
    public void tick() {
        super.tick();
        life++;
        int absorber = getAbsorber();
        if (absorber >= 0) {
            Entity e = level().getEntity(absorber);
            if (e != null) {
                // Кольцо опускается на поглощающего и вращается вокруг него
                Vec3 target = e.position().add(0, 1.0, 0);
                Vec3 cur = position();
                Vec3 next = cur.lerp(target, 0.08);
                setPos(next.x, next.y, next.z);
            }
            if (level().isClientSide) absorbAnim++;
        } else {
            if (level().isClientSide) absorbAnim = Math.max(0, absorbAnim - 2);
            // Мягкое парение
            setDeltaMovement(0, Math.sin(life * 0.05) * 0.005, 0);
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
            if (!level().isClientSide && life > LIFETIME) {
                ((ServerLevel) level()).sendParticles(SoulParticleOptions.flare(RingAge.glowColor(getRingAge()), 0.6f, 30),
                        getX(), getY(), getZ(), 60, 0.8, 0.2, 0.8, 0.05);
                discard();
                return;
            }
        }
        if (level().isClientSide) {
            int col = RingAge.glowColor(getRingAge());
            double r = 0.9 + RingAge.tier(getRingAge()) * 0.15;
            double a = random.nextDouble() * Math.PI * 2;
            level().addParticle(SoulParticleOptions.flare(col, 0.3f, 25), getX() + Math.cos(a) * r, getY(), getZ() + Math.sin(a) * r, 0, 0.015, 0);
            if (life > LIFETIME - 200 && absorber < 0 && random.nextInt(2) == 0) {
                level().addParticle(SoulParticleOptions.flare(col, 0.4f, 20), getX() + Math.cos(a) * r, getY(), getZ() + Math.sin(a) * r, 0, 0.06, 0);
            }
        }
    }

    /** Кольцо в последние 10 секунд начинает мерцать и тускнеть. */
    public float fade(float partial) {
        if (getAbsorber() >= 0) return 1f;
        float remaining = LIFETIME - (life + partial);
        return remaining < 200 ? Math.max(0.15f, remaining / 200f) : 1f;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!level().isClientSide && player instanceof ServerPlayer sp) {
            SoulManager.startAbsorb(sp, this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double dist) {
        return dist < 128 * 128;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setRingAge(tag.getInt("RingAge"));
        if (tag.contains("Species")) setSpecies(tag.getString("Species"));
        life = tag.getInt("Life");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("RingAge", getRingAge());
        tag.putString("Species", getSpecies());
        tag.putInt("Life", life);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
