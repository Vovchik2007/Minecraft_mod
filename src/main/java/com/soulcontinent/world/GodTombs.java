package com.soulcontinent.world;

import com.soulcontinent.entity.SpiritBeastEntity;
import com.soulcontinent.soul.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

/**
 * Гробницы богов: шесть древних усыпальниц по всему континенту. В глубине каждой — алтарь наследия.
 * Когда стражи гробницы повержены, мастер (40+ уровня) может принять наследие бога: божественное золотое кольцо
 * (1 500 000 лет, сила ×2) и вечное благословение бога. Наследие можно принять только одно.
 */
public final class GodTombs {
    private GodTombs() {}

    public static final int DIVINE_RING_AGE = 1_500_000;

    public static int count() {
        return ContinentLayoutData.TOMB_GODS.length;
    }

    public static String god(int i) {
        return ContinentLayoutData.TOMB_GODS[i];
    }

    public static int x(int i) {
        return ContinentLayoutData.TOMB_POS[i][0];
    }

    public static int z(int i) {
        return ContinentLayoutData.TOMB_POS[i][1];
    }

    public static int nearest(double px, double pz) {
        int best = -1;
        double bd = Double.MAX_VALUE;
        for (int i = 0; i < count(); i++) {
            double d = Math.hypot(x(i) - px, z(i) - pz);
            if (d < bd) { bd = d; best = i; }
        }
        return best;
    }

    public static int color(String god) {
        return switch (god) {
            case "sky_thunder" -> 0x7FD4FF;
            case "ice_empress" -> 0xC8F4FF;
            case "asura" -> 0xFF3030;
            case "sun_king" -> 0xFFD040;
            case "poison_lord" -> 0x70FF50;
            default -> 0x60E8A0;
        };
    }

    public static Aspect aspect(String god) {
        return switch (god) {
            case "sky_thunder" -> Aspect.THUNDER;
            case "ice_empress" -> Aspect.FROST;
            case "asura" -> Aspect.FIRE;
            case "sun_king" -> Aspect.LIGHT;
            case "poison_lord" -> Aspect.POISON;
            default -> Aspect.LIFE;
        };
    }

    /** Вечное благословение бога (обновляется каждые 5 секунд). */
    public static MobEffect blessing(String god) {
        return switch (god) {
            case "sky_thunder" -> MobEffects.MOVEMENT_SPEED;
            case "ice_empress" -> MobEffects.DAMAGE_RESISTANCE;
            case "asura" -> MobEffects.DAMAGE_BOOST;
            case "sun_king" -> MobEffects.FIRE_RESISTANCE;
            case "poison_lord" -> MobEffects.REGENERATION;
            default -> MobEffects.HEALTH_BOOST;
        };
    }

    public static void pointToNearest(ServerPlayer p) {
        int i = nearest(p.getX(), p.getZ());
        if (i < 0) return;
        double a = Math.toDegrees(Math.atan2(z(i) - p.getZ(), x(i) - p.getX()));
        String[] n = {"east", "southeast", "south", "southwest", "west", "northwest", "north", "northeast"};
        int k = (int) Math.round(((a % 360) + 360) % 360 / 45.0) % 8;
        p.sendSystemMessage(Component.translatable("msg.soulcontinent.tomb_map", Component.translatable("god.soulcontinent." + god(i)),
                (int) Math.hypot(x(i) - p.getX(), z(i) - p.getZ()), Component.translatable("dir.soulcontinent." + n[k]), x(i), z(i))
                .withStyle(s -> s.withColor(color(god(i)))));
    }

    public static void useAltar(ServerPlayer p, BlockPos pos) {
        int i = nearest(pos.getX(), pos.getZ());
        if (i < 0) return;
        String god = god(i);
        SoulData d = SoulCapability.get(p);
        ServerLevel sl = p.serverLevel();
        if (!d.godLegacy.isEmpty()) {
            p.sendSystemMessage(Component.translatable("msg.soulcontinent.legacy_has", Component.translatable("god.soulcontinent." + d.godLegacy)).withStyle(ChatFormatting.GRAY));
            return;
        }
        // Мешают только живые стражи гробницы (обычные звери снаружи не в счёт)
        if (!sl.getEntitiesOfClass(SpiritBeastEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(40, 12, 40),
                b -> b.isAlive() && b.getPersistentData().getBoolean("sc_guardian")).isEmpty()) {
            p.sendSystemMessage(Component.translatable("msg.soulcontinent.legacy_guardians").withStyle(ChatFormatting.RED));
            return;
        }
        if (!d.awakened || d.level < 40) {
            p.sendSystemMessage(Component.translatable("msg.soulcontinent.legacy_level").withStyle(ChatFormatting.RED));
            return;
        }
        String species = "god:" + god;
        if (d.rings.size() < SoulData.MAX_RINGS) {
            d.addRing(DIVINE_RING_AGE, species);
        } else {
            // все кольца заняты — самое слабое кольцо становится божественным
            int weakest = 0;
            for (int k = 1; k < d.rings.size(); k++) if (d.rings.get(k) < d.rings.get(weakest)) weakest = k;
            d.removeRing(weakest);
            d.addRing(DIVINE_RING_AGE, species);
        }
        d.godLegacy = god;
        int col = color(god);
        SoulFX.fx(sl, SoulFX.Fx.PILLAR, p.position(), Vec3.ZERO, col, 8, 120, p.getId());
        SoulFX.fx(sl, SoulFX.Fx.GLYPH_CIRCLE, p.position(), Vec3.ZERO, 0xFFD700, 6, 120, p.getId());
        SoulFX.fx(sl, SoulFX.Fx.SOUL_RISE, p.position(), Vec3.ZERO, col, 1, 100, p.getId(), d.soul.ordinal());
        SoulFX.fx(sl, SoulFX.Fx.SHAKE, p.position(), Vec3.ZERO, 0, 1f, 30, -1);
        sl.playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 2f, 0.8f);
        sl.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 2f, 0.5f);
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 80, 30));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("god.soulcontinent." + god).withStyle(s -> s.withColor(col).withBold(true))));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("msg.soulcontinent.legacy_sub").withStyle(ChatFormatting.GOLD)));
        p.server.getPlayerList().broadcastSystemMessage(Component.translatable("msg.soulcontinent.legacy_broadcast", p.getDisplayName(),
                Component.translatable("god.soulcontinent." + god)).withStyle(ChatFormatting.GOLD), false);
        SoulManager.applyStats(p, d);
        SoulManager.sync(p);
    }

    /** Благословение принятого наследия. */
    public static void tickBlessing(ServerPlayer p) {
        SoulData d = SoulCapability.get(p);
        if (d.godLegacy.isEmpty()) return;
        p.addEffect(new MobEffectInstance(blessing(d.godLegacy), 140, 1, true, false));
    }
}
