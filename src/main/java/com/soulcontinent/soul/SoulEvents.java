package com.soulcontinent.soul;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.command.SoulCommand;
import com.soulcontinent.entity.SpiritBeastEntity;
import com.soulcontinent.network.ModNetwork;
import com.soulcontinent.network.SyncVisualPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = SoulContinent.MODID)
public class SoulEvents {

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            // ВАЖНО: не вызываем invalidate() у LazyOptional — Forge «отключает» capability игрока при
            // смене измерения и затем возвращает её. Навсегда инвалидированный LazyOptional ломал данные души.
            event.addCapability(SoulCapability.KEY, new SoulCapability());
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        original.reviveCaps();
        SoulData old = SoulCapability.get(original);
        SoulData now = SoulCapability.get(event.getEntity());
        now.copyFrom(old);
        // После смерти: выпущенная душа и активные состояния сбрасываются
        now.released = false;
        now.meditating = false;
        now.trueBodyTicks = 0;
        now.domainTicks = 0;
        now.absorbEntity = -1;
        now.absorbTicks = 0;
        now.awakeningTicks = 0;
        original.invalidateCaps();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) refresh(sp);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            refresh(sp);
            SoulData d = SoulCapability.get(sp);
            d.mana = d.maxMana() * 0.3f;
        }
    }

    @SubscribeEvent
    public static void changedDim(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) refresh(sp);
    }

    private static void refresh(ServerPlayer sp) {
        SoulData d = SoulCapability.get(sp);
        if (d.isAbsorbing()) {
            d.absorbEntity = -1;
            d.absorbTicks = 0;
        }
        SoulManager.applyStats(sp, d);
        SoulManager.sync(sp);
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), SyncVisualPacket.of(target, SoulCapability.get(target)));
        }
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer sp) {
            SoulManager.tick(sp);
        }
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        // Зеркальное отражение урона
        if (victim instanceof ServerPlayer sp) {
            SoulData d = SoulCapability.get(sp);
            if (d.isAbsorbing()) {
                // Прерывание поглощения сильным ударом
                if (event.getAmount() > 6 && event.getSource().getEntity() != null) SoulManager.cancelAbsorb(sp, d, true);
            }
            if (d.reflectTicks > 0 && event.getSource().getEntity() instanceof LivingEntity attacker && attacker != sp) {
                float reflected = event.getAmount() * 0.6f;
                event.setAmount(event.getAmount() * 0.4f);
                attacker.hurt(sp.damageSources().thorns(sp), reflected);
                SoulFX.burst(sp.serverLevel(), attacker.position().add(0, 1, 0), 15, 0.3, d.soul.color, 0.5f);
            }
            if (d.trueBodyTicks > 0) event.setAmount(event.getAmount() * 0.75f);
        }
        // Бонус урона в ближнем бою при выпущенной душе
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && event.getSource().getDirectEntity() == attacker) {
            SoulData d = SoulCapability.get(attacker);
            if (d.released && d.soul.kind == SoulKind.BEAST) {
                SoulFX.burst(attacker.serverLevel(), victim.position().add(0, victim.getBbHeight() * 0.6, 0), 6, 0.2, d.soul.color, 0.4f);
            }
        }
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
        if (event.getEntity() instanceof SpiritBeastEntity beast && event.getSource().getEntity() instanceof ServerPlayer killer) {
            SoulData d = SoulCapability.get(killer);
            if (d.awakened) {
                d.kills++;
                double xp = Math.min(400, 4 + Math.sqrt(beast.getBeastAge()) * 1.2);
                SoulManager.addXp(killer, d, xp, true);
                SoulManager.sync(killer);
            }
        }
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        SoulCommand.register(event.getDispatcher());
    }
}
