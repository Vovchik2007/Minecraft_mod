package com.soulcontinent.soul;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.entity.Mutation;
import com.soulcontinent.particle.SoulParticleOptions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Пассивные силы колец мутантов. Каждое кольцо мутанта даёт мастеру постоянную способность:
 * Гигантизм — несокрушимость при низком здоровье, Кровавое безумие — вампиризм, Кристаллизация — кристальный щит,
 * Гроза — молнии от ударов, Пламя — поджог, Лёд — заморозка нападающих, Призрачность — уклонение от удара,
 * Пустота — возврат урона, Золотая кровь — регенерация и удача.
 */
@Mod.EventBusSubscriber(modid = SoulContinent.MODID)
public class MutationPassives {
    private static final Map<UUID, Map<Mutation, Long>> COOLDOWNS = new HashMap<>();

    public static Set<Mutation> of(ServerPlayer p) {
        SoulData d = SoulCapability.get(p);
        Set<Mutation> set = EnumSet.noneOf(Mutation.class);
        for (int i = 0; i < d.rings.size(); i++) {
            Mutation m = d.ringMutation(i);
            if (m != Mutation.NONE) set.add(m);
        }
        return set;
    }

    private static boolean ready(ServerPlayer p, Mutation m, int cdTicks) {
        long now = p.level().getGameTime();
        Map<Mutation, Long> map = COOLDOWNS.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
        Long until = map.get(m);
        if (until != null && until > now) return false;
        map.put(m, now + cdTicks);
        return true;
    }

    private static void proc(ServerPlayer p, Mutation m) {
        ((ServerLevel) p.level()).sendParticles(SoulParticleOptions.flare(m.color, 0.5f, 25), p.getX(), p.getY() + 1, p.getZ(), 18, 0.4, 0.6, 0.4, 0.05);
        p.displayClientMessage(Component.literal("✦ ").append(Component.translatable("passive.soulcontinent." + m.id())).withStyle(s -> s.withColor(m.color)), true);
    }

    /** Уклонение (Призрачность) — отменяет удар целиком. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void attacked(LivingAttackEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getAmount() <= 0) return;
        if (e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (of(p).contains(Mutation.SPECTRAL) && ready(p, Mutation.SPECTRAL, 300)) {
            e.setCanceled(true);
            proc(p, Mutation.SPECTRAL);
            ((ServerLevel) p.level()).sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, p.getX(), p.getY() + 1, p.getZ(), 20, 0.5, 0.8, 0.5, 0.03);
        }
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        // Мастер получает урон
        if (e.getEntity() instanceof ServerPlayer p) {
            Set<Mutation> ms = of(p);
            if (ms.isEmpty()) return;
            LivingEntity att = e.getSource().getEntity() instanceof LivingEntity l && l != p ? l : null;
            if (ms.contains(Mutation.CRYSTAL) && ready(p, Mutation.CRYSTAL, 500)) {
                // Кристальный щит: этот удар ослаблен вдвое, затем 5 секунд поглощения
                e.setAmount(e.getAmount() * 0.5f);
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 3));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
                proc(p, Mutation.CRYSTAL);
            }
            if (ms.contains(Mutation.GIANT) && p.getHealth() - e.getAmount() < p.getMaxHealth() * 0.3f && ready(p, Mutation.GIANT, 1200)) {
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 2));
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 4));
                proc(p, Mutation.GIANT);
            }
            if (att != null && ms.contains(Mutation.VOID)) att.hurt(p.damageSources().magic(), e.getAmount() * 0.3f);
            if (att != null && ms.contains(Mutation.FROST)) {
                att.setTicksFrozen(Math.max(att.getTicksFrozen(), 160));
                att.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
            }
            if (att != null && ms.contains(Mutation.INFERNO)) att.setSecondsOnFire(3);
            return;
        }
        // Мастер наносит урон
        if (e.getSource().getEntity() instanceof ServerPlayer p && e.getEntity() != p) {
            Set<Mutation> ms = of(p);
            if (ms.isEmpty()) return;
            LivingEntity t = e.getEntity();
            if (ms.contains(Mutation.BLOODLUST)) p.heal(e.getAmount() * 0.12f);
            if (ms.contains(Mutation.INFERNO)) t.setSecondsOnFire(5);
            if (ms.contains(Mutation.FROST)) t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            if (ms.contains(Mutation.STORM) && p.getRandom().nextFloat() < 0.2f && p.level() instanceof ServerLevel sl) {
                LightningBolt b = EntityType.LIGHTNING_BOLT.create(sl);
                if (b != null) { b.moveTo(t.position()); b.setVisualOnly(true); sl.addFreshEntity(b); }
                e.setAmount(e.getAmount() + 4 + SoulCapability.get(p).level * 0.1f);
            }
            if (ms.contains(Mutation.GOLDEN)) e.setAmount(e.getAmount() * 1.1f);
        }
    }

    /** Перо феникса: спасает от смерти (тратится). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void death(net.minecraftforge.event.entity.living.LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var st = inv.getItem(i);
            if (st.getItem() instanceof com.soulcontinent.item.UtilityItem u && u.kind == com.soulcontinent.item.UtilityItem.Kind.PHOENIX_FEATHER) {
                st.shrink(1);
                e.setCanceled(true);
                p.setHealth(p.getMaxHealth() * 0.5f);
                p.removeAllEffects();
                p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
                p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0));
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 2));
                SoulFX.fx(p.serverLevel(), SoulFX.Fx.PILLAR, p.position(), Vec3.ZERO, 0xFF7030, 4, 40, -1);
                SoulFX.fx(p.serverLevel(), SoulFX.Fx.WINGS_GUST, p.position().add(0, 1, 0), Vec3.ZERO, 0xFF7030, 3, 30, p.getId());
                p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.TOTEM_USE, net.minecraft.sounds.SoundSource.PLAYERS, 1f, 0.8f);
                p.displayClientMessage(Component.translatable("msg.soulcontinent.phoenix_revive").withStyle(ChatFormatting.GOLD), true);
                return;
            }
        }
    }

    private static boolean hasItem(ServerPlayer p, com.soulcontinent.item.UtilityItem.Kind k) {
        for (var st : new net.minecraft.world.item.ItemStack[]{p.getMainHandItem(), p.getOffhandItem()})
            if (st.getItem() instanceof com.soulcontinent.item.UtilityItem u && u.kind == k) return true;
        for (int i = 0; i < 9; i++) if (p.getInventory().getItem(i).getItem() instanceof com.soulcontinent.item.UtilityItem u && u.kind == k) return true;
        return false;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 100 != 0) return;
        // Нефритовый кулон: при низком здоровье — сопротивление (в хотбаре)
        if (p.getHealth() < p.getMaxHealth() * 0.35f && hasItem(p, com.soulcontinent.item.UtilityItem.Kind.JADE_PENDANT))
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1, true, true));
        com.soulcontinent.world.GodTombs.tickBlessing(p);
        Set<Mutation> ms = of(p);
        if (ms.contains(Mutation.GOLDEN)) {
            p.heal(2f);
            p.addEffect(new MobEffectInstance(MobEffects.LUCK, 120, 1, true, false));
        }
        if (ms.contains(Mutation.INFERNO)) p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, true, false));
        if (ms.contains(Mutation.STORM) || ms.contains(Mutation.SPECTRAL)) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 0, true, false));
    }
}
