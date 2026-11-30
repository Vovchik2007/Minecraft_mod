package com.soulcontinent.world;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.soul.SoulFX;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Бушующее море вокруг Острова Бога Моря: волны накатывают на пловцов и лодки, швыряют и закручивают их.
 * Чем ближе к острову (до Святых Столпов) — тем сильнее. На самом острове и у причалов спокойно.
 */
@Mod.EventBusSubscriber(modid = SoulContinent.MODID)
public class SeaWaves {
    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 10 != 0) return;
        double dx = p.getX() - ContinentLayoutData.SEA_ISLE_X, dz = p.getZ() - ContinentLayoutData.SEA_ISLE_Z;
        double d = Math.sqrt(dx * dx + dz * dz);
        double inner = SpecialStructures.ISLE_CORE + 8, outer = ContinentLayoutData.SEA_ISLE_R + 260;
        if (d < inner || d > outer) return;
        Entity target = p.getVehicle() instanceof Boat b ? b : p;
        if (!target.isInWater() && !(target instanceof Boat)) return;
        // сильнее всего у Святых Столпов
        double k = 1 - Math.abs(d - (inner + 60)) / (outer - inner);
        k = Math.max(0.25, k);
        var rnd = p.getRandom();
        double ang = rnd.nextDouble() * Math.PI * 2;
        Vec3 push = new Vec3(Math.cos(ang), 0, Math.sin(ang)).scale(0.25 * k)
                .add(new Vec3(dx, 0, dz).normalize().scale(0.18 * k)) // волны отбрасывают от острова
                .add(0, 0.12 * k, 0);
        target.setDeltaMovement(target.getDeltaMovement().add(push));
        target.hurtMarked = true;
        if (rnd.nextInt(6) == 0) {
            SoulFX.fx(p.serverLevel(), SoulFX.Fx.WAVE, p.position(), Vec3.ZERO, 0x3A8CFF, 16 + rnd.nextInt(10), 40, -1);
            p.level().playSound(null, p.blockPosition(), SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.WEATHER, 2f, 0.5f);
            p.level().playSound(null, p.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.WEATHER, 2f, 0.6f);
            target.setDeltaMovement(target.getDeltaMovement().add(push.scale(4)).add(0, 0.5 * k, 0));
            if (target instanceof Boat && rnd.nextInt(3) == 0) p.stopRiding(); // волна переворачивает лодку
            p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, p.getX(), p.getY() + 1, p.getZ(), 80, 2, 0.5, 2, 0.4);
        }
    }
}
