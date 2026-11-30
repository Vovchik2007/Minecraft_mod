package com.soulcontinent.world;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.entity.SpiritBeastEntity;
import com.soulcontinent.registry.ModBlocks;
import com.soulcontinent.registry.ModEntities;
import com.soulcontinent.soul.SoulFX;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Парящий город. Раз в 10 игровых дней он поднимается из-под земли в небо и висит там 3 дня,
 * затем опускается и исчезает. За день до появления и за день до исчезновения — предупреждение всем игрокам.
 * Внутри: очень ценная добыча для роста силы души и звери, которые живут только здесь.
 */
@Mod.EventBusSubscriber(modid = SoulContinent.MODID)
public final class FloatingCity {
    private FloatingCity() {}

    public static final long CYCLE = 240000, ACTIVE = 72000, DAY = 24000, APPEAR_OFFSET = 216000;
    public static final int R = 42, TOP = 176, BOTTOM = 128, RISE_TICKS = 600;

    public static class Data extends SavedData {
        long cycle = -1;
        int phase; // 0 нет, 1 поднимается, 2 строится, 3 стоит, 4 разрушается
        int x, z, progress;
        boolean warnedAppear, warnedLeave;
        long phaseAt;

        static Data load(CompoundTag t) {
            Data d = new Data();
            d.cycle = t.getLong("cycle");
            d.phase = t.getInt("phase");
            d.x = t.getInt("x");
            d.z = t.getInt("z");
            d.progress = t.getInt("progress");
            d.warnedAppear = t.getBoolean("wa");
            d.warnedLeave = t.getBoolean("wl");
            d.phaseAt = t.getLong("phaseAt");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.putLong("cycle", cycle);
            t.putInt("phase", phase);
            t.putInt("x", x);
            t.putInt("z", z);
            t.putInt("progress", progress);
            t.putBoolean("wa", warnedAppear);
            t.putBoolean("wl", warnedLeave);
            t.putLong("phaseAt", phaseAt);
            return t;
        }

        static Data get(ServerLevel l) {
            return l.getDataStorage().computeIfAbsent(Data::load, Data::new, "soulcontinent_floating_city");
        }
    }

    /** Место появления в цикле k: кольцо вокруг Города Истоков, не над городами. */
    static int[] location(long k) {
        for (int attempt = 0; attempt < 12; attempt++) {
            double a = (k * 2.399 + attempt * 0.7);
            double r = 700 + (Math.floorMod(k * 37 + attempt * 11, 9)) * 90;
            int x = (int) (Math.cos(a) * r), z = (int) (Math.sin(a) * r);
            if (ContinentLayout.cityAt(x, z, 80) == null) return new int[]{x, z};
        }
        return new int[]{900, 900};
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level) || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return;
        long gt = level.getGameTime();
        Data d = Data.get(level);
        long k = gt / CYCLE;
        long appear = k * CYCLE + APPEAR_OFFSET;
        long leave = appear + ACTIVE;
        // новый цикл
        if (d.cycle != k && d.phase == 0) {
            d.cycle = k;
            int[] loc = location(k);
            d.x = loc[0];
            d.z = loc[1];
            d.warnedAppear = d.warnedLeave = false;
            d.setDirty();
        }
        // переход через границу цикла во время активной фазы: доводим исчезновение
        if (gt % 20 == 0) {
            if (d.phase == 0 && !d.warnedAppear && gt >= appear - DAY && gt < appear) {
                d.warnedAppear = true;
                d.setDirty();
                announce(level, "msg.soulcontinent.floating_warn_appear", ChatFormatting.AQUA, d);
            }
            if (d.phase == 0 && gt >= appear && gt < leave) {
                d.phase = 1;
                d.phaseAt = gt;
                d.progress = 0;
                d.setDirty();
                forceChunks(level, d, true);
                announce(level, "msg.soulcontinent.floating_rise", ChatFormatting.GOLD, d);
                fx(level, d, SoulFX.Fx.FLOAT_RISE);
            }
            if (d.phase == 3 && !d.warnedLeave && gt >= leave - DAY) {
                d.warnedLeave = true;
                d.setDirty();
                announce(level, "msg.soulcontinent.floating_warn_leave", ChatFormatting.YELLOW, d);
            }
            if (d.phase == 3 && (gt >= leave || gt < appear)) {
                d.phase = 4;
                d.progress = 0;
                d.phaseAt = gt;
                d.setDirty();
                forceChunks(level, d, true);
                removeEntities(level, d);
                announce(level, "msg.soulcontinent.floating_sink", ChatFormatting.RED, d);
                fx(level, d, SoulFX.Fx.FLOAT_SINK);
            }
        }
        if (d.phase == 1 && gt - d.phaseAt >= RISE_TICKS) {
            d.phase = 2;
            d.setDirty();
        }
        if (d.phase == 1 && gt % 40 == 0) quake(level, d);
        if (d.phase == 2) {
            build(level, d, 140);
            if (d.progress >= (2 * R + 1) * (2 * R + 1)) {
                d.phase = 3;
                d.setDirty();
                spawnBeasts(level, d);
                forceChunks(level, d, false);
            }
        }
        if (d.phase == 4) {
            clear(level, d, 160);
            if (d.progress >= (2 * R + 1) * (2 * R + 1)) {
                d.phase = 0;
                d.setDirty();
                forceChunks(level, d, false);
            }
        }
    }

    private static void announce(ServerLevel level, String key, ChatFormatting col, Data d) {
        Component msg = Component.translatable(key, d.x, d.z).withStyle(col, ChatFormatting.BOLD);
        for (ServerPlayer p : level.players()) {
            p.sendSystemMessage(msg);
            p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("region.soulcontinent.floating_city").withStyle(col)));
            p.connection.send(new ClientboundSetSubtitleTextPacket(msg));
            level.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.AMBIENT, 1f, 0.5f);
        }
    }

    private static void fx(ServerLevel level, Data d, SoulFX.Fx type) {
        SoulFX.fx(level, type, new Vec3(d.x + 0.5, TOP, d.z + 0.5), Vec3.ZERO, 0x9FE8FF, R, RISE_TICKS, -1);
    }

    private static void quake(ServerLevel level, Data d) {
        for (ServerPlayer p : level.players()) {
            if (Math.hypot(p.getX() - d.x, p.getZ() - d.z) < 160) {
                SoulFX.fx(level, SoulFX.Fx.SHAKE, p.position(), Vec3.ZERO, 0, 0.6f, 30, -1);
                level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.AMBIENT, 0.8f, 0.5f);
            }
        }
    }

    private static void forceChunks(ServerLevel level, Data d, boolean on) {
        for (int cx = (d.x - R) >> 4; cx <= (d.x + R) >> 4; cx++)
            for (int cz = (d.z - R) >> 4; cz <= (d.z + R) >> 4; cz++) level.setChunkForced(cx, cz, on);
    }

    // ------------------------------------------------------------------ постройка по колонкам

    private static void build(ServerLevel level, Data d, int perTick) {
        int w = 2 * R + 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int n = 0; n < perTick && d.progress < w * w; n++, d.progress++) {
            int lx = d.progress % w - R, lz = d.progress / w - R;
            column(level, pos, d, lx, lz);
        }
        d.setDirty();
    }

    private static void clear(ServerLevel level, Data d, int perTick) {
        int w = 2 * R + 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int n = 0; n < perTick && d.progress < w * w; n++, d.progress++) {
            int lx = d.progress % w - R, lz = d.progress / w - R;
            if (lx * lx + lz * lz > (R + 1) * (R + 1)) continue;
            for (int y = BOTTOM - 6; y <= TOP + 34; y++) {
                pos.set(d.x + lx, y, d.z + lz);
                if (!level.getBlockState(pos).isAir()) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16);
            }
        }
        d.setDirty();
    }

    private static void set(ServerLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, BlockState s) {
        pos.set(x, y, z);
        level.setBlock(pos, s, 2 | 16);
    }

    private static long h(int x, int z, int k) {
        long v = x * 73856093L ^ z * 19349663L ^ k * 83492791L;
        return Math.floorMod(v * 0x9E3779B97F4A7C15L >>> 13, 1000);
    }

    private static void column(ServerLevel level, BlockPos.MutableBlockPos pos, Data d, int lx, int lz) {
        double dist = Math.sqrt(lx * lx + lz * lz);
        if (dist > R) return;
        int x = d.x + lx, z = d.z + lz;
        // нижний каменный конус с жилами кристаллов
        double depth = (TOP - BOTTOM) * Math.pow(1 - dist / R, 0.7) + (h(x, z, 1) % 4);
        int bottom = (int) (TOP - depth);
        for (int y = bottom; y < TOP - 1; y++) {
            long r = h(x, y, z);
            BlockState s = y < bottom + 3 && r < 300 ? Blocks.DEEPSLATE.defaultBlockState()
                    : r < 25 ? ModBlocks.SOUL_STONE_GLOWING.get().defaultBlockState()
                    : r < 40 ? Blocks.AMETHYST_BLOCK.defaultBlockState()
                    : r < 50 ? Blocks.GOLD_ORE.defaultBlockState()
                    : r < 450 ? Blocks.STONE.defaultBlockState() : Blocks.CALCITE.defaultBlockState();
            set(level, pos, x, y, z, s);
        }
        int top = TOP - 1;
        boolean plaza = dist < 14;
        set(level, pos, x, top, z, plaza ? ((Math.abs(lx) + Math.abs(lz)) % 4 == 0 ? Blocks.GOLD_BLOCK.defaultBlockState() : Blocks.QUARTZ_BRICKS.defaultBlockState())
                : dist > R - 3 ? Blocks.QUARTZ_BLOCK.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState());
        // парапет по краю
        if (dist > R - 1.5) {
            set(level, pos, x, TOP, z, Blocks.QUARTZ_BRICKS.defaultBlockState());
            if (h(x, z, 3) < 120) { set(level, pos, x, TOP + 1, z, Blocks.QUARTZ_PILLAR.defaultBlockState()); set(level, pos, x, TOP + 2, z, Blocks.SEA_LANTERN.defaultBlockState()); }
            return;
        }
        // Дворец Вознесения в центре
        int ax = Math.abs(lx), az = Math.abs(lz), m = Math.max(ax, az);
        if (m <= 9) {
            if (m == 9 && !(az == 9 && lz > 0 && ax <= 1)) for (int y = TOP; y <= TOP + 9; y++) set(level, pos, x, y, z, y % 4 == 2 ? Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState() : Blocks.QUARTZ_BRICKS.defaultBlockState());
            if (m == 9 && ax == 9 && az == 9) for (int y = TOP; y <= TOP + 13; y++) set(level, pos, x, y, z, Blocks.QUARTZ_PILLAR.defaultBlockState());
            if (m <= 9) set(level, pos, x, TOP + 10, z, Blocks.PRISMARINE_BRICKS.defaultBlockState());
            if (m <= 6) set(level, pos, x, TOP + 11, z, Blocks.DARK_PRISMARINE.defaultBlockState());
            if (m <= 3) set(level, pos, x, TOP + 12, z, Blocks.GOLD_BLOCK.defaultBlockState());
            if (m == 0) { for (int y = TOP + 13; y <= TOP + 20; y++) set(level, pos, x, y, z, Blocks.GOLD_BLOCK.defaultBlockState()); set(level, pos, x, TOP + 21, z, Blocks.BEACON.defaultBlockState()); }
            // сокровищница
            if (m == 0) set(level, pos, x, TOP, z, ModBlocks.GATHERING_ARRAY.get().defaultBlockState());
            if ((ax == 6 && az == 6) || (lx == 0 && lz == -7)) {
                pos.set(x, TOP, z);
                level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 2);
                RandomizableContainerBlockEntity.setLootTable(level, level.random, pos.immutable(), SoulContinent.id("chests/floating_city"));
            }
            if (m == 3 && (ax + az) % 3 == 0) set(level, pos, x, TOP, z, ModBlocks.SOUL_LANTERN.get().defaultBlockState());
            return;
        }
        // висячие сады с редкими травами и павильоны
        double ang = Math.atan2(lz, lx);
        int sector = Math.floorMod((int) Math.floor((ang + Math.PI) / (Math.PI / 3)), 6);
        double pcx = Math.cos((sector + 0.5) * Math.PI / 3 - Math.PI) * 26, pcz = Math.sin((sector + 0.5) * Math.PI / 3 - Math.PI) * 26;
        double pd = Math.hypot(lx - pcx, lz - pcz);
        if (pd < 4.5) {
            // павильон
            if (pd > 3.5) for (int y = TOP; y <= TOP + 4; y++) set(level, pos, x, y, z, h(x, z, y) < 500 ? Blocks.QUARTZ_PILLAR.defaultBlockState() : Blocks.AIR.defaultBlockState());
            set(level, pos, x, TOP + 5, z, Blocks.PRISMARINE_BRICKS.defaultBlockState());
            if (pd < 2.5) set(level, pos, x, TOP + 6, z, Blocks.GOLD_BLOCK.defaultBlockState());
            if (pd < 0.8) {
                pos.set(x, TOP, z);
                level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 2);
                RandomizableContainerBlockEntity.setLootTable(level, level.random, pos.immutable(), SoulContinent.id("chests/floating_city"));
            }
            return;
        }
        long r = h(x, z, 7);
        if (r < 70) {
            net.minecraft.world.level.block.Block[] herbs = {ModBlocks.EIGHT_PETAL_LOTUS.get(), ModBlocks.DRAGON_FERN.get(), ModBlocks.JADE_GINSENG.get(),
                    ModBlocks.ICE_LOTUS.get(), ModBlocks.STAR_MOSS.get(), ModBlocks.MOON_ORCHID.get()};
            set(level, pos, x, TOP, z, herbs[(int) (r % herbs.length)].defaultBlockState());
        } else if (r < 85) {
            for (int y = TOP; y <= TOP + 3; y++) set(level, pos, x, y, z, Blocks.AMETHYST_BLOCK.defaultBlockState());
            set(level, pos, x, TOP + 4, z, Blocks.AMETHYST_CLUSTER.defaultBlockState());
        } else if (r < 92) {
            set(level, pos, x, TOP, z, Blocks.FLOWERING_AZALEA.defaultBlockState());
        }
    }

    private static void spawnBeasts(ServerLevel level, Data d) {
        BeastSpecies[] pool = {BeastSpecies.CLOUD_KIRIN, BeastSpecies.STORM_ROC, BeastSpecies.CLOUD_KIRIN, BeastSpecies.STORM_ROC, BeastSpecies.CRYSTAL_UNICORN, BeastSpecies.SILVER_DRAGON};
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            int x = d.x + (int) (Math.cos(a) * 20), z = d.z + (int) (Math.sin(a) * 20);
            SpiritBeastEntity b = ModEntities.beast(pool[i % pool.length]).create(level);
            if (b == null) continue;
            b.moveTo(x + 0.5, TOP + 1, z + 0.5, 0, 0);
            CompoundTag tag = new CompoundTag();
            tag.putInt("BeastAge", 20000 + level.random.nextInt(200000));
            b.finalizeSpawn(level, level.getCurrentDifficultyAt(b.blockPosition()), MobSpawnType.EVENT, null, tag);
            b.getPersistentData().putBoolean("sc_floating", true);
            b.setPersistenceRequired();
            b.setCustomName(Component.translatable("entity.soulcontinent.floating_beast", b.getType().getDescription()));
            level.addFreshEntity(b);
        }
    }

    private static void removeEntities(ServerLevel level, Data d) {
        var box = new net.minecraft.world.phys.AABB(d.x - R - 8, BOTTOM - 10, d.z - R - 8, d.x + R + 8, TOP + 40, d.z + R + 8);
        for (SpiritBeastEntity b : level.getEntitiesOfClass(SpiritBeastEntity.class, box, b -> b.getPersistentData().getBoolean("sc_floating"))) b.discard();
        // игроки на острове плавно спускаются
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, box))
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 1200, 0));
    }

    /** Автопроверка CI: построить и снести город целиком. */
    static void smoke(ServerLevel level) {
        Data d = new Data();
        int[] loc = location(1);
        d.x = loc[0];
        d.z = loc[1];
        forceChunks(level, d, true);
        d.progress = 0;
        while (d.progress < (2 * R + 1) * (2 * R + 1)) build(level, d, 500);
        spawnBeasts(level, d);
        removeEntities(level, d);
        d.progress = 0;
        while (d.progress < (2 * R + 1) * (2 * R + 1)) clear(level, d, 500);
        forceChunks(level, d, false);
    }

    /** Для команды/отладки: где сейчас город и в какой он фазе. */
    public static Component status(ServerLevel level) {
        Data d = Data.get(level);
        long gt = level.getGameTime();
        long k = gt / CYCLE;
        long appear = k * CYCLE + APPEAR_OFFSET;
        long until = d.phase == 0 ? (gt < appear ? appear - gt : appear + CYCLE - gt) : appear + ACTIVE - gt;
        return Component.translatable("msg.soulcontinent.floating_status", d.x, d.z, d.phase, until / 1200);
    }
}
