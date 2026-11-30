package com.soulcontinent.soul;

import com.soulcontinent.entity.SoulRingEntity;
import com.soulcontinent.network.ModNetwork;
import com.soulcontinent.network.SyncSoulPacket;
import com.soulcontinent.network.SyncVisualPacket;
import com.soulcontinent.world.ContinentMap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;

/** Серверная логика мастера души: пробуждение, культивация, кольца, навыки, характеристики. */
public final class SoulManager {
    private SoulManager() {}

    private static final UUID HP_ID = UUID.fromString("5c1d1a2e-3b4f-4a10-9d3e-01a2b3c4d501");
    private static final UUID ATK_ID = UUID.fromString("5c1d1a2e-3b4f-4a10-9d3e-01a2b3c4d502");
    private static final UUID ARM_ID = UUID.fromString("5c1d1a2e-3b4f-4a10-9d3e-01a2b3c4d503");
    private static final UUID SPD_ID = UUID.fromString("5c1d1a2e-3b4f-4a10-9d3e-01a2b3c4d504");
    private static final UUID TGH_ID = UUID.fromString("5c1d1a2e-3b4f-4a10-9d3e-01a2b3c4d505");
    private static final UUID KB_ID = UUID.fromString("5c1d1a2e-3b4f-4a10-9d3e-01a2b3c4d506");

    public enum Action { RELEASE, CAST, NEXT, PREV, MEDITATE, BONE_SKILL, NEXT_BONE, DOUBLE_JUMP }

    // ---------------------------------------------------------------- пробуждение

    public static void beginAwakening(ServerPlayer p) {
        SoulData d = SoulCapability.get(p);
        if (d.awakened) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.already_awakened").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (d.awakeningTicks > 0) return;
        d.awakeningTicks = 100;
        p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.5f, 0.8f);
        // Ритуал: круг иероглифов под ногами, столп света, поза «руки к небу»
        SoulFX.fx(p.serverLevel(), SoulFX.Fx.GLYPH_CIRCLE, p.position(), Vec3.ZERO, 0xC9A8FF, 3.5f, 110, p.getId());
        SoulFX.fx(p.serverLevel(), SoulFX.Fx.PILLAR, p.position(), Vec3.ZERO, 0xE8DCFF, 8, 110, p.getId());
        SoulFX.fx(p.serverLevel(), SoulFX.Fx.CAST_POSE, p.position(), Vec3.ZERO, 0xC9A8FF, 1, 100, p.getId(), 4);
        p.displayClientMessage(Component.translatable("msg.soulcontinent.awakening_start").withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    private static void finishAwakening(ServerPlayer p, SoulData d) {
        boolean first = !d.awakened && d.rings.isEmpty();
        d.soul = MartialSoul.roll(p.getRandom());
        d.canReroll = first;
        d.innate = MartialSoul.rollInnate(d.soul, p.getRandom());
        d.awakened = true;
        d.level = Math.max(d.innate, 0);
        if (d.level == 0) d.level = 0;
        d.xp = 0;
        d.mana = d.maxMana();
        ServerLevel level = (ServerLevel) p.level();
        SoulFX.column(level, p.position(), 6, 70, d.soul.color);
        SoulFX.burst(level, p.position().add(0, 1.2, 0), 120, 0.6, d.soul.color, 0.9f);
        for (int i = 0; i < 5; i++) SoulFX.ring(level, p.position().add(0, 0.2 + i * 0.5, 0), 1.2 + i * 0.4, 40, d.soul.color, 0.7f);
        level.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.9f, 1.2f);
        // Боевая душа поднимается над ладонью мастера
        SoulFX.fx(level, SoulFX.Fx.SOUL_RISE, p.position(), Vec3.ZERO, d.soul.color, 1, 100, p.getId(), d.soul.ordinal());
        SoulFX.fx(level, SoulFX.Fx.SPHERE, p.position().add(0, 1, 0), Vec3.ZERO, d.soul.color, 6, 20, -1);
        SoulFX.fx(level, SoulFX.Fx.SHAKE, p.position(), Vec3.ZERO, 0, 0.7f, 20, -1);

        Component title = d.soul.displayName().copy().withStyle(s -> s.withColor(d.soul.color).withBold(true));
        Component sub = Component.translatable("msg.soulcontinent.innate", d.innate).withStyle(d.innate >= 10 ? ChatFormatting.GOLD : ChatFormatting.AQUA);
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        p.connection.send(new ClientboundSetTitleTextPacket(title));
        p.connection.send(new ClientboundSetSubtitleTextPacket(sub));
        p.sendSystemMessage(Component.translatable("msg.soulcontinent.awakened", d.soul.displayName(), d.innate).withStyle(ChatFormatting.LIGHT_PURPLE));
        // Трактат алхимика в подарок новому мастеру души
        if (!p.getInventory().contains(new net.minecraft.world.item.ItemStack(com.soulcontinent.registry.ModItems.PILL_BOOK.get())))
            p.getInventory().add(new net.minecraft.world.item.ItemStack(com.soulcontinent.registry.ModItems.PILL_BOOK.get()));
        if (d.innate >= 10) {
            p.server.getPlayerList().broadcastSystemMessage(Component.translatable("msg.soulcontinent.full_innate", p.getDisplayName()).withStyle(ChatFormatting.GOLD), false);
        } else if (d.innate == 0) {
            p.sendSystemMessage(Component.translatable("msg.soulcontinent.no_innate").withStyle(ChatFormatting.GRAY));
        }
        p.sendSystemMessage(Component.translatable("msg.soulcontinent.soul_rank", d.soul.rank().displayName().copy().withStyle(st -> st.withColor(d.soul.rank().color))));
        if (d.canReroll) {
            Component btn = Component.translatable("msg.soulcontinent.reroll_button").withStyle(st -> st.withColor(0xFFB040).withBold(true).withUnderlined(true)
                    .withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/soul refuse"))
                    .withHoverEvent(new net.minecraft.network.chat.HoverEvent(net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT, Component.translatable("msg.soulcontinent.reroll_hover"))));
            p.sendSystemMessage(Component.translatable("msg.soulcontinent.reroll_offer").append(" ").append(btn));
        }
        applyStats(p, d);
        sync(p);
    }

    /** Отказ от первой души: один раз, пока нет колец. Пробуждается другая душа. */
    public static void refuseSoul(ServerPlayer p) {
        SoulData d = SoulCapability.get(p);
        if (!d.awakened || !d.canReroll || !d.rings.isEmpty()) {
            p.sendSystemMessage(Component.translatable("msg.soulcontinent.reroll_denied").withStyle(ChatFormatting.RED));
            return;
        }
        MartialSoul old = d.soul;
        ServerLevel level = (ServerLevel) p.level();
        SoulFX.fx(level, SoulFX.Fx.SOUL_RISE, p.position(), Vec3.ZERO, old.color, 1, 60, p.getId(), old.ordinal());
        SoulFX.burst(level, p.position().add(0, 1.2, 0), 80, 0.8, old.color, 0.7f);
        d.soul = MartialSoul.rollExcept(p.getRandom(), old);
        d.innate = MartialSoul.rollInnate(d.soul, p.getRandom());
        d.level = Math.max(d.innate, d.level);
        d.canReroll = false;
        d.released = false;
        SoulFX.column(level, p.position(), 6, 70, d.soul.color);
        SoulFX.fx(level, SoulFX.Fx.SOUL_RISE, p.position(), Vec3.ZERO, d.soul.color, 1, 100, p.getId(), d.soul.ordinal());
        level.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.9f, 0.9f);
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        p.connection.send(new ClientboundSetTitleTextPacket(d.soul.displayName().copy().withStyle(s -> s.withColor(d.soul.color).withBold(true))));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("msg.soulcontinent.innate", d.innate).withStyle(ChatFormatting.AQUA)));
        p.sendSystemMessage(Component.translatable("msg.soulcontinent.reroll_done", old.displayName(), d.soul.displayName(), d.innate).withStyle(ChatFormatting.LIGHT_PURPLE));
        p.sendSystemMessage(Component.translatable("msg.soulcontinent.soul_rank", d.soul.rank().displayName().copy().withStyle(st -> st.withColor(d.soul.rank().color))));
        applyStats(p, d);
        sync(p);
    }

    // ---------------------------------------------------------------- тик

    public static void tick(ServerPlayer p) {
        SoulData d = SoulCapability.get(p);
        ServerLevel level = (ServerLevel) p.level();
        boolean dirty = false;

        if (d.awakeningTicks > 0) {
            d.awakeningTicks--;
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 5, false, false));
            int t = 100 - d.awakeningTicks;
            if (t % 2 == 0) SoulFX.spiral(level, p.position(), 1.6, 2.6, 12, 0xC9A8FF, t * 0.25);
            if (t % 20 == 0) level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 0.6f + t / 100f);
            if (d.awakeningTicks == 0) finishAwakening(p, d);
        }
        if (!d.awakened) return;

        for (int i = 0; i < d.cooldowns.length; i++) if (d.cooldowns[i] > 0) d.cooldowns[i]--;
        if (d.trueBodyTicks > 0 && --d.trueBodyTicks == 0) dirty = true;
        if (d.domainTicks > 0 && --d.domainTicks == 0) dirty = true;
        if (d.reflectTicks > 0) d.reflectTicks--;
        if (d.breakthroughTicks > 0) d.breakthroughTicks--;
        if (d.rebirthTicks > 0) tickRebirth(p, d);
        if (d.empowerTicks > 0) d.empowerTicks--;

        // Сила души (мана)
        int max = d.maxMana();
        float regen = 0.03f + d.level * 0.0025f;
        if (d.meditating) regen *= 4;
        if (d.released) regen *= 0.6f;
        if (d.trueBodyTicks > 0) regen = -0.02f;
        d.mana = Math.max(0, Math.min(max, d.mana + regen));

        // Поглощение кольца
        if (d.isAbsorbing()) {
            tickAbsorb(p, d, level);
            dirty = true;
        }

        // Медитация: культивация силы души
        if (d.meditating) {
            if (d.isAbsorbing() || !onCushion(p)) {
                // Медитировать можно только сидя на подушке
                if (!d.isAbsorbing()) p.displayClientMessage(Component.translatable("msg.soulcontinent.meditate_stop").withStyle(ChatFormatting.AQUA), true);
                d.meditating = false;
                dirty = true;
            } else {
                boolean moving = false;
                if (p.tickCount % 20 == 0) {
                    double env = environmentMultiplier(p);
                    double gain = (1.5 + d.innate * 0.6) * env * (moving ? 0.5 : 1.0) * meditationBonus(p);
                    if (d.soul.isUseless() && d.innate == 0) gain = 0.15;
                    addXp(p, d, gain, false);
                    dirty = true;
                }
                if (p.tickCount % 4 == 0) {
                    double a = p.tickCount * 0.15;
                    Vec3 c = p.position();
                    level.sendParticles(com.soulcontinent.particle.SoulParticleOptions.flare(d.soul.color, 0.35f, 30),
                            c.x + Math.cos(a) * 0.9, c.y + 0.1, c.z + Math.sin(a) * 0.9, 1, 0, 0.05, 0, 0.01);
                    level.sendParticles(com.soulcontinent.particle.SoulParticleOptions.flare(d.soul.color, 0.35f, 30),
                            c.x - Math.cos(a) * 0.9, c.y + 0.1, c.z - Math.sin(a) * 0.9, 1, 0, 0.05, 0, 0.01);
                }
            }
        }

        // Пока боевая душа выпущена — аура
        if (d.released && p.tickCount % 3 == 0) {
            level.sendParticles(com.soulcontinent.particle.SoulParticleOptions.flare(d.soul.color, 0.25f, 20),
                    p.getX(), p.getY() + 1.0, p.getZ(), 1, 0.35, 0.6, 0.35, 0.01);
        }

        BoneSkills.tick(p, d);
        if (d.castTicks > 0) d.castTicks--;

        if (dirty || p.tickCount % 20 == 0) sync(p);
    }

    /** Игрок сидит на подушке для медитации. */
    public static boolean onCushion(net.minecraft.world.entity.player.Player p) {
        var cushion = com.soulcontinent.registry.ModBlocks.MEDITATION_CUSHION.get();
        return p.level().getBlockState(p.blockPosition()).is(cushion) || p.level().getBlockState(p.blockPosition().below()).is(cushion);
    }

    /** Начать медитацию (подушка под ногами обязательна). */
    public static void startMeditation(ServerPlayer p, SoulData d) {
        if (!d.awakened) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.not_awakened").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!onCushion(p)) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.need_cushion").withStyle(ChatFormatting.RED), true);
            return;
        }
        d.meditating = true;
        p.displayClientMessage(Component.translatable("msg.soulcontinent.meditate_start").withStyle(ChatFormatting.AQUA), true);
        sync(p);
    }

    /** Курильница рядом (×1.5), массив сбора души (×1.5), чётки бодхи (×1.3). */
    private static double meditationBonus(ServerPlayer p) {
        double m = 1.0;
        for (var st : new net.minecraft.world.item.ItemStack[]{p.getMainHandItem(), p.getOffhandItem()})
            if (st.getItem() instanceof com.soulcontinent.item.UtilityItem u && u.kind == com.soulcontinent.item.UtilityItem.Kind.BODHI_BEADS) { m *= 1.3; break; }
        net.minecraft.core.BlockPos cp = p.blockPosition();
        outerArr:
        for (int dx = -6; dx <= 6; dx++) for (int dy = -2; dy <= 2; dy++) for (int dz = -6; dz <= 6; dz++) {
            if (p.level().getBlockState(cp.offset(dx, dy, dz)).getBlock() instanceof com.soulcontinent.block.FunctionBlock fb
                    && fb.kind == com.soulcontinent.block.FunctionBlock.Kind.GATHERING_ARRAY) { m *= 1.5; break outerArr; }
        }
        net.minecraft.core.BlockPos c = p.blockPosition();
        outer:
        for (int dx = -6; dx <= 6; dx++) for (int dy = -2; dy <= 2; dy++) for (int dz = -6; dz <= 6; dz++) {
            if (p.level().getBlockState(c.offset(dx, dy, dz)).is(com.soulcontinent.registry.ModBlocks.INCENSE_BURNER.get())) {
                m *= 1.5;
                break outer;
            }
        }
        return m;
    }

    private static double environmentMultiplier(ServerPlayer p) {
        double m = 1.0;
        int tier = ContinentMap.beastTierAt(p.serverLevel(), p.getBlockX(), p.getBlockZ());
        m += tier * 0.35;
        if (p.level().isNight()) m *= 1.2;
        return m;
    }

    // ---------------------------------------------------------------- опыт и уровни

    public static void addXp(ServerPlayer p, SoulData d, double amount, boolean notify) {
        if (!d.awakened || d.level >= SoulData.MAX_LEVEL) return;
        if (d.atBottleneck()) {
            d.xp = Math.min(d.xp + amount, d.xpToNext());
            if (p.tickCount % 200 == 0 || notify) {
                p.displayClientMessage(Component.translatable("msg.soulcontinent.bottleneck", d.level).withStyle(ChatFormatting.YELLOW), true);
            }
            return;
        }
        d.xp += amount;
        while (d.xp >= d.xpToNext() && !d.atBottleneck() && d.level < SoulData.MAX_LEVEL) {
            d.xp -= d.xpToNext();
            levelUp(p, d, 1);
        }
    }

    public static void levelUp(ServerPlayer p, SoulData d, int amount) {
        RankInfo before = d.rank();
        d.level = Math.min(SoulData.MAX_LEVEL, d.level + amount);
        RankInfo after = d.rank();
        ServerLevel level = p.serverLevel();
        SoulFX.burst(level, p.position().add(0, 1, 0), 40, 0.5, d.soul.color, 0.6f);
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1.4f);
        p.displayClientMessage(Component.translatable("msg.soulcontinent.level_up", d.level).withStyle(ChatFormatting.AQUA), true);
        if (after.index() != before.index()) {
            p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
            p.connection.send(new ClientboundSetTitleTextPacket(after.name().copy().withStyle(s -> s.withColor(after.color()))));
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("msg.soulcontinent.new_rank")));
            level.playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1f, 1f);
        }
        if (d.atBottleneck()) {
            p.sendSystemMessage(Component.translatable("msg.soulcontinent.need_ring", d.level, RingAge.format(d.nextRingLimit())).withStyle(ChatFormatting.GOLD));
        }
        applyStats(p, d);
    }

    // ---------------------------------------------------------------- кольца души

    public static void startAbsorb(ServerPlayer p, SoulRingEntity ring) {
        SoulData d = SoulCapability.get(p);
        if (!d.awakened) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.not_awakened").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (d.isAbsorbing() || ring.getAbsorber() >= 0) return;
        if (!d.canAbsorbRing()) {
            if (d.rings.size() >= SoulData.MAX_RINGS)
                p.displayClientMessage(Component.translatable("msg.soulcontinent.max_rings").withStyle(ChatFormatting.RED), true);
            else
                p.displayClientMessage(Component.translatable("msg.soulcontinent.level_too_low", (d.rings.size() + 1) * 10).withStyle(ChatFormatting.RED), true);
            return;
        }
        int age = ring.getRingAge();
        int limit = d.nextRingLimit();
        d.absorbEntity = ring.getId();
        d.absorbAge = age;
        d.absorbTicks = 0;
        d.absorbDuration = (int) (100 + Math.log10(Math.max(10, age)) * 80);
        d.meditating = false;
        d.released = false;
        ring.setAbsorber(p.getId());
        if (age > limit) {
            p.sendSystemMessage(Component.translatable("msg.soulcontinent.ring_too_strong", RingAge.format(age), RingAge.format(limit)).withStyle(ChatFormatting.DARK_RED));
        } else {
            p.sendSystemMessage(Component.translatable("msg.soulcontinent.absorb_start", RingAge.format(age)).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.2f, 0.5f);
        SoulFX.fx(p.serverLevel(), SoulFX.Fx.GLYPH_CIRCLE, p.position(), Vec3.ZERO, RingAge.glowColor(age), 3f, d.absorbDuration + 10, p.getId());
        sync(p);
    }

    private static void tickAbsorb(ServerPlayer p, SoulData d, ServerLevel level) {
        Entity e = level.getEntity(d.absorbEntity);
        if (!(e instanceof SoulRingEntity ring) || !ring.isAlive() || ring.distanceTo(p) > 12) {
            cancelAbsorb(p, d, true);
            return;
        }
        d.absorbTicks++;
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 10, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.JUMP, 10, 128, false, false));
        double progress = (double) d.absorbTicks / d.absorbDuration;
        int col = RingAge.glowColor(d.absorbAge);
        if (d.absorbTicks % 2 == 0) SoulFX.spiral(level, p.position(), 2.2 * (1 - progress) + 0.6, 2.4, 10, col, d.absorbTicks * 0.3);
        if (d.absorbTicks % 30 == 0) level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 0.5f + (float) progress);

        int limit = d.nextRingLimit();
        double risk = (double) d.absorbAge / limit;
        if (risk > 1.0 && d.absorbTicks % 20 == 0) {
            // Кольцо сильнее тела: энергия разрывает меридианы
            float dmg = (float) ((risk - 1.0) * 10.0 + 1.0);
            p.hurt(p.damageSources().magic(), dmg);
            p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0));
            SoulFX.burst(level, p.position().add(0, 1, 0), 20, 0.4, 0xFF2020, 0.5f);
            if (!p.isAlive()) {
                cancelAbsorb(p, d, false);
                return;
            }
        }
        if (risk > 1.6 && progress > 0.5) {
            // Взрыв: поглощение невозможно
            level.explode(null, p.getX(), p.getY() + 1, p.getZ(), 2.5f, Level.ExplosionInteraction.NONE);
            p.hurt(p.damageSources().magic(), p.getMaxHealth() * 0.7f);
            p.sendSystemMessage(Component.translatable("msg.soulcontinent.absorb_fail").withStyle(ChatFormatting.DARK_RED));
            ring.discard();
            cancelAbsorb(p, d, false);
            return;
        }
        if (d.absorbTicks >= d.absorbDuration) {
            int age = d.absorbAge;
            String species = ring.getSpecies();
            ring.discard();
            d.addRing(age, species);
            com.soulcontinent.entity.Mutation ringMu = com.soulcontinent.entity.Mutation.ofSpecies(species);
            if (ringMu != com.soulcontinent.entity.Mutation.NONE) {
                p.sendSystemMessage(Component.translatable("msg.soulcontinent.mutant_ring", ringMu.displayName())
                        .withStyle(s -> s.withColor(ringMu.color).withBold(true)));
                SoulFX.fx(level, SoulFX.Fx.GLYPH_CIRCLE, p.position(), Vec3.ZERO, ringMu.color, 4, 60, p.getId());
            }
            d.absorbEntity = -1;
            int bonus = 1 + (age >= 10000 ? 1 : 0) + (age >= 100000 ? 2 : 0);
            d.xp = 0;
            levelUp(p, d, bonus);
            d.mana = d.maxMana();
            int idx = d.rings.size();
            SoulFX.column(level, p.position(), 5, 60, col);
            for (int i = 0; i < 4; i++) SoulFX.ring(level, p.position().add(0, 0.3 + i * 0.4, 0), 1.5 + i * 0.5, 48, col, 0.9f);
            level.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1f, 0.8f);
            SoulFX.fx(level, SoulFX.Fx.PILLAR, p.position(), Vec3.ZERO, col, 9, 50, p.getId());
            SoulFX.fx(level, SoulFX.Fx.SPHERE, p.position().add(0, 1, 0), Vec3.ZERO, col, 5, 18, -1);
            SoulFX.fx(level, SoulFX.Fx.RING_BURST, p.position().add(0, 0.2, 0), Vec3.ZERO, col, 8, 20, -1);
            SoulFX.fx(level, SoulFX.Fx.SHAKE, p.position(), Vec3.ZERO, 0, 0.9f, 20, -1);
            p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("msg.soulcontinent.ring_title", idx).withStyle(s -> s.withColor(RingAge.glowColor(age)))));
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("msg.soulcontinent.ring_sub", RingAge.format(age), d.soul.skillName(idx - 1, d.ringAspect(idx - 1)))));
            applyStats(p, d);
        }
    }

    public static void cancelAbsorb(ServerPlayer p, SoulData d, boolean message) {
        if (d.absorbEntity >= 0) {
            Entity e = p.serverLevel().getEntity(d.absorbEntity);
            if (e instanceof SoulRingEntity ring) ring.setAbsorber(-1);
        }
        d.absorbEntity = -1;
        d.absorbTicks = 0;
        if (message) p.displayClientMessage(Component.translatable("msg.soulcontinent.absorb_cancel").withStyle(ChatFormatting.GRAY), true);
        sync(p);
    }

    // ---------------------------------------------------------------- клавиши

    public static void handleAction(ServerPlayer p, Action action) {
        SoulData d = SoulCapability.get(p);
        if (!d.awakened || d.isAbsorbing()) return;
        switch (action) {
            case RELEASE -> {
                d.released = !d.released;
                if (!d.released) {
                    d.trueBodyTicks = 0;
                } else {
                    SoulFX.burst(p.serverLevel(), p.position().add(0, 1, 0), 30, 0.5, d.soul.color, 0.6f);
                    p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, SoundSource.PLAYERS, 0.8f, 1.3f);
                    SoulFX.fx(p.serverLevel(), SoulFX.Fx.RING_BURST, p.position().add(0, 0.1, 0), Vec3.ZERO, d.soul.color, 3, 12, -1);
                    SoulFX.fx(p.serverLevel(), SoulFX.Fx.CAST_POSE, p.position(), Vec3.ZERO, d.soul.color, 1, 12, p.getId(), 1);
                }
                applyStats(p, d);
            }
            case NEXT -> d.selected = d.rings.isEmpty() ? 0 : (d.selected + 1) % d.rings.size();
            case PREV -> d.selected = d.rings.isEmpty() ? 0 : (d.selected - 1 + d.rings.size()) % d.rings.size();
            case MEDITATE -> {
                if (d.meditating) {
                    d.meditating = false;
                    p.displayClientMessage(Component.translatable("msg.soulcontinent.meditate_stop").withStyle(ChatFormatting.AQUA), true);
                } else startMeditation(p, d);
            }
            case CAST -> cast(p, d);
            case BONE_SKILL -> BoneSkills.cast(p, d);
            case NEXT_BONE -> {
                if (!d.bones.isEmpty()) {
                    d.selectedBone = (d.selectedBone + 1) % d.bones.size();
                    SoulBoneType t = d.bones.keySet().toArray(new SoulBoneType[0])[d.selectedBone];
                    p.displayClientMessage(Component.translatable("boneskill.soulcontinent." + t.id).withStyle(ChatFormatting.GOLD), true);
                }
            }
            case DOUBLE_JUMP -> BoneSkills.doubleJump(p, d);
        }
        sync(p);
    }

    private static void cast(ServerPlayer p, SoulData d) {
        if (d.rings.isEmpty()) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.no_rings").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (!d.released) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.release_first").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        int idx = Math.min(d.selected, d.rings.size() - 1);
        SkillEffect skill = d.soul.skill(idx);
        if (skill == null) return;
        if (d.cooldowns[idx] > 0) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.cooldown", String.format("%.1f", d.cooldowns[idx] / 20f)).withStyle(ChatFormatting.GRAY), true);
            return;
        }
        int cost = skill.cost(idx);
        if (d.mana < cost) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.no_mana").withStyle(ChatFormatting.BLUE), true);
            return;
        }
        if (skill.execute(p, d, idx)) {
            d.mana -= cost;
            d.cooldowns[idx] = skill.cooldown;
            d.meditating = false;
            p.displayClientMessage(Component.translatable("msg.soulcontinent.skill_used", idx + 1, d.soul.skillName(idx, d.ringAspect(idx)))
                    .withStyle(s -> s.withColor(RingAge.glowColor(d.ringAge(idx)))), true);
        }
    }

    // ---------------------------------------------------------------- характеристики

    public static void applyStats(ServerPlayer p, SoulData d) {
        double hp = 0, atk = 0, arm = 0, spd = 0, tgh = 0, kb = 0;
        if (d.awakened) {
            hp = d.level * 0.3;
            atk = d.level * 0.05;
            spd = d.level * 0.0012;
            // Каждое кольцо даёт характеристики по своему возрасту (10 лет ×1 … 100 000 лет ×5.6)
            for (int i = 0; i < d.rings.size(); i++) {
                com.soulcontinent.entity.Mutation mu = d.ringMutation(i);
                double pw = RingAge.power(d.rings.get(i)) * mu.ringMult * (d.ringDivine(i) ? 2.0 : 1.0);
                switch (mu) {
                    case GIANT -> { hp += 2.0 * pw; kb += 0.05 * pw; }
                    case BLOODLUST -> atk += 0.3 * pw;
                    case CRYSTAL -> { arm += 0.5 * pw; tgh += 0.2 * pw; }
                    case STORM, SPECTRAL -> spd += 0.006 * pw;
                    case INFERNO, VOID -> atk += 0.2 * pw;
                    case FROST -> { tgh += 0.25 * pw; hp += 0.5 * pw; }
                    case GOLDEN -> { hp += 1.0 * pw; atk += 0.15 * pw; arm += 0.2 * pw; }
                    default -> {}
                }
                hp += 1.6 * pw;
                atk += 0.35 * pw;
                arm += 0.45 * pw;
                tgh += 0.12 * pw;
                switch (d.ringAspect(i)) {
                    case EARTH -> arm += 0.4 * pw;
                    case FIRE, SHADOW -> atk += 0.15 * pw;
                    case WIND, THUNDER -> spd += 0.004 * pw;
                    case LIFE -> hp += 0.8 * pw;
                    case FROST -> tgh += 0.15 * pw;
                    case LIGHT, MOON -> hp += 0.4 * pw;
                    default -> {}
                }
            }
            for (var e : d.bones.entrySet()) {
                double s = RingAge.power(e.getValue().age()) * 0.5;
                switch (e.getKey()) {
                    case HEAD -> hp += 2 * s;
                    case TORSO -> { hp += 8 * s; tgh += 2 * s; }
                    case LEFT_ARM, RIGHT_ARM -> atk += 1.5 * s;
                    case LEFT_LEG, RIGHT_LEG -> spd += 0.04 * s;
                    case EXTERNAL -> { arm += 3 * s; kb += 0.1 * s; }
                }
            }
            if (d.released) {
                double r = 1 + d.rings.size() * 0.15;
                switch (d.soul.kind) {
                    case BEAST -> { atk += 1.5 * r; spd += 0.06; hp += 2 * r; }
                    case PLANT -> { arm += 2 * r; hp += 4 * r; }
                    case TOOL -> { atk += 2.5 * r; kb += 0.1; }
                    default -> {}
                }
            }
            if (d.trueBodyTicks > 0) { hp += 20; atk += 6; arm += 6; tgh += 4; kb += 0.5; }
            if (d.soul.isUseless()) { atk *= 0.5; hp *= 0.6; }
        }
        set(p, Attributes.MAX_HEALTH, HP_ID, "soul_health", Math.floor(hp), AttributeModifier.Operation.ADDITION);
        set(p, Attributes.ATTACK_DAMAGE, ATK_ID, "soul_attack", atk, AttributeModifier.Operation.ADDITION);
        set(p, Attributes.ARMOR, ARM_ID, "soul_armor", arm, AttributeModifier.Operation.ADDITION);
        set(p, Attributes.MOVEMENT_SPEED, SPD_ID, "soul_speed", spd, AttributeModifier.Operation.MULTIPLY_BASE);
        set(p, Attributes.ARMOR_TOUGHNESS, TGH_ID, "soul_toughness", tgh, AttributeModifier.Operation.ADDITION);
        set(p, Attributes.KNOCKBACK_RESISTANCE, KB_ID, "soul_kb", Math.min(1.0, kb), AttributeModifier.Operation.ADDITION);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static void set(ServerPlayer p, Attribute attr, UUID id, String name, double value, AttributeModifier.Operation op) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        inst.removeModifier(id);
        if (value != 0) inst.addTransientModifier(new AttributeModifier(id, name, value, op));
    }

    // ---------------------------------------------------------------- ритуалы

    /** Разрушение кольца: кольцо исчезает, мастер теряет 10 уровней и должен заново культивировать. */
    public static void shatterRing(ServerPlayer p, int index) {
        SoulData d = SoulCapability.get(p);
        if (!d.awakened || index < 0 || index >= d.rings.size() || d.isAbsorbing()) return;
        int age = d.rings.get(index);
        d.removeRing(index);
        int maxLevel = d.rings.size() * 10 + 9;
        d.level = Math.max(1, Math.min(d.level - 10, maxLevel));
        d.xp = 0;
        d.released = false;
        ServerLevel level = p.serverLevel();
        int col = RingAge.glowColor(age);
        SoulFX.fx(level, SoulFX.Fx.RING_BURST, p.position().add(0, 1, 0), Vec3.ZERO, col, 6, 20, -1);
        SoulFX.fx(level, SoulFX.Fx.SPHERE, p.position().add(0, 1, 0), Vec3.ZERO, 0xFF2020, 4, 14, -1);
        SoulFX.fx(level, SoulFX.Fx.SHAKE, p.position(), Vec3.ZERO, 0, 1.0f, 20, -1);
        SoulFX.burst(level, p.position().add(0, 1, 0), 120, 0.8, col, 0.8f);
        level.playSound(null, p.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.5f, 0.5f);
        level.playSound(null, p.blockPosition(), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.PLAYERS, 0.8f, 1.2f);
        p.hurt(p.damageSources().magic(), Math.min(p.getHealth() - 1, 6));
        p.sendSystemMessage(Component.translatable("msg.soulcontinent.ring_shattered", index + 1, RingAge.format(age), d.level).withStyle(ChatFormatting.DARK_RED));
        applyStats(p, d);
        sync(p);
    }

    /** Ритуал Перерождения: с 20 уровня боевую душу можно сменить. Подношение: чёрное ядро и ледяной лотос. */
    public static void beginRebirth(ServerPlayer p) {
        SoulData d = SoulCapability.get(p);
        if (!d.awakened || d.level < 20) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.rebirth_level").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (d.rebirthTicks > 0 || d.isAbsorbing()) return;
        var inv = p.getInventory();
        boolean creative = p.getAbilities().instabuild;
        int core = -1, lotus = -1;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var st = inv.getItem(i);
            if (core < 0 && (st.is(com.soulcontinent.registry.ModItems.BEAST_CORES.get(3).get()) || st.is(com.soulcontinent.registry.ModItems.BEAST_CORES.get(4).get()))) core = i;
            if (lotus < 0 && st.is(com.soulcontinent.registry.ModItems.ICE_LOTUS.get())) lotus = i;
        }
        if (!creative && (core < 0 || lotus < 0)) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.rebirth_offering").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!creative) {
            inv.getItem(core).shrink(1);
            inv.getItem(lotus).shrink(1);
        }
        d.rebirthTicks = 160;
        d.released = false;
        d.meditating = false;
        ServerLevel level = p.serverLevel();
        SoulFX.fx(level, SoulFX.Fx.GLYPH_CIRCLE, p.position(), Vec3.ZERO, 0xFFD27A, 4.5f, 170, p.getId());
        SoulFX.fx(level, SoulFX.Fx.PILLAR, p.position(), Vec3.ZERO, 0xFFFFFF, 10, 170, p.getId());
        SoulFX.fx(level, SoulFX.Fx.CAST_POSE, p.position(), Vec3.ZERO, 0xFFD27A, 1, 160, p.getId(), 4);
        level.playSound(null, p.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.8f, 1.4f);
        p.sendSystemMessage(Component.translatable("msg.soulcontinent.rebirth_start").withStyle(ChatFormatting.GOLD));
        sync(p);
    }

    private static void tickRebirth(ServerPlayer p, SoulData d) {
        d.rebirthTicks--;
        ServerLevel level = p.serverLevel();
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 6, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 5, 0, false, false));
        if (d.rebirthTicks % 4 == 0) SoulFX.spiral(level, p.position(), 2.0, 3.0, 14, d.soul.color, d.rebirthTicks * 0.2);
        if (d.rebirthTicks == 80) {
            // Старая душа покидает тело
            SoulFX.fx(level, SoulFX.Fx.SOUL_RISE, p.position(), Vec3.ZERO, d.soul.color, 1, 60, p.getId(), d.soul.ordinal());
            level.playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.5f, 0.6f);
        }
        if (d.rebirthTicks == 0) {
            MartialSoul old = d.soul;
            d.soul = MartialSoul.rollExcept(p.getRandom(), old);
            if (d.soul.isUseless() && p.getRandom().nextInt(2) == 0) d.soul = MartialSoul.rollExcept(p.getRandom(), old);
            d.level = Math.max(20, d.level - 5);
            d.xp = 0;
            d.trueBodyTicks = 0;
            d.domainTicks = 0;
            d.cooldowns = new int[SoulData.MAX_RINGS];
            SoulFX.fx(level, SoulFX.Fx.SOUL_RISE, p.position(), Vec3.ZERO, d.soul.color, 1, 100, p.getId(), d.soul.ordinal());
            SoulFX.fx(level, SoulFX.Fx.SPHERE, p.position().add(0, 1, 0), Vec3.ZERO, d.soul.color, 7, 20, -1);
            SoulFX.fx(level, SoulFX.Fx.SHAKE, p.position(), Vec3.ZERO, 0, 1.0f, 25, -1);
            level.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1f, 0.9f);
            p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
            p.connection.send(new ClientboundSetTitleTextPacket(d.soul.displayName().copy().withStyle(s -> s.withColor(d.soul.color).withBold(true))));
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("msg.soulcontinent.rebirth_done", old.displayName())));
            applyStats(p, d);
            sync(p);
        }
    }

    // ---------------------------------------------------------------- синхронизация

    public static void sync(ServerPlayer p) {
        SoulData d = SoulCapability.get(p);
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new SyncSoulPacket(d.save()));
        ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), SyncVisualPacket.of(p, d));
    }
}
