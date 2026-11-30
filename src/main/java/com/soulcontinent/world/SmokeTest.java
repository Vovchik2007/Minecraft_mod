package com.soulcontinent.world;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Автопроверка для CI (переменная окружения SC_SMOKETEST): генерирует особые постройки и создаёт всех зверей. */
@Mod.EventBusSubscriber(modid = SoulContinent.MODID)
public class SmokeTest {
    @SubscribeEvent
    public static void started(ServerStartedEvent e) {
        if (System.getenv("SC_SMOKETEST") == null) return;
        ServerLevel level = e.getServer().overworld();
        int[][] targets = new int[GodTombs.count() + 2][];
        for (int i = 0; i < GodTombs.count(); i++) targets[i] = new int[]{GodTombs.x(i), GodTombs.z(i)};
        targets[GodTombs.count()] = new int[]{ContinentLayoutData.SEA_ISLE_X, ContinentLayoutData.SEA_ISLE_Z};
        targets[GodTombs.count() + 1] = new int[]{ContinentLayoutData.CITIES[4].cx(), ContinentLayoutData.CITIES[4].cz()};
        for (int[] t : targets) {
            try {
                for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
                    level.getChunk((t[0] >> 4) + dx, (t[1] >> 4) + dz, ChunkStatus.FULL, true);
                SoulContinent.LOGGER.info("SMOKE ok structure at {} {}", t[0], t[1]);
            } catch (Exception ex) {
                SoulContinent.LOGGER.error("SMOKE FAIL structure at {} {}", t[0], t[1], ex);
            }
        }
        // редкие локации: по одной каждого типа
        boolean[] seen = new boolean[SpecialStructures.Site.TYPES];
        for (int cx = -12; cx <= 12; cx++) for (int cz = -12; cz <= 12; cz++) {
            var site = SpecialStructures.Site.at(cx, cz);
            if (site == null || seen[site.type()]) continue;
            seen[site.type()] = true;
            try {
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
                    level.getChunk((site.x() >> 4) + dx, (site.z() >> 4) + dz, ChunkStatus.FULL, true);
                SoulContinent.LOGGER.info("SMOKE ok site type {} at {} {}", site.type(), site.x(), site.z());
            } catch (Exception ex) {
                SoulContinent.LOGGER.error("SMOKE FAIL site", ex);
            }
        }
        try {
            FloatingCity.smoke(level);
            SoulContinent.LOGGER.info("SMOKE ok floating city");
        } catch (Exception ex) {
            SoulContinent.LOGGER.error("SMOKE FAIL floating city", ex);
        }
        int ok = 0;
        for (BeastSpecies sp : BeastSpecies.values()) {
            try {
                var b = ModEntities.beast(sp).create(level);
                b.moveTo(0, 120, 0, 0, 0);
                b.finalizeSpawn(level, level.getCurrentDifficultyAt(b.blockPosition()), MobSpawnType.COMMAND, null, null);
                b.tick();
                b.discard();
                ok++;
            } catch (Exception ex) {
                SoulContinent.LOGGER.error("SMOKE FAIL beast {}", sp.id, ex);
            }
        }
        try {
            var t = ModEntities.TRADER.get().create(level);
            t.setTraderType(0);
            t.getOffers();
            SoulContinent.LOGGER.info("SMOKE ok trader offers {}", t.getOffers().size());
        } catch (Exception ex) {
            SoulContinent.LOGGER.error("SMOKE FAIL trader", ex);
        }
        SoulContinent.LOGGER.info("SMOKE beasts ok {}/{}", ok, BeastSpecies.values().length);
        e.getServer().halt(false);
    }
}
