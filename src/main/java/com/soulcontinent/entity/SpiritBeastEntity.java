package com.soulcontinent.entity;

import com.soulcontinent.item.SoulBoneItem;
import com.soulcontinent.particle.SoulParticleOptions;
import com.soulcontinent.registry.ModItems;
import com.soulcontinent.soul.RingAge;
import com.soulcontinent.soul.SoulBoneType;
import com.soulcontinent.soul.SoulFX;
import com.soulcontinent.world.ContinentMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Зверь духа. Возраст (лет) — главная характеристика: размер, здоровье, урон, навыки и кольцо души.
 */
public class SpiritBeastEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(SpiritBeastEntity.class, EntityDataSerializers.INT);
    /** Анимация способности: >0 пока идёт (рык, рывок, плевок…). */
    private static final EntityDataAccessor<Integer> ABILITY = SynchedEntityData.defineId(SpiritBeastEntity.class, EntityDataSerializers.INT);
    /** Мутация (эволюция) зверя: индекс в {@link Mutation}. */
    private static final EntityDataAccessor<Integer> MUTATION = SynchedEntityData.defineId(SpiritBeastEntity.class, EntityDataSerializers.INT);
    /** Шанс мутации при рождении. */
    public static final float MUTATION_CHANCE = 0.10f;

    private static final UUID AGE_HP = UUID.fromString("7a1e0d1c-1111-4c2a-9f00-00000000a001");
    private static final UUID AGE_DMG = UUID.fromString("7a1e0d1c-1111-4c2a-9f00-00000000a002");
    private static final UUID AGE_ARM = UUID.fromString("7a1e0d1c-1111-4c2a-9f00-00000000a003");
    private static final UUID AGE_SPD = UUID.fromString("7a1e0d1c-1111-4c2a-9f00-00000000a004");

    public final BeastSpecies species;
    private int abilityCooldown = 60;
    private boolean charging;
    private ServerBossEvent bossBar;

    public SpiritBeastEntity(EntityType<? extends PathfinderMob> type, Level level, BeastSpecies species) {
        super(type, level);
        this.species = species;
        if (species.flying()) {
            this.moveControl = new net.minecraft.world.entity.ai.control.FlyingMoveControl(this, 20, true);
            this.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.DANGER_FIRE, -1.0F);
        }
        // Цели ставим здесь: registerGoals() вызывается конструктором Mob ещё до присвоения species
        addBeastGoals();
        this.xpReward = 5;
        this.setMaxUpStep(1.1f);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24)
                .add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.ARMOR, 2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5)
                .add(Attributes.FLYING_SPEED, 0.6);
    }

    public static boolean checkBeastSpawn(EntityType<SpiritBeastEntity> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource rnd) {
        // Естественный спавн ведёт BeastSpawner (у ванильного общий лимит мобов ломался)
        if (reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION) return false;
        return Mob.checkMobSpawnRules(type, level, reason, pos, rnd);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(AGE, 10);
        this.entityData.define(ABILITY, 0);
        this.entityData.define(MUTATION, 0);
    }

    /** Флаг вида по типу сущности — нужен до того, как поле species присвоено. */
    private static BeastSpecies speciesOf(EntityType<?> type) {
        var key = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(type);
        return key == null ? BeastSpecies.MOON_WOLF : BeastSpecies.byId(key.getPath());
    }

    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
        if (speciesOf(getType()).aquatic()) {
            return new net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation(this, level);
        }
        if (speciesOf(getType()).flying()) {
            var nav = new net.minecraft.world.entity.ai.navigation.FlyingPathNavigation(this, level);
            nav.setCanOpenDoors(false);
            nav.setCanFloat(true);
            nav.setCanPassDoors(true);
            return nav;
        }
        return super.createNavigation(level);
    }

    @Override
    public boolean causeFallDamage(float dist, float mult, DamageSource src) {
        return !species.flying() && super.causeFallDamage(dist, mult, src);
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        if (!species.flying()) super.checkFallDamage(y, onGround, state, pos);
    }

    /** Птица в полёте (для анимации крыльев). */
    public boolean isFlyingNow() {
        return species.flying() && !onGround();
    }

    @Override
    protected void registerGoals() {
    }

    private void addBeastGoals() {
        if (species.aquatic()) {
            // Водные звери: плавают, нападают в воде, не выходят на сушу
            this.moveControl = new net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl(this, 85, 10, 0.02f, 0.1f, true);
            this.lookControl = new net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl(this, 10);
            this.setPathfindingMalus(net.minecraft.world.level.pathfinder.BlockPathTypes.WATER, 0.0f);
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true));
            this.goalSelector.addGoal(5, new net.minecraft.world.entity.ai.goal.RandomSwimmingGoal(this, 1.0, 10));
            this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
            this.targetSelector.addGoal(1, new SameSpeciesHurtGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                    e -> getBeastAge() >= species.aggroAge && e.isInWater()));
            return;
        }
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (species != BeastSpecies.MOON_RABBIT) this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
        if (species.flying()) this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 0.9));
        else this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10f));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        if (species != BeastSpecies.MOON_RABBIT) this.targetSelector.addGoal(1, new SameSpeciesHurtGoal(this));
        else this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                e -> getBeastAge() >= species.aggroAge));
    }

    // ------------------------------------------------------------------ возраст

    public int getBeastAge() {
        return this.entityData.get(AGE);
    }

    public void setBeastAge(int age) {
        age = Mth.clamp(age, 10, 1_000_000);
        this.entityData.set(AGE, age);
        applyAgeAttributes(age);
        this.refreshDimensions();
        this.xpReward = 5 + (int) Math.sqrt(age);
        if (age >= 100000 && !level().isClientSide && bossBar == null) {
            bossBar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
            bossBar.setDarkenScreen(true);
        }
    }

    public Mutation getMutation() {
        int i = this.entityData.get(MUTATION);
        return i >= 0 && i < Mutation.values().length ? Mutation.values()[i] : Mutation.NONE;
    }

    public void setMutation(Mutation m) {
        this.entityData.set(MUTATION, m.ordinal());
        applyAgeAttributes(getBeastAge());
        refreshDimensions();
        if (m != Mutation.NONE) this.xpReward = this.xpReward * 2;
        if (m != Mutation.NONE && !level().isClientSide && bossBar == null && getBeastAge() >= 1000) {
            bossBar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
        }
    }

    private void applyAgeAttributes(int age) {
        Mutation mu = getMutation();
        double f = age / 10.0;
        double hp = species.baseHealth * Math.pow(f, 0.42) * mu.hp;
        double dmg = species.baseDamage * Math.pow(f, 0.26) * mu.dmg;
        double arm = Math.min(30, Math.log10(age) * 3.0 + mu.armor);
        setMod(Attributes.MAX_HEALTH, AGE_HP, hp - 24);
        setMod(Attributes.ATTACK_DAMAGE, AGE_DMG, dmg - 4);
        setMod(Attributes.ARMOR, AGE_ARM, arm);
        var spd = getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) {
            spd.removeModifier(AGE_SPD);
            spd.addPermanentModifier(new AttributeModifier(AGE_SPD, "age_speed", species.speed - 0.3 + Math.min(0.08, Math.log10(age) * 0.012) + mu.speed, AttributeModifier.Operation.ADDITION));
        }
        setHealth(getMaxHealth());
    }

    private void setMod(net.minecraft.world.entity.ai.attributes.Attribute a, UUID id, double v) {
        var inst = getAttribute(a);
        if (inst == null) return;
        inst.removeModifier(id);
        inst.addPermanentModifier(new AttributeModifier(id, "beast_age", v, AttributeModifier.Operation.ADDITION));
    }

    /** Масштаб модели и хитбокса от возраста. */
    @Override
    public float getScale() {
        double l = Math.log10(Math.max(10, getBeastAge()));
        float s = (float) (0.7 + 0.27 * (l - 1));
        if (getBeastAge() >= 100000) s *= 1.2f;
        return s * getMutation().scale;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (AGE.equals(key) || MUTATION.equals(key)) refreshDimensions();
    }

    public int getAbilityTicks() {
        return this.entityData.get(ABILITY);
    }

    public int ringColor() {
        return RingAge.glowColor(getBeastAge());
    }

    @Override
    public Component getName() {
        if (hasCustomName()) return super.getName();
        MutableComponent c = Component.empty();
        if (getMutation() != Mutation.NONE) c.append(Component.literal("✦ "));
        c.append(getType().getDescription().copy());
        c.append(Component.literal(" · "));
        c.append(Component.translatable("beast.soulcontinent.years", RingAge.format(getBeastAge())));
        int color = RingAge.glowColor(getBeastAge());
        return c.withStyle(s -> s.withColor(color));
    }

    @Override
    public boolean shouldShowName() {
        return true;
    }

    // ------------------------------------------------------------------ спавн

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData r = super.finalizeSpawn(level, difficulty, reason, data, tag);
        if (tag != null && tag.contains("BeastAge")) {
            setBeastAge(tag.getInt("BeastAge"));
        } else {
            int age = ContinentMap.rollBeastAge(level.getLevel(), blockPosition().getX(), blockPosition().getZ(), random);
            setBeastAge(Math.max(age, species.minAge + random.nextInt(Math.max(1, species.minAge / 2 + 1))));
            // Звери миллиона лет: только виды-повелители, только в сердце древних лесов и в бездне
            if (species.millionCapable() && age >= 100000 && random.nextInt(20) == 0) setBeastAge(1000000 + random.nextInt(600000));
        }
        if (tag != null && tag.contains("Mutation")) setMutation(Mutation.byId(tag.getString("Mutation")));
        else if (random.nextFloat() < MUTATION_CHANCE) setMutation(Mutation.roll(random));
        return r;
    }

    public static int rollAge(int tier, RandomSource rnd) {
        return switch (tier) {
            case 0 -> rnd.nextInt(10) == 0 ? logUniform(rnd, 100, 400) : logUniform(rnd, 10, 99);
            case 1 -> rnd.nextInt(12) == 0 ? logUniform(rnd, 1000, 3000) : logUniform(rnd, 60, 999);
            case 2 -> rnd.nextInt(16) == 0 ? logUniform(rnd, 10000, 20000) : logUniform(rnd, 400, 9999);
            case 3 -> rnd.nextInt(33) == 0 ? logUniform(rnd, 100000, 150000) : logUniform(rnd, 3000, 99999);
            default -> rnd.nextInt(12) == 0 ? logUniform(rnd, 100000, 320000) : logUniform(rnd, 10000, 99999);
        };
    }

    private static int logUniform(RandomSource rnd, int min, int max) {
        double a = Math.log(min), b = Math.log(max);
        return (int) Math.round(Math.exp(a + rnd.nextDouble() * (b - a)));
    }

    // ------------------------------------------------------------------ тик и способности

    @Override
    public void aiStep() {
        super.aiStep();
        int age = getBeastAge();
        if (level().isClientSide) {
            // Аура зверя: чем старше, тем гуще и ярче
            int tier = RingAge.tier(age);
            if (tier >= 1 && random.nextInt(Math.max(1, 6 - tier)) == 0) {
                level().addParticle(SoulParticleOptions.flare(ringColor(), 0.25f + tier * 0.08f, 24),
                        getRandomX(0.8), getY() + random.nextDouble() * getBbHeight(), getRandomZ(0.8), 0, 0.02, 0);
            }
            mutationParticles();
            return;
        }
        mutationTick();
        if (species.aquatic() && !isInWaterOrBubble() && tickCount % 20 == 0) hurt(damageSources().dryOut(), 2f);
        int ab = getAbilityTicks();
        if (ab > 0) this.entityData.set(ABILITY, ab - 1);
        if (abilityCooldown > 0) abilityCooldown--;

        if (charging) {
            LivingEntity t = getTarget();
            Vec3 dir = getDeltaMovement().multiply(1, 0, 1);
            if (dir.lengthSqr() > 0.01) {
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.6), e -> e != this && !(e instanceof SpiritBeastEntity))) {
                    e.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5f);
                    e.knockback(2.0, -dir.x, -dir.z);
                    e.setDeltaMovement(e.getDeltaMovement().add(0, 0.5, 0));
                    charging = false;
                }
            }
            if (getAbilityTicks() <= 0) charging = false;
            if (t == null) charging = false;
        }

        if (age >= 100000) {
            if (tickCount % 40 == 0) heal(getMaxHealth() * 0.01f);
            if (bossBar != null) bossBar.setProgress(getHealth() / getMaxHealth());
        }

        LivingEntity target = getTarget();
        if (target != null && target.isAlive() && abilityCooldown <= 0 && age >= 100) {
            double dist = distanceTo(target);
            if (useAbility(target, dist, age)) {
                abilityCooldown = Math.max(40, 160 - RingAge.tier(age) * 25) + random.nextInt(40);
            }
        }
    }

    // ------------------------------------------------------------------ мутации

    private void mutationParticles() {
        Mutation m = getMutation();
        if (m == Mutation.NONE) return;
        double x = getRandomX(0.9), y = getY() + random.nextDouble() * getBbHeight(), z = getRandomZ(0.9);
        level().addParticle(SoulParticleOptions.flare(m.color, 0.35f, 30), x, y, z, 0, 0.03, 0);
        var pt = switch (m) {
            case INFERNO -> net.minecraft.core.particles.ParticleTypes.FLAME;
            case FROST -> net.minecraft.core.particles.ParticleTypes.SNOWFLAKE;
            case STORM -> net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK;
            case VOID -> net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL;
            case BLOODLUST -> net.minecraft.core.particles.ParticleTypes.DAMAGE_INDICATOR;
            case CRYSTAL -> net.minecraft.core.particles.ParticleTypes.END_ROD;
            case SPECTRAL -> net.minecraft.core.particles.ParticleTypes.SOUL;
            case GOLDEN -> net.minecraft.core.particles.ParticleTypes.WAX_ON;
            case GIANT -> net.minecraft.core.particles.ParticleTypes.CRIT;
            default -> null;
        };
        if (pt != null && random.nextInt(2) == 0) level().addParticle(pt, getRandomX(0.7), getY() + random.nextDouble() * getBbHeight(), getRandomZ(0.7), 0, 0.02, 0);
    }

    private int mutationCd = 80;

    /** Активная способность мутанта (раз в несколько секунд, с предупреждением кругом рун). */
    private void mutationActive(ServerLevel sl, Mutation m, LivingEntity target, float dmg) {
        Vec3 tp = target.position();
        SoulFX.fx(sl, SoulFX.Fx.GLYPH_CIRCLE, position(), Vec3.ZERO, m.color, 2.5f + getMutation().scale, 30, getId());
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.4f, 0.6f);
        switch (m) {
            case GIANT -> { // Землетрясение
                setDeltaMovement(getDeltaMovement().add(0, 0.9, 0));
                ShockwaveEntity.spawn(sl, this, position(), 9f, dmg * 1.2f, m.color, 24, ShockwaveEntity.WAVE);
                SoulFX.fx(sl, SoulFX.Fx.SHAKE, position(), Vec3.ZERO, 0, 1.2f, 20, -1);
                for (Player pl : sl.getEntitiesOfClass(Player.class, getBoundingBox().inflate(9))) pl.setDeltaMovement(pl.getDeltaMovement().add(0, 0.9, 0));
            }
            case BLOODLUST -> { // Кровавая жатва
                addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 2));
                addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 2));
                Vec3 d = tp.subtract(position()).normalize();
                setDeltaMovement(d.scale(1.8).add(0, 0.3, 0));
                SoulFX.fx(sl, SoulFX.Fx.CLAWS, tp.add(0, 1, 0), d, m.color, 2.5f, 12, -1);
                target.hurt(damageSources().mobAttack(this), dmg * 1.3f);
                heal(dmg);
            }
            case CRYSTAL -> { // Кристальный шторм
                addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 2));
                for (int i = 0; i < 10; i++) {
                    double a = Math.PI * 2 * i / 10;
                    SoulBoltEntity.shoot(sl, this, new Vec3(Math.cos(a), 0.15, Math.sin(a)), 0.9f, dmg * 0.6f, m.color, 0.6f, SoulBoltEntity.FROST);
                }
                SoulFX.fx(sl, SoulFX.Fx.SPHERE, position().add(0, 1, 0), Vec3.ZERO, m.color, 3f, 100, getId());
            }
            case STORM -> { // Гнев грозы
                for (int i = 0; i < 6; i++) {
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(sl);
                    if (bolt == null) continue;
                    double a = random.nextDouble() * Math.PI * 2, r = i == 0 ? 0 : 1.5 + random.nextDouble() * 3;
                    bolt.moveTo(tp.x + Math.cos(a) * r, tp.y, tp.z + Math.sin(a) * r);
                    bolt.setVisualOnly(true);
                    sl.addFreshEntity(bolt);
                }
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(4), e -> !(e instanceof SpiritBeastEntity)))
                    e.hurt(damageSources().lightningBolt(), dmg * 1.4f);
                SoulFX.fx(sl, SoulFX.Fx.PILLAR, tp, Vec3.ZERO, m.color, 3f, 20, -1);
            }
            case INFERNO -> { // Огненный ад
                ShockwaveEntity.spawn(sl, this, position(), 7f, dmg, m.color, 30, ShockwaveEntity.WAVE);
                for (int i = 0; i < 24; i++) {
                    BlockPos bp = blockPosition().offset(random.nextInt(11) - 5, 0, random.nextInt(11) - 5);
                    if (sl.getBlockState(bp).isAir() && sl.getBlockState(bp.below()).isFaceSturdy(sl, bp.below(), net.minecraft.core.Direction.UP))
                        sl.setBlockAndUpdate(bp, net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState());
                }
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(7), e -> e != this && !(e instanceof SpiritBeastEntity))) e.setSecondsOnFire(8);
            }
            case FROST -> { // Ледяная гробница
                target.setTicksFrozen(300);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6));
                target.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 128));
                target.hurt(damageSources().freeze(), dmg * 0.8f);
                SoulFX.fx(sl, SoulFX.Fx.PILLAR, tp, Vec3.ZERO, m.color, 2f, 60, -1);
                SoulFX.fx(sl, SoulFX.Fx.SPHERE, tp.add(0, 1, 0), Vec3.ZERO, m.color, 1.4f, 60, -1);
                ShockwaveEntity.spawn(sl, this, position(), 6f, dmg * 0.5f, m.color, 20, ShockwaveEntity.WAVE);
            }
            case SPECTRAL -> { // Призрачный легион
                addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0));
                for (int i = 0; i < 8; i++) {
                    Vec3 d = tp.add(0, 1, 0).subtract(getEyePosition()).normalize().add((random.nextDouble() - 0.5) * 0.6, 0.2 + random.nextDouble() * 0.3, (random.nextDouble() - 0.5) * 0.6);
                    SoulBoltEntity.shoot(sl, this, d, 0.7f, dmg * 0.5f, m.color, 0.5f, SoulBoltEntity.PLAIN);
                }
            }
            case VOID -> { // Разлом пустоты
                ShockwaveEntity.spawn(sl, this, tp, 6f, dmg * 0.6f, m.color, 80, ShockwaveEntity.GRAVITY);
                SoulFX.fx(sl, SoulFX.Fx.SPHERE, tp.add(0, 1, 0), Vec3.ZERO, 0x200030, 2.5f, 80, -1);
            }
            case GOLDEN -> { // Золотое царство
                heal(getMaxHealth() * 0.15f);
                ShockwaveEntity.spawn(sl, this, position(), 10f, dmg * 0.4f, m.color, 120, ShockwaveEntity.DOMAIN);
                SoulFX.fx(sl, SoulFX.Fx.PILLAR, position(), Vec3.ZERO, m.color, 5f, 40, -1);
            }
            default -> {}
        }
    }

    private void mutationTick() {
        Mutation m = getMutation();
        if (m == Mutation.NONE) return;
        if (mutationCd > 0) mutationCd--;
        if (mutationCd == 0 && getTarget() != null && getTarget().isAlive() && distanceTo(getTarget()) < 20) {
            mutationActive((ServerLevel) level(), m, getTarget(), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
            mutationCd = 140 + random.nextInt(80);
        }
        if (bossBar != null && tickCount % 10 == 0) bossBar.setProgress(getHealth() / getMaxHealth());
        ServerLevel sl = (ServerLevel) level();
        LivingEntity target = getTarget();
        float dmg = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
        switch (m) {
            case STORM -> {
                if (target != null && tickCount % 70 == 0 && distanceTo(target) < 18) {
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(sl);
                    if (bolt != null) { bolt.moveTo(target.position()); bolt.setVisualOnly(true); sl.addFreshEntity(bolt); }
                    target.hurt(damageSources().lightningBolt(), dmg * 0.6f);
                }
            }
            case INFERNO -> {
                if (tickCount % 30 == 0) for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(2.5), e -> e != this && !(e instanceof SpiritBeastEntity))) {
                    e.setSecondsOnFire(4);
                }
                clearFire();
            }
            case FROST -> {
                if (tickCount % 20 == 0) for (Player pl : sl.getEntitiesOfClass(Player.class, getBoundingBox().inflate(5))) {
                    pl.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                    pl.setTicksFrozen(Math.min(pl.getTicksFrozen() + 30, 200));
                }
            }
            case VOID -> {
                if (target != null && tickCount % 120 == 0 && distanceTo(target) > 3 && distanceTo(target) < 20) {
                    Vec3 behind = target.position().subtract(target.getLookAngle().multiply(1, 0, 1).normalize().scale(2));
                    SoulFX.burst(sl, position().add(0, 1, 0), 30, 0.4, m.color, 0.5f);
                    teleportTo(behind.x, target.getY(), behind.z);
                    SoulFX.burst(sl, position().add(0, 1, 0), 30, 0.4, m.color, 0.5f);
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1f, 0.6f);
                }
            }
            case GOLDEN -> {
                if (tickCount % 40 == 0) heal(getMaxHealth() * 0.02f);
            }
            default -> {}
        }
    }

    /** Части зверя: зависят от вида; чем старше зверь, тем больше и тем выше шанс редких частей. */
    private java.util.List<ItemStack> speciesLoot() {
        java.util.List<ItemStack> out = new java.util.ArrayList<>();
        int tier = RingAge.tier(getBeastAge());
        int n = 1 + random.nextInt(1 + tier);
        String id = species.id;
        java.util.function.Consumer<net.minecraft.world.item.Item> add = it -> out.add(new ItemStack(it, n));
        switch (species.body) {
            case BIRD -> add.accept(ModItems.SPIRIT_FEATHER.get());
            case SERPENT, CENTIPEDE -> add.accept(ModItems.SERPENT_SCALE.get());
            case SPIDER -> add.accept(ModItems.SPIRIT_SILK.get());
            case SCORPION, CRAB -> add.accept(ModItems.SHELL_FRAGMENT.get());
            case FISH, WHALE -> add.accept(ModItems.SERPENT_SCALE.get());
            case SQUID -> add.accept(ModItems.INK_SAC_ABYSS.get());
            case BIPED -> add.accept(ModItems.BEAST_CLAW.get());
            default -> add.accept(random.nextBoolean() ? ModItems.BEAST_FANG.get() : ModItems.SPIRIT_PELT.get());
        }
        if (species.has(BeastSpecies.Ability.STING) || id.contains("scorpion") || id.contains("centipede") || id.contains("spider") || id.contains("mandala"))
            add.accept(ModItems.VENOM_STINGER.get());
        if (species.external == BeastSpecies.External.HORNS || id.contains("rhino") || id.contains("unicorn") || id.contains("bull"))
            add.accept(ModItems.SPIRIT_HORN.get());
        if (species.external == BeastSpecies.External.SHELL) add.accept(ModItems.SHELL_FRAGMENT.get());
        if (id.contains("crystal") || id.contains("ice") || id.contains("frost")) add.accept(ModItems.CRYSTAL_SHARD.get());
        if (id.contains("bear") || id.contains("tiger") || id.contains("lion") || id.contains("leopard") || id.contains("wolf")) add.accept(ModItems.BEAST_CLAW.get());
        if (species.aquatic() && random.nextFloat() < 0.15f + tier * 0.1f) out.add(new ItemStack(ModItems.SEA_PEARL.get()));
        if (id.contains("dragon") && random.nextFloat() < 0.3f + tier * 0.15f) out.add(new ItemStack(ModItems.DRAGON_SCALE.get(), 1 + tier / 2));
        if (id.contains("phoenix") && random.nextFloat() < 0.25f + tier * 0.12f) out.add(new ItemStack(ModItems.PHOENIX_PLUME.get()));
        if (id.contains("phoenix") && random.nextFloat() < 0.03f * (tier + 1)) out.add(new ItemStack(ModItems.PHOENIX_FEATHER.get()));
        if (RingAge.golden(getBeastAge())) {
            out.add(new ItemStack(ModItems.DIVINE_ESSENCE_PILL.get()));
            out.add(new ItemStack(ModItems.SECRET_MANUAL.get()));
            out.add(new ItemStack(ModItems.BEAST_CORES.get(4).get(), 3));
        }
        return out;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return species.aquatic() || super.canBreatheUnderwater();
    }

    @Override
    public boolean isPushedByFluid() {
        return !species.aquatic();
    }

    @Override
    public net.minecraft.world.entity.MobType getMobType() {
        return species.aquatic() ? net.minecraft.world.entity.MobType.WATER : super.getMobType();
    }

    @Override
    public void travel(Vec3 input) {
        if (species.aquatic() && isEffectiveAi() && isInWater()) {
            moveRelative(getSpeed(), input);
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
            return;
        }
        super.travel(input);
    }

    @Override
    public boolean fireImmune() {
        return getMutation() == Mutation.INFERNO || super.fireImmune();
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        Mutation m = getMutation();
        if (!level().isClientSide && m == Mutation.SPECTRAL && random.nextFloat() < 0.25f && !src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            ((ServerLevel) level()).sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 12, 0.4, 0.5, 0.4, 0.02);
            return false;
        }
        boolean r = super.hurt(src, amount);
        if (r && m == Mutation.CRYSTAL && src.getEntity() instanceof LivingEntity att && att != this) {
            att.hurt(damageSources().thorns(this), amount * 0.25f);
        }
        return r;
    }

    private boolean useAbility(LivingEntity target, double dist, int age) {
        ServerLevel sl = (ServerLevel) level();
        float dmg = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
        int tier = RingAge.tier(age);
        int col = ringColor();
        // Вторая способность открывается с 1000 лет
        BeastSpecies.Ability[] abs = species.abilities;
        int count = tier >= 2 ? abs.length : 1;
        BeastSpecies.Ability ab = abs[random.nextInt(count)];
        Vec3 eye = getEyePosition();
        Vec3 toT = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(eye);
        Vec3 dir = toT.normalize();
        switch (ab) {
            case LEAP -> {
                if (dist < 3 || dist > 12) return false;
                Vec3 d = target.position().subtract(position()).normalize();
                setDeltaMovement(d.x * 1.3, 0.45, d.z * 1.3);
                hurtMarked = true;
                startAbility(12, SoundEvents.WOLF_GROWL);
            }
            case ROAR -> {
                if (dist > 10) return false;
                for (Player p : sl.getEntitiesOfClass(Player.class, getBoundingBox().inflate(8 + tier * 2))) {
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1 + tier / 2));
                    p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, tier / 2));
                    Vec3 k = p.position().subtract(position()).normalize();
                    p.knockback(0.6 + tier * 0.2, -k.x, -k.z);
                }
                SoulFX.fx(sl, SoulFX.Fx.SPHERE, position().add(0, getBbHeight() * 0.6, 0), Vec3.ZERO, col, 4 + tier * 2, 16, -1);
                SoulFX.fx(sl, SoulFX.Fx.SHAKE, position(), Vec3.ZERO, col, 0.4f + tier * 0.15f, 12, -1);
                startAbility(20, SoundEvents.RAVAGER_ROAR);
            }
            case FIRE_BREATH, ICE_BREATH -> {
                if (dist > 8) return false;
                boolean ice = ab == BeastSpecies.Ability.ICE_BREATH;
                lookAt(target, 60, 60);
                if (ice) { target.setTicksFrozen(Math.max(target.getTicksFrozen(), 200)); target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2)); }
                else target.setSecondsOnFire(4 + tier);
                target.hurt(ice ? damageSources().freeze() : damageSources().onFire(), dmg * 0.7f);
                for (int i = 0; i < 50; i++) {
                    Vec3 v = dir.add((random.nextDouble() - 0.5) * 0.4, (random.nextDouble() - 0.5) * 0.3, (random.nextDouble() - 0.5) * 0.4);
                    sl.sendParticles(ice ? net.minecraft.core.particles.ParticleTypes.SNOWFLAKE : net.minecraft.core.particles.ParticleTypes.FLAME, eye.x, eye.y, eye.z, 0, v.x, v.y, v.z, 0.6);
                }
                SoulFX.fx(sl, SoulFX.Fx.BEAM, eye, dir, ice ? 0xBFF6FF : 0xFF7A1E, (float) Math.min(dist, 8), 10, -1);
                startAbility(20, ice ? SoundEvents.PLAYER_HURT_FREEZE : SoundEvents.BLAZE_SHOOT);
            }
            case POISON_SPIT -> {
                if (dist < 3 || dist > 18) return false;
                SoulBoltEntity.shoot(sl, this, dir, 1.2f, dmg * 0.8f, species.color, 0.5f + tier * 0.1f, SoulBoltEntity.POISON);
                startAbility(14, SoundEvents.LLAMA_SPIT);
            }
            case FOX_FIRE -> {
                if (dist > 18) return false;
                int n = 2 + tier;
                for (int i = 0; i < n; i++) {
                    Vec3 dd = dir.yRot((float) ((i - (n - 1) / 2.0) * 0.18)).add(0, 0.05, 0);
                    SoulBoltEntity.shoot(sl, this, dd, 0.9f, dmg * 0.5f, 0xFF7AD8, 0.45f, SoulBoltEntity.FIRE);
                }
                startAbility(16, SoundEvents.FOX_SCREECH);
            }
            case CHARGE -> {
                if (dist < 4 || dist > 16) return false;
                Vec3 d = target.position().subtract(position()).multiply(1, 0, 1).normalize();
                setDeltaMovement(d.x * 1.6, 0.1, d.z * 1.6);
                hurtMarked = true;
                charging = true;
                startAbility(20, SoundEvents.RAVAGER_ROAR);
            }
            case WEB -> {
                if (dist > 14) return false;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60 + tier * 20, 3 + tier));
                if (tier >= 2) target.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
                SoulFX.line(sl, eye, target.position().add(0, 1, 0), 20, 0xE8E0FF, 0.4f);
                SoulFX.fx(sl, SoulFX.Fx.GLYPH_CIRCLE, target.position(), Vec3.ZERO, 0xE8E0FF, 1.6f, 40, -1);
                startAbility(14, SoundEvents.SPIDER_AMBIENT);
            }
            case STING -> {
                if (dist > 4) return false;
                target.hurt(damageSources().mobAttack(this), dmg * 1.4f);
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1 + tier / 2));
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 40 + tier * 20, 0));
                startAbility(14, SoundEvents.BEE_STING);
            }
            case SLAM -> {
                if (dist > 6) return false;
                ShockwaveEntity.spawn(sl, this, position(), 4 + tier * 1.5f, dmg * 0.8f, col, 16, ShockwaveEntity.WAVE);
                SoulFX.fx(sl, SoulFX.Fx.SHAKE, position(), Vec3.ZERO, col, 0.6f + tier * 0.2f, 14, -1);
                startAbility(20, SoundEvents.POLAR_BEAR_WARNING);
            }
            case LIGHTNING -> {
                if (dist > 16 || tier < 1) return false;
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(sl);
                if (bolt != null) {
                    bolt.moveTo(target.position());
                    bolt.setVisualOnly(true);
                    sl.addFreshEntity(bolt);
                }
                target.hurt(damageSources().lightningBolt(), dmg);
                startAbility(16, SoundEvents.TRIDENT_THUNDER);
            }
            case DIVE -> {
                if (dist > 20) return false;
                setDeltaMovement(dir.scale(1.6));
                hurtMarked = true;
                charging = true;
                startAbility(16, SoundEvents.PHANTOM_SWOOP);
            }
            case BLINK -> {
                if (dist < 3 || dist > 16) return false;
                Vec3 behind = target.position().subtract(target.getLookAngle().multiply(1, 0, 1).normalize().scale(2));
                SoulFX.burst(sl, position().add(0, 1, 0), 30, 0.4, col, 0.5f);
                teleportTo(behind.x, target.getY(), behind.z);
                SoulFX.burst(sl, position().add(0, 1, 0), 30, 0.4, col, 0.5f);
                startAbility(10, SoundEvents.ENDERMAN_TELEPORT);
            }
            case FIRE_RING -> {
                if (dist > 7) return false;
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(5 + tier), e -> e != this && !(e instanceof SpiritBeastEntity))) {
                    e.setSecondsOnFire(5);
                    e.hurt(damageSources().onFire(), dmg * 0.6f);
                }
                SoulFX.fx(sl, SoulFX.Fx.RING_BURST, position().add(0, 0.3, 0), Vec3.ZERO, 0xFF8A20, 5 + tier, 18, -1);
                startAbility(20, SoundEvents.FIRECHARGE_USE);
            }
            case HEAL_SELF -> {
                if (getHealth() > getMaxHealth() * 0.6f) return false;
                heal(getMaxHealth() * 0.25f);
                SoulFX.fx(sl, SoulFX.Fx.PILLAR, position(), Vec3.ZERO, 0x9CFFB0, 3, 30, -1);
                startAbility(20, SoundEvents.AMETHYST_BLOCK_RESONATE);
            }
            case CRYSTAL_SPIKES -> {
                if (dist > 10) return false;
                ShockwaveEntity.spawn(sl, this, position(), 6 + tier, dmg, 0x9AF0FF, 20, ShockwaveEntity.WAVE);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3));
                startAbility(20, SoundEvents.AMETHYST_CLUSTER_BREAK);
            }
            case SHELL_GUARD -> {
                if (getHealth() > getMaxHealth() * 0.7f) return false;
                addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 3));
                SoulFX.fx(sl, SoulFX.Fx.SPHERE, position().add(0, 0.6, 0), Vec3.ZERO, 0x9ACF80, 2.5f, 60, getId());
                startAbility(20, SoundEvents.SHULKER_CLOSE);
            }
            case ROCK_THROW -> {
                if (dist < 4 || dist > 20) return false;
                SoulBoltEntity.shoot(sl, this, dir.add(0, 0.08, 0), 1.1f, dmg * 1.1f, 0x8A7A6A, 0.9f, SoulBoltEntity.PLAIN);
                startAbility(18, SoundEvents.IRON_GOLEM_ATTACK);
            }
        }
        return true;
    }

    private void startAbility(int ticks, SoundEvent sound) {
        this.entityData.set(ABILITY, ticks);
        level().playSound(null, getX(), getY(), getZ(), sound, SoundSource.HOSTILE, 1.2f, Mth.clamp(1.4f - getScale() * 0.35f, 0.4f, 1.4f));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean r = super.doHurtTarget(target);
        if (r && level() instanceof ServerLevel msl && target instanceof LivingEntity lt) {
            float dmg = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
            switch (getMutation()) {
                case BLOODLUST -> heal(dmg * 0.3f);
                case VOID -> lt.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                case FROST -> { lt.setTicksFrozen(Math.max(lt.getTicksFrozen(), 160)); lt.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2)); }
                case INFERNO -> lt.setSecondsOnFire(6);
                case GIANT -> {
                    if (random.nextInt(3) == 0) {
                        ShockwaveEntity.spawn(msl, this, position(), 4.5f, dmg * 0.5f, getMutation().color, 14, ShockwaveEntity.WAVE);
                        SoulFX.fx(msl, SoulFX.Fx.SHAKE, position(), Vec3.ZERO, 0, 0.5f, 10, -1);
                    }
                }
                default -> {}
            }
        }
        if (r && level() instanceof ServerLevel sl && RingAge.tier(getBeastAge()) >= 2) {
            SoulFX.burst(sl, target.position().add(0, target.getBbHeight() * 0.6, 0), 8, 0.2, ringColor(), 0.4f);
        }
        return r;
    }

    // ------------------------------------------------------------------ смерть: кольцо души и трофеи

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel sl)) return;
        com.soulcontinent.world.ForestLords.onDeath(sl, this);
        int age = getBeastAge();
        SoulRingEntity ring = new SoulRingEntity(com.soulcontinent.registry.ModEntities.SOUL_RING.get(), sl);
        ring.setRingAge(age);
        Mutation mu = getMutation();
        ring.setSpecies(mu == Mutation.NONE ? species.id : species.id + "#" + mu.id());
        ring.moveTo(getX(), getY() + getBbHeight() * 0.6 + 0.6, getZ());
        sl.addFreshEntity(ring);
        SoulFX.column(sl, position(), 4, 40, RingAge.glowColor(age));
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.5f, 0.6f);

        // Кость души: шанс у 10000+, гарантированно у 100000+
        boolean bone = age >= 100000 || (age >= 10000 && random.nextFloat() < 0.08f + (age - 10000) / 900000f);
        if (bone) {
            SoulBoneType type = random.nextFloat() < 0.5f ? species.favoredBone : SoulBoneType.values()[random.nextInt(SoulBoneType.values().length)];
            spawnAtLocation(SoulBoneItem.create(type, age, species));
            if (source.getEntity() instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("msg.soulcontinent.bone_drop").withStyle(net.minecraft.ChatFormatting.GOLD));
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        int age = getBeastAge();
        int tier = RingAge.tier(age);
        spawnAtLocation(new ItemStack(ModItems.BEAST_MEAT.get(), 1 + random.nextInt(2 + tier + looting)));
        if (random.nextFloat() < 0.5f + tier * 0.1f) spawnAtLocation(new ItemStack(ModItems.BEAST_HIDE.get(), 1 + random.nextInt(1 + tier)));
        if (tier >= 2) spawnAtLocation(new ItemStack(ModItems.BEAST_BLOOD.get(), 1 + random.nextInt(tier)));
        if (tier >= 1 && random.nextFloat() < 0.3f + tier * 0.15f) spawnAtLocation(new ItemStack(ModItems.SOUL_CRYSTAL.get(), 1 + random.nextInt(tier + 1)));
        // Особая добыча каждого вида (части зверя)
        for (ItemStack part : speciesLoot()) if (!part.isEmpty()) spawnAtLocation(part);
        if (getMutation() != Mutation.NONE) {
            spawnAtLocation(new ItemStack(ModItems.SOUL_CRYSTAL.get(), 2 + random.nextInt(3)));
            spawnAtLocation(new ItemStack(ModItems.BEAST_CORES.get(Math.min(4, tier + 1)).get()));
            if (getMutation() == Mutation.GOLDEN) spawnAtLocation(new ItemStack(ModItems.GOLD_SOUL_COIN.get(), 8 + random.nextInt(12)));
        }
        // Ядро зверя духа цвета его кольца и монеты душ
        if (random.nextFloat() < 0.18f + tier * 0.08f) spawnAtLocation(new ItemStack(ModItems.BEAST_CORES.get(tier).get()));
        int coins = 1 + random.nextInt(2 + tier * 2);
        spawnAtLocation(new ItemStack(tier >= 3 ? ModItems.GOLD_SOUL_COIN.get() : tier >= 1 ? ModItems.SILVER_SOUL_COIN.get() : ModItems.COPPER_SOUL_COIN.get(), coins));
    }

    // ------------------------------------------------------------------ босс-бар для 100000-летних

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (bossBar != null) bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (bossBar != null) bossBar.removePlayer(player);
    }

    // ------------------------------------------------------------------ сохранение

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BeastAge", getBeastAge());
        tag.putString("Mutation", getMutation().id());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("BeastAge")) {
            int age = tag.getInt("BeastAge");
            float hp = getHealth();
            setBeastAge(age);
            if (tag.contains("Mutation")) this.entityData.set(MUTATION, Mutation.byId(tag.getString("Mutation")).ordinal());
            applyAgeAttributes(age);
            if (tag.contains("Health")) setHealth(Math.min(hp, getMaxHealth()));
        }
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        // Все звери (кроме именованных) исчезают вдали от игроков — иначе они копились и забивали спавн
        return !hasCustomName();
    }

    @Override
    public void checkDespawn() {
        if (!hasCustomName() && getMutation() == Mutation.NONE && getBeastAge() < 10000) { super.checkDespawn(); return; }
        // древние и мутанты исчезают только очень далеко от всех игроков
        var pl = level().getNearestPlayer(this, -1);
        if (pl != null && pl.distanceToSqr(this) > 160 * 160 && !hasCustomName()) discard();
        else noActionTime = 0;
    }

    /** Мстят за сородича только звери ТОГО ЖЕ вида: ударил лунного волка — нападут лунные волки. */
    static class SameSpeciesHurtGoal extends HurtByTargetGoal {
        SameSpeciesHurtGoal(SpiritBeastEntity mob) {
            super(mob);
        }

        @Override
        protected void alertOthers() {
            double r = getFollowDistance();
            var box = net.minecraft.world.phys.AABB.unitCubeFromLowerCorner(mob.position()).inflate(r, 10, r);
            for (SpiritBeastEntity o : mob.level().getEntitiesOfClass(SpiritBeastEntity.class, box)) {
                if (o == mob || o.getType() != mob.getType() || o.getTarget() != null || mob.getLastHurtByMob() == null) continue;
                if (o.isAlliedTo(mob.getLastHurtByMob())) continue;
                o.setTarget(mob.getLastHurtByMob());
            }
        }
    }

    // ------------------------------------------------------------------ звуки

    @Override
    protected SoundEvent getAmbientSound() {
        return switch (species.voice) {
            case RABBIT -> SoundEvents.RABBIT_AMBIENT;
            case WOLF -> getBeastAge() >= 1000 ? SoundEvents.WOLF_GROWL : SoundEvents.WOLF_AMBIENT;
            case CAT -> SoundEvents.CAT_HISS;
            case FOX -> SoundEvents.FOX_AMBIENT;
            case DEER -> SoundEvents.GOAT_AMBIENT;
            case HOG -> SoundEvents.HOGLIN_AMBIENT;
            case COW -> SoundEvents.COW_AMBIENT;
            case RHINO -> SoundEvents.RAVAGER_AMBIENT;
            case BEAR -> SoundEvents.POLAR_BEAR_AMBIENT;
            case TURTLE -> SoundEvents.TURTLE_AMBIENT_LAND;
            case APE -> SoundEvents.RAVAGER_AMBIENT;
            case SNAKE -> SoundEvents.SILVERFISH_AMBIENT;
            case SPIDERV -> SoundEvents.SPIDER_AMBIENT;
            case BIRDV -> SoundEvents.PARROT_AMBIENT;
            case DRAGON -> SoundEvents.RAVAGER_ROAR;
            case PHOENIX -> SoundEvents.BLAZE_AMBIENT;
            case SEA -> SoundEvents.ELDER_GUARDIAN_AMBIENT;
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return switch (species.voice) {
            case RABBIT -> SoundEvents.RABBIT_HURT;
            case WOLF -> SoundEvents.WOLF_HURT;
            case CAT -> SoundEvents.CAT_HURT;
            case FOX -> SoundEvents.FOX_HURT;
            case DEER -> SoundEvents.GOAT_HURT;
            case HOG -> SoundEvents.HOGLIN_HURT;
            case COW -> SoundEvents.COW_HURT;
            case RHINO, APE -> SoundEvents.RAVAGER_HURT;
            case BEAR -> SoundEvents.POLAR_BEAR_HURT;
            case TURTLE -> SoundEvents.TURTLE_HURT;
            case SNAKE -> SoundEvents.SILVERFISH_HURT;
            case SPIDERV -> SoundEvents.SPIDER_HURT;
            case BIRDV -> SoundEvents.PHANTOM_HURT;
            case DRAGON -> SoundEvents.ENDER_DRAGON_HURT;
            case PHOENIX -> SoundEvents.BLAZE_HURT;
            case SEA -> SoundEvents.GUARDIAN_HURT;
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        return switch (species.voice) {
            case RABBIT -> SoundEvents.RABBIT_DEATH;
            case WOLF -> SoundEvents.WOLF_DEATH;
            case CAT -> SoundEvents.CAT_DEATH;
            case FOX -> SoundEvents.FOX_DEATH;
            case DEER -> SoundEvents.GOAT_DEATH;
            case HOG -> SoundEvents.HOGLIN_DEATH;
            case COW -> SoundEvents.COW_DEATH;
            case RHINO, APE -> SoundEvents.RAVAGER_DEATH;
            case BEAR -> SoundEvents.POLAR_BEAR_DEATH;
            case TURTLE -> SoundEvents.TURTLE_DEATH;
            case SNAKE -> SoundEvents.SILVERFISH_DEATH;
            case SPIDERV -> SoundEvents.SPIDER_DEATH;
            case BIRDV -> SoundEvents.PHANTOM_DEATH;
            case DRAGON -> SoundEvents.RAVAGER_DEATH;
            case PHOENIX -> SoundEvents.BLAZE_DEATH;
            case SEA -> SoundEvents.ELDER_GUARDIAN_DEATH;
        };
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (species.flying() || species.aquatic()) return;
        playSound(species.voice == BeastSpecies.Voice.SPIDERV ? SoundEvents.SPIDER_STEP : species.voice == BeastSpecies.Voice.APE || species.voice == BeastSpecies.Voice.RHINO ? SoundEvents.RAVAGER_STEP : SoundEvents.WOLF_STEP, 0.15f * getScale(), 0.8f);
    }

    @Override
    protected float getSoundVolume() {
        return 0.6f + getScale() * 0.4f;
    }

    @Override
    public float getVoicePitch() {
        return Mth.clamp(1.5f - getScale() * 0.45f, 0.5f, 1.4f);
    }
}
