package com.soulcontinent.item;

import com.soulcontinent.entity.SpiritBeastEntity;
import com.soulcontinent.soul.SoulCapability;
import com.soulcontinent.soul.SoulData;
import com.soulcontinent.soul.SoulFX;
import com.soulcontinent.soul.SoulManager;
import com.soulcontinent.soul.RingAge;
import com.soulcontinent.world.ContinentLayout;
import com.soulcontinent.world.GodTombs;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/** Полезные предметы мастера души: компас, следопыт, зеркало оценки, эликсиры, бомбы, свитки и т.д. */
public class UtilityItem extends Item {
    public enum Kind {
        SOUL_COMPASS(false, 40), BEAST_TRACKER(false, 400), APPRAISAL_MIRROR(false, 10), MANA_ELIXIR(true, 0), SPIRIT_WINE(true, 0),
        IMMORTAL_PEACH(true, 0), DRAGON_BLOOD(true, 0), BODHI_BEADS(false, 0), JADE_PENDANT(false, 0), FOREST_SCROLL(false, 200),
        BEAST_BAIT(false, 100), TOMB_MAP(false, 40), SEA_CONCH(false, 2400), PHOENIX_FEATHER(false, 0), BEAST_NET(false, 60),
        THUNDER_BOMB(false, 40), CLEAR_SKY_TEA(true, 0), SHADOW_POWDER(false, 600), SECRET_MANUAL(false, 0), JADE_FLUTE(false, 600);

        public final boolean drink;
        public final int cooldown;

        Kind(boolean drink, int cooldown) {
            this.drink = drink;
            this.cooldown = cooldown;
        }
    }

    public final Kind kind;

    public UtilityItem(Kind kind, Properties props) {
        super(kind.drink ? props.food(new FoodProperties.Builder().nutrition(2).saturationMod(0.4f).alwaysEat().build()) : props);
        this.kind = kind;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return kind.drink ? (kind == Kind.IMMORTAL_PEACH ? UseAnim.EAT : UseAnim.DRINK) : UseAnim.NONE;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity e) {
        if (!level.isClientSide && e instanceof ServerPlayer p) {
            SoulData d = SoulCapability.get(p);
            switch (kind) {
                case MANA_ELIXIR -> d.mana = Math.min(d.maxMana(), d.mana + d.maxMana() * 0.6f);
                case SPIRIT_WINE -> { SoulManager.addXp(p, d, 40 + d.level * 4, true); p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0)); }
                case IMMORTAL_PEACH -> { p.heal(p.getMaxHealth()); p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 3)); p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1)); }
                case DRAGON_BLOOD -> { p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 3600, 1)); p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3600, 0)); p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3600, 0)); }
                case CLEAR_SKY_TEA -> { p.getActiveEffects().stream().filter(x -> !x.getEffect().isBeneficial()).map(MobEffectInstance::getEffect).toList().forEach(p::removeEffect); p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 2400, 1)); }
                default -> {}
            }
            SoulManager.sync(p);
        }
        return super.finishUsingItem(stack, level, e);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (kind.drink) return super.use(level, player, hand);
        if (kind == Kind.BODHI_BEADS || kind == Kind.JADE_PENDANT || kind == Kind.PHOENIX_FEATHER || kind == Kind.APPRAISAL_MIRROR)
            return InteractionResultHolder.pass(stack);
        if (level.isClientSide || !(player instanceof ServerPlayer p)) return InteractionResultHolder.success(stack);
        ServerLevel sl = p.serverLevel();
        boolean consume = false;
        switch (kind) {
            case SOUL_COMPASS -> {
                ContinentLayout.City best = null; double bd = Double.MAX_VALUE;
                for (ContinentLayout.City c : ContinentLayout.cities()) { double dd = c.dist(p.getX(), p.getZ()); if (dd < bd) { bd = dd; best = c; } }
                ContinentLayout.Forest bf = null; double fd = Double.MAX_VALUE;
                for (ContinentLayout.Forest f : ContinentLayout.forests()) { double dd = Math.hypot(f.cx() - p.getX(), f.cz() - p.getZ()); if (dd < fd) { fd = dd; bf = f; } }
                if (best != null) p.sendSystemMessage(Component.translatable("msg.soulcontinent.compass_city", Component.translatable("region.soulcontinent." + best.key()), (int) bd, dir(p, best.cx(), best.cz())).withStyle(ChatFormatting.AQUA));
                if (bf != null) p.sendSystemMessage(Component.translatable("msg.soulcontinent.compass_forest", Component.translatable("region.soulcontinent." + bf.key()), (int) fd, dir(p, bf.cx(), bf.cz())).withStyle(ChatFormatting.GREEN));
            }
            case BEAST_TRACKER -> {
                List<SpiritBeastEntity> list = sl.getEntitiesOfClass(SpiritBeastEntity.class, p.getBoundingBox().inflate(48));
                SpiritBeastEntity strongest = null;
                for (SpiritBeastEntity b : list) {
                    b.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
                    if (strongest == null || b.getBeastAge() > strongest.getBeastAge()) strongest = b;
                }
                p.sendSystemMessage(Component.translatable("msg.soulcontinent.tracker", list.size(), strongest == null ? Component.literal("—") : strongest.getDisplayName()).withStyle(ChatFormatting.GOLD));
            }
            case FOREST_SCROLL -> {
                ContinentLayout.Forest bf = null; double fd = Double.MAX_VALUE;
                for (ContinentLayout.Forest f : ContinentLayout.forests()) { double dd = Math.hypot(f.cx() - p.getX(), f.cz() - p.getZ()); if (dd < fd) { fd = dd; bf = f; } }
                if (bf != null) {
                    double a = Math.atan2(p.getZ() - bf.cz(), p.getX() - bf.cx());
                    int x = (int) (bf.cx() + Math.cos(a) * bf.radius() * 0.9), z = (int) (bf.cz() + Math.sin(a) * bf.radius() * 0.9);
                    int y = sl.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    SoulFX.fx(sl, SoulFX.Fx.PILLAR, p.position(), Vec3.ZERO, 0x60FF90, 3, 20, -1);
                    p.teleportTo(x + 0.5, y + 1, z + 0.5);
                    consume = true;
                }
            }
            case BEAST_BAIT -> {
                for (int i = 0; i < 2; i++) com.soulcontinent.world.BeastSpawner.spawnNear(sl, p.blockPosition(), 8 + i * 4);
                sl.playSound(null, p.blockPosition(), SoundEvents.WOLF_HOWL, SoundSource.HOSTILE, 1f, 0.8f);
                consume = true;
            }
            case TOMB_MAP -> GodTombs.pointToNearest(p);
            case SEA_CONCH -> {
                p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 6000, 0));
                p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 6000, 0));
                p.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 6000, 0));
                sl.playSound(null, p.blockPosition(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 1f, 1f);
            }
            case BEAST_NET -> {
                Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
                var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p, eye, eye.add(look.scale(16)), p.getBoundingBox().expandTowards(look.scale(16)).inflate(1), e -> e instanceof LivingEntity && e != p, 256);
                if (hit != null && hit.getEntity() instanceof LivingEntity t) {
                    t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 6));
                    t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 2));
                    SoulFX.fx(sl, SoulFX.Fx.SPHERE, t.position().add(0, t.getBbHeight() / 2, 0), Vec3.ZERO, 0xD0D0D0, t.getBbWidth() + 0.5f, 160, t.getId());
                    consume = true;
                }
            }
            case THUNDER_BOMB -> {
                Vec3 at = p.getEyePosition().add(p.getLookAngle().scale(10));
                var clip = sl.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), at, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
                Vec3 c = clip.getLocation();
                sl.explode(p, c.x, c.y, c.z, 2.5f, Level.ExplosionInteraction.NONE);
                var bolt = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(sl);
                if (bolt != null) { bolt.moveTo(c); bolt.setVisualOnly(true); sl.addFreshEntity(bolt); }
                for (LivingEntity t : sl.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(c, c).inflate(4), x -> x != p)) t.hurt(p.damageSources().lightningBolt(), 10f);
                consume = true;
            }
            case SHADOW_POWDER -> { p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 1200, 0)); consume = true; }
            case SECRET_MANUAL -> {
                SoulData d = SoulCapability.get(p);
                if (!d.awakened) { p.displayClientMessage(Component.translatable("msg.soulcontinent.not_awakened").withStyle(ChatFormatting.RED), true); return InteractionResultHolder.fail(stack); }
                SoulManager.addXp(p, d, 300 + d.level * 20, true);
                SoulManager.sync(p);
                consume = true;
            }
            case JADE_FLUTE -> {
                for (SpiritBeastEntity b : sl.getEntitiesOfClass(SpiritBeastEntity.class, p.getBoundingBox().inflate(16))) {
                    b.setTarget(null);
                    b.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
                }
                sl.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.PLAYERS, 1.5f, 1.2f);
                SoulFX.fx(sl, SoulFX.Fx.RING_BURST, p.position().add(0, 1, 0), Vec3.ZERO, 0x80FFC0, 16, 20, -1);
            }
            default -> {}
        }
        if (kind.cooldown > 0) p.getCooldowns().addCooldown(this, kind.cooldown);
        if (consume && !p.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.consume(stack);
    }

    /** Зеркало оценки: ПКМ по зверю — его возраст, кольцо и мутация. */
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (kind != Kind.APPRAISAL_MIRROR) return InteractionResult.PASS;
        if (!player.level().isClientSide && target instanceof SpiritBeastEntity b) {
            int age = b.getBeastAge();
            player.sendSystemMessage(Component.translatable("msg.soulcontinent.appraise", b.getDisplayName(), RingAge.format(age), RingAge.tierName(age),
                    b.getMutation().displayName(), String.format("%.0f/%.0f", b.getHealth(), b.getMaxHealth())).withStyle(s -> s.withColor(RingAge.glowColor(age))));
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    private static Component dir(Player p, double x, double z) {
        double a = Math.toDegrees(Math.atan2(z - p.getZ(), x - p.getX()));
        String[] n = {"east", "southeast", "south", "southwest", "west", "northwest", "north", "northeast"};
        int i = (int) Math.round(((a % 360) + 360) % 360 / 45.0) % 8;
        return Component.translatable("dir.soulcontinent." + n[i]);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return kind == Kind.PHOENIX_FEATHER || kind == Kind.SECRET_MANUAL || kind == Kind.IMMORTAL_PEACH;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.soulcontinent.util." + kind.name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.GRAY));
    }
}
