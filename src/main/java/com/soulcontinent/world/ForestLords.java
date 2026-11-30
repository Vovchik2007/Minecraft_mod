package com.soulcontinent.world;

import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.entity.SpiritBeastEntity;
import com.soulcontinent.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Повелители лесов: в самом сердце каждого леса живёт один зверь миллиона лет с золотым кольцом.
 * Появляется, когда мастер подходит к центру; после гибели возрождается через 3 игровых дня.
 */
public final class ForestLords {
    private ForestLords() {}

    public static final int RESPAWN = 72000;
    private static final BeastSpecies[] LORDS = {BeastSpecies.TITAN_APE, BeastSpecies.SKY_PYTHON, BeastSpecies.SILVER_DRAGON, BeastSpecies.GOLDEN_DRAGON,
            BeastSpecies.AZURE_DRAGON, BeastSpecies.TERROR_BEAR, BeastSpecies.BONE_DRAGON, BeastSpecies.WHITE_TIGER, BeastSpecies.DARK_PHOENIX, BeastSpecies.CRYSTAL_UNICORN};

    public static BeastSpecies lordOf(int forestIndex, ContinentLayout.Forest f) {
        return switch (f.flavor()) {
            case "great" -> BeastSpecies.TITAN_APE;          // страж Великого Леса — Титаническая обезьяна
            case "sunset" -> BeastSpecies.SKY_PYTHON;        // Небесный бык-питон
            case "mist" -> BeastSpecies.SILVER_DRAGON;       // Серебряный дракон-повелитель
            case "scarlet" -> BeastSpecies.FIRE_PHOENIX;     // Огненный феникс
            default -> LORDS[Math.floorMod(forestIndex * 7 + f.key().hashCode(), LORDS.length)];
        };
    }

    public static class Data extends SavedData {
        final CompoundTag killed = new CompoundTag();

        static Data load(CompoundTag t) {
            Data d = new Data();
            d.killed.merge(t.getCompound("killed"));
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.put("killed", killed.copy());
            return t;
        }

        static Data get(ServerLevel l) {
            return l.getDataStorage().computeIfAbsent(Data::load, Data::new, "soulcontinent_forest_lords");
        }
    }

    /** Вызывается из спавнера раз в 2 секунды для каждого игрока. */
    public static void check(ServerLevel level, ServerPlayer p) {
        var forests = ContinentLayout.forests();
        for (int i = 0; i < forests.length; i++) {
            ContinentLayout.Forest f = forests[i];
            double d = Math.hypot(p.getX() - f.cx(), p.getZ() - f.cz());
            if (d > Math.max(80, f.radius() * 0.3)) continue;
            if (!level.hasChunk(f.cx() >> 4, f.cz() >> 4)) continue;
            Data data = Data.get(level);
            long killedAt = data.killed.getLong(f.key());
            if (killedAt != 0 && level.getGameTime() - killedAt < RESPAWN) continue;
            final String key = f.key();
            boolean exists = !level.getEntitiesOfClass(SpiritBeastEntity.class, new net.minecraft.world.phys.AABB(f.cx(), level.getMinBuildHeight(), f.cz(),
                    f.cx(), level.getMaxBuildHeight(), f.cz()).inflate(160, 0, 160), b -> key.equals(b.getPersistentData().getString("sc_lord"))).isEmpty();
            if (exists) continue;
            BeastSpecies sp = lordOf(i, f);
            SpiritBeastEntity b = ModEntities.beast(sp).create(level);
            if (b == null) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, f.cx(), f.cz());
            b.moveTo(f.cx() + 0.5, y + 1, f.cz() + 0.5, 0, 0);
            CompoundTag tag = new CompoundTag();
            tag.putInt("BeastAge", 1_000_000 + level.random.nextInt(800_000));
            b.finalizeSpawn(level, level.getCurrentDifficultyAt(new BlockPos(f.cx(), y, f.cz())), MobSpawnType.EVENT, null, tag);
            b.getPersistentData().putString("sc_lord", key);
            b.setCustomName(Component.translatable("entity.soulcontinent.forest_lord", b.getType().getDescription(), Component.translatable("region.soulcontinent." + key)));
            b.setCustomNameVisible(true);
            b.setPersistenceRequired();
            level.addFreshEntity(b);
            p.sendSystemMessage(Component.translatable("msg.soulcontinent.lord_awakens", b.getCustomName()).withStyle(s -> s.withColor(0xFFD700).withBold(true)));
        }
    }

    public static void onDeath(ServerLevel level, SpiritBeastEntity b) {
        String key = b.getPersistentData().getString("sc_lord");
        if (key.isEmpty()) return;
        Data d = Data.get(level);
        d.killed.putLong(key, level.getGameTime());
        d.setDirty();
        level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("msg.soulcontinent.lord_slain", b.getDisplayName()).withStyle(s -> s.withColor(0xFFD700)), false);
    }
}
