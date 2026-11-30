package com.soulcontinent.world;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.entity.SpiritBeastEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Собственный спавнер зверей духа. Обычный спавн монстров Minecraft делит общий лимит со всеми
 * мобами и переставал работать, когда рядом копились древние/мутировавшие звери, которые не исчезают.
 * Здесь у каждого игрока своя «плотность» зверей: вокруг него всегда поддерживается нужное количество,
 * дальние звери тихо исчезают, а на новых местах появляются новые — по спискам биома.
 */
@Mod.EventBusSubscriber(modid = SoulContinent.MODID)
public class BeastSpawner {
    private static final int RADIUS_COUNT = 64;

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)) return;
        if (level.getGameTime() % 20 == 0 && !level.players().isEmpty()) {
            List<com.soulcontinent.network.MapPlayersPacket.Entry> list = new ArrayList<>();
            for (ServerPlayer p : level.players()) list.add(new com.soulcontinent.network.MapPlayersPacket.Entry(p.getGameProfile().getName(), p.getX(), p.getZ(), p.getYRot()));
            var pkt = new com.soulcontinent.network.MapPlayersPacket(list);
            for (ServerPlayer p : level.players())
                com.soulcontinent.network.ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), pkt);
        }
        if (!level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)) return;
        if (level.getGameTime() % 40 != 0) return;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            trySpawnAround(level, p);
            ForestLords.check(level, p);
        }
    }

    /** Сколько зверей держать вокруг игрока: в глубине леса больше. */
    private static int target(ServerLevel level, BlockPos pos) {
        double depth = ContinentLayout.forestDepth(pos.getX(), pos.getZ());
        if (ContinentLayout.cityAt(pos.getX(), pos.getZ(), 24) != null) return 3;
        return 6 + (int) (depth * 14);
    }

    private static void trySpawnAround(ServerLevel level, ServerPlayer p) {
        BlockPos center = p.blockPosition();
        int have = level.getEntitiesOfClass(SpiritBeastEntity.class, p.getBoundingBox().inflate(RADIUS_COUNT, 48, RADIUS_COUNT)).size();
        int need = target(level, center) - have;
        if (need <= 0) return;
        RandomSource rnd = level.random;
        int attempts = Math.min(need, 3);
        for (int a = 0; a < attempts; a++) {
            double ang = rnd.nextDouble() * Math.PI * 2;
            double dist = 24 + rnd.nextDouble() * 32;
            int x = center.getX() + (int) (Math.cos(ang) * dist);
            int z = center.getZ() + (int) (Math.sin(ang) * dist);
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            if (ContinentLayout.cityAt(x, z, 8) != null) continue;
            spawnAt(level, x, z, rnd);
        }
    }

    /** Приманка: зверь появляется рядом с точкой. */
    public static void spawnNear(ServerLevel level, BlockPos c, int dist) {
        double a = level.random.nextDouble() * Math.PI * 2;
        spawnAt(level, c.getX() + (int) (Math.cos(a) * dist), c.getZ() + (int) (Math.sin(a) * dist), level.random);
    }

    @SuppressWarnings("unchecked")
    private static void spawnAt(ServerLevel level, int x, int z, RandomSource rnd) {
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
        boolean water = level.getFluidState(top.below()).is(net.minecraft.tags.FluidTags.WATER);
        var biome = level.getBiome(top);
        List<MobSpawnSettings.SpawnerData> list = new ArrayList<>();
        int total = 0;
        for (MobSpawnSettings.SpawnerData sd : biome.value().getMobSettings().getMobs(MobCategory.MONSTER).unwrap()) {
            var key = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(sd.type);
            if (key == null || !SoulContinent.MODID.equals(key.getNamespace())) continue;
            boolean aquatic = com.soulcontinent.entity.BeastSpecies.byId(key.getPath()).aquatic();
            if (aquatic != water) continue;
            list.add(sd);
            total += sd.getWeight().asInt();
        }
        if (list.isEmpty() || total <= 0) return;
        int r = rnd.nextInt(total);
        MobSpawnSettings.SpawnerData pick = list.get(0);
        for (MobSpawnSettings.SpawnerData sd : list) {
            r -= sd.getWeight().asInt();
            if (r < 0) { pick = sd; break; }
        }
        BlockPos pos = water ? top.below(2 + rnd.nextInt(4)) : top;
        if (water && !level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)) pos = top.below();
        if (!water && (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir())) return;
        int n = pick.minCount + rnd.nextInt(Math.max(1, pick.maxCount - pick.minCount + 1));
        for (int i = 0; i < n; i++) {
            SpiritBeastEntity b = ((EntityType<SpiritBeastEntity>) pick.type).create(level);
            if (b == null) return;
            b.moveTo(pos.getX() + 0.5 + rnd.nextInt(3) - 1, pos.getY(), pos.getZ() + 0.5 + rnd.nextInt(3) - 1, rnd.nextFloat() * 360, 0);
            if (!level.noCollision(b)) continue;
            b.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null);
            level.addFreshEntityWithPassengers(b);
        }
    }
}
