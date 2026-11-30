package com.soulcontinent.world;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.entity.Mutation;
import com.soulcontinent.entity.SpiritBeastEntity;
import com.soulcontinent.registry.ModBlocks;
import com.soulcontinent.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Особые постройки мира, строятся по колонкам в каждом чанке (как города):
 * — шесть Гробниц Богов: площадь с обелисками, врата, лестница в подземный зал, стражи, алтарь наследия;
 * — Остров Бога Моря: храм Бога Моря на вершине со статуей трезубца, площадь, белые дома с синими крышами
 *   на террасах, причалы и семь Святых Столпов в море вокруг острова.
 */
public final class SpecialStructures {
    private SpecialStructures() {}

    public static final int TOMB_R = 26;
    public static final int ISLE_CORE = 96;

    /** Вызывается для каждого чанка. Возвращает true, если что-то строилось. */
    public static boolean place(WorldGenLevel level, int x0, int z0) {
        boolean any = false;
        for (int i = 0; i < GodTombs.count(); i++) {
            int tx = GodTombs.x(i), tz = GodTombs.z(i);
            if (Math.abs(tx - (x0 + 8)) < TOMB_R + 24 && Math.abs(tz - (z0 + 8)) < TOMB_R + 24) {
                new Tomb(level, i).chunk(x0, z0);
                any = true;
            }
        }
        int ix = ContinentLayoutData.SEA_ISLE_X, iz = ContinentLayoutData.SEA_ISLE_Z;
        int reach = ISLE_CORE + 70;
        if (Math.abs(ix - (x0 + 8)) < reach && Math.abs(iz - (z0 + 8)) < reach) {
            new SeaIsle(level).chunk(x0, z0);
            any = true;
        }
        return any;
    }

    /** Общие помощники колонок. */
    abstract static class Col {
        final WorldGenLevel level;
        final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int x, z;

        Col(WorldGenLevel level) {
            this.level = level;
        }

        void set(int y, BlockState s) {
            pos.set(x, y, z);
            level.setBlock(pos, s, 2);
        }

        void fill(int y0, int y1, BlockState s) {
            for (int y = y0; y <= y1; y++) set(y, s);
        }

        void chest(int y, String loot, Direction f) {
            pos.set(x, y, z);
            level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, f), 2);
            RandomizableContainerBlockEntity.setLootTable(level, level.getRandom(), pos.immutable(), SoulContinent.id(loot));
        }

        void chunk(int x0, int z0) {
            for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
                x = x0 + dx;
                z = z0 + dz;
                column();
            }
        }

        abstract void column();
    }

    // ================================================================ Гробница бога

    static final class Tomb extends Col {
        final int idx, cx, cz, base, hall;
        final String god;
        final BlockState wall, floor, accent, pillar, glow, top;

        Tomb(WorldGenLevel level, int idx) {
            super(level);
            this.idx = idx;
            this.god = GodTombs.god(idx);
            this.cx = GodTombs.x(idx);
            this.cz = GodTombs.z(idx);
            this.base = (int) Math.round(ContinentMap.baseHeight(cx, cz)) + 1;
            this.hall = base - 16;
            switch (god) {
                case "sky_thunder" -> { wall = Blocks.DEEPSLATE_TILES.defaultBlockState(); floor = Blocks.POLISHED_DEEPSLATE.defaultBlockState(); accent = Blocks.OXIDIZED_CUT_COPPER.defaultBlockState(); pillar = Blocks.PRISMARINE_BRICKS.defaultBlockState(); glow = Blocks.SEA_LANTERN.defaultBlockState(); top = Blocks.LIGHTNING_ROD.defaultBlockState(); }
                case "ice_empress" -> { wall = Blocks.PACKED_ICE.defaultBlockState(); floor = Blocks.BLUE_ICE.defaultBlockState(); accent = Blocks.QUARTZ_BRICKS.defaultBlockState(); pillar = Blocks.QUARTZ_PILLAR.defaultBlockState(); glow = Blocks.SEA_LANTERN.defaultBlockState(); top = Blocks.END_ROD.defaultBlockState(); }
                case "asura" -> { wall = Blocks.RED_NETHER_BRICKS.defaultBlockState(); floor = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(); accent = Blocks.GILDED_BLACKSTONE.defaultBlockState(); pillar = Blocks.CRIMSON_HYPHAE.defaultBlockState(); glow = Blocks.SHROOMLIGHT.defaultBlockState(); top = Blocks.SOUL_LANTERN.defaultBlockState(); }
                case "sun_king" -> { wall = Blocks.CUT_SANDSTONE.defaultBlockState(); floor = Blocks.SMOOTH_SANDSTONE.defaultBlockState(); accent = Blocks.GOLD_BLOCK.defaultBlockState(); pillar = Blocks.CHISELED_SANDSTONE.defaultBlockState(); glow = Blocks.GLOWSTONE.defaultBlockState(); top = Blocks.LANTERN.defaultBlockState(); }
                case "poison_lord" -> { wall = Blocks.MOSSY_STONE_BRICKS.defaultBlockState(); floor = Blocks.DEEPSLATE_BRICKS.defaultBlockState(); accent = Blocks.EMERALD_BLOCK.defaultBlockState(); pillar = Blocks.MUD_BRICKS.defaultBlockState(); glow = Blocks.VERDANT_FROGLIGHT.defaultBlockState(); top = Blocks.SOUL_LANTERN.defaultBlockState(); }
                default -> { wall = Blocks.PRISMARINE.defaultBlockState(); floor = Blocks.DARK_PRISMARINE.defaultBlockState(); accent = Blocks.EMERALD_BLOCK.defaultBlockState(); pillar = Blocks.QUARTZ_PILLAR.defaultBlockState(); glow = Blocks.SEA_LANTERN.defaultBlockState(); top = Blocks.END_ROD.defaultBlockState(); }
            }
        }

        @Override
        void column() {
            int lx = x - cx, lz = z - cz;
            int ax = Math.abs(lx), az = Math.abs(lz);
            int m = Math.max(ax, az);
            if (m > TOMB_R) return;
            // наземная площадь
            fill(base - 6, base - 1, floor);
            fill(base, base + 24, Blocks.AIR.defaultBlockState());
            set(base - 1, ((ax + az) % 4 == 0) ? accent : floor);
            if (m == TOMB_R) { fill(base, base + 1, wall); set(base + 2, Blocks.STONE_BRICK_WALL.defaultBlockState()); }
            // восемь обелисков
            if ((ax == 18 && az == 18) || (ax == 0 && az == 22) || (az == 0 && ax == 22)) {
                fill(base, base + 9, pillar);
                set(base + 10, accent);
                set(base + 11, glow);
                set(base + 12, top);
            }
            // мавзолей над входом: врата с порталом
            if (m <= 8) {
                boolean edge = m == 8;
                if (edge && !(az == 8 && ax <= 2 && lz < 0)) fill(base, base + 8, wall);
                if (m <= 8) set(base + 9, m == 8 ? accent : wall);
                if (m <= 6) set(base + 10, wall);
                if (m <= 4) set(base + 11, accent);
                if (m <= 2) set(base + 12, wall);
                if (m == 0) { set(base + 13, glow); set(base + 14, top); }
                if (edge && (ax == 8 && az == 8)) { fill(base, base + 11, pillar); set(base + 12, glow); }
            }
            // подземный зал
            if (m <= 16) {
                int hy = hall;
                fill(hy - 2, hy - 1, floor);
                if (m == 16) {
                    fill(hy, hy + 10, wall);
                } else {
                    fill(hy, hy + 9, Blocks.AIR.defaultBlockState());
                    set(hy + 10, wall);
                    // узор пола: светящиеся линии печати
                    double d = Math.sqrt(lx * lx + lz * lz);
                    if (Math.abs(d - 7) < 0.5 || Math.abs(d - 12) < 0.5 || (ax == az && m < 12)) set(hy - 1, glow);
                    // колонны
                    if ((ax == 11 || ax == 5) && (az == 11 || az == 5)) { fill(hy, hy + 9, pillar); set(hy + 4, accent); }
                    // помост и алтарь наследия
                    if (m <= 3) set(hy, accent);
                    if (m <= 1) set(hy + 1, floor);
                    if (lx == 0 && lz == 0) set(hy + 2, ModBlocks.GOD_ALTAR.get().defaultBlockState());
                    // сокровища в углах
                    if (ax == 14 && az == 14) chest(hy, "chests/god_tomb", lz < 0 ? Direction.SOUTH : Direction.NORTH);
                    // статуи у стен
                    if ((ax == 14 && az == 0) || (az == 14 && ax == 0 && lz > 0)) { fill(hy, hy + 2, pillar); set(hy + 3, accent); set(hy + 4, glow); }
                    // стражи гробницы
                    if ((lx == 7 && lz == 7) || (lx == -7 && lz == 7) || (lx == 8 && lz == -9)) spawnGuardian(hy);
                }
            }
            // лестница вниз (вход с севера через врата мавзолея) — спускается прямо в зал
            if (ax <= 2 && lz >= -7 && lz <= 8) {
                int step = lz + 7; // 0..15
                int y = base - 1 - step;
                for (int yy = y + 1; yy <= base + 8; yy++) set(yy, Blocks.AIR.defaultBlockState());
                set(y, ax == 2 ? wall : Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
                if (ax == 2) { fill(y + 1, Math.min(base - 1, y + 3), wall); if (step % 3 == 0) set(y + 1, glow); }
            }
        }

        void spawnGuardian(int y) {
            BeastSpecies[] pool = switch (god) {
                case "sky_thunder" -> new BeastSpecies[]{BeastSpecies.AZURE_DRAGON, BeastSpecies.THUNDER_BEAR, BeastSpecies.STORM_EAGLE};
                case "ice_empress" -> new BeastSpecies[]{BeastSpecies.ICE_BEAR, BeastSpecies.ICE_PHOENIX, BeastSpecies.ICE_SCORPION};
                case "asura" -> new BeastSpecies[]{BeastSpecies.BLAZE_LION, BeastSpecies.FIRE_PHOENIX, BeastSpecies.TERROR_BEAR};
                case "sun_king" -> new BeastSpecies[]{BeastSpecies.GOLDEN_DRAGON, BeastSpecies.WHITE_TIGER, BeastSpecies.GOLDEN_CENTIPEDE};
                case "poison_lord" -> new BeastSpecies[]{BeastSpecies.MANDALA_SERPENT, BeastSpecies.BONE_DRAGON, BeastSpecies.FACE_SPIDER};
                default -> new BeastSpecies[]{BeastSpecies.CRYSTAL_UNICORN, BeastSpecies.SKY_PYTHON, BeastSpecies.TITAN_APE};
            };
            BeastSpecies sp = pool[Math.floorMod(x * 31 + z * 17, pool.length)];
            SpiritBeastEntity b = ModEntities.beast(sp).create(level.getLevel());
            if (b == null) return;
            b.moveTo(x + 0.5, y, z + 0.5, 0, 0);
            CompoundTag tag = new CompoundTag();
            tag.putInt("BeastAge", 30000 + level.getRandom().nextInt(120000));
            tag.putString("Mutation", Mutation.values()[1 + level.getRandom().nextInt(Mutation.values().length - 1)].id());
            b.finalizeSpawn(level, level.getCurrentDifficultyAt(pos.immutable()), MobSpawnType.STRUCTURE, null, tag);
            b.setCustomName(Component.translatable("entity.soulcontinent.tomb_guardian", b.getType().getDescription()));
            b.setCustomNameVisible(true);
            b.setPersistenceRequired();
            level.addFreshEntityWithPassengers(b);
        }
    }

    // ================================================================ Остров Бога Моря

    static final class SeaIsle extends Col {
        final int cx = ContinentLayoutData.SEA_ISLE_X, cz = ContinentLayoutData.SEA_ISLE_Z;
        static final int BASE = 70;
        static final BlockState WHITE = Blocks.QUARTZ_BLOCK.defaultBlockState(), WHITE_B = Blocks.QUARTZ_BRICKS.defaultBlockState(),
                BLUE = Blocks.PRISMARINE_BRICKS.defaultBlockState(), DARK = Blocks.DARK_PRISMARINE.defaultBlockState(),
                GOLD = Blocks.GOLD_BLOCK.defaultBlockState(), LAMP = Blocks.SEA_LANTERN.defaultBlockState(), PILLAR = Blocks.QUARTZ_PILLAR.defaultBlockState(),
                SAND = Blocks.SMOOTH_SANDSTONE.defaultBlockState(), GLASS = Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();

        SeaIsle(WorldGenLevel level) {
            super(level);
        }

        /** Высота террасы: остров поднимается к храму ступенями. */
        static int terrace(double d) {
            if (d < 26) return BASE + 18;
            if (d < 44) return BASE + 12;
            if (d < 64) return BASE + 6;
            return BASE;
        }

        @Override
        void column() {
            int lx = x - cx, lz = z - cz;
            double d = Math.sqrt(lx * lx + lz * lz);
            holyPillars(lx, lz, d);
            if (d > ISLE_CORE) {
                pier(lx, lz, d);
                return;
            }
            int top = terrace(d);
            // основание острова
            fill(BASE - 12, top - 1, d > ISLE_CORE - 6 ? SAND : Blocks.STONE.defaultBlockState());
            set(top - 1, d < 64 ? WHITE_B : Blocks.GRASS_BLOCK.defaultBlockState());
            fill(top, top + 40, Blocks.AIR.defaultBlockState());
            // края террас — белые парапеты
            boolean edge = terrace(d + 1.2) != top && d > 20;
            double ang = Math.atan2(lz, lx);
            boolean stair = Math.abs(lx) <= 2 || Math.abs(lz) <= 2;
            if (edge && !stair) { set(top, WHITE); if (Math.floorMod((int) (ang * d), 6) == 0) { set(top + 1, PILLAR); set(top + 2, LAMP); } }
            // большие лестницы по 4 сторонам
            if (stair && d >= 20 && d < 70) {
                set(top - 1, Math.abs(lx) <= 1 || Math.abs(lz) <= 1 ? BLUE : WHITE_B);
            }
            // аллеи и площадь Бога Моря на средней террасе
            if (d >= 44 && d < 64 && (Math.abs(lx) <= 3 || Math.abs(lz) <= 3)) set(top - 1, BLUE);
            if (d >= 26 && d < 44) {
                set(top - 1, ((int) (d) % 4 == 0) ? BLUE : WHITE_B);
                // статуя Бога Моря на площади (к югу от храма)
                int sx = lx, sz = lz - 34;
                if (Math.abs(sx) <= 1 && Math.abs(sz) <= 1) { fill(top, top + 2, WHITE); if (sx == 0 && sz == 0) { fill(top + 3, top + 7, GOLD); set(top + 8, LAMP); set(top + 9, Blocks.LIGHTNING_ROD.defaultBlockState()); } }
                // фонтаны-чаши
                for (int k = 0; k < 4; k++) {
                    double fa = Math.PI / 4 + k * Math.PI / 2;
                    double fx = Math.cos(fa) * 35, fz = Math.sin(fa) * 35;
                    double fd = Math.hypot(lx - fx, lz - fz);
                    if (fd < 3.5) { set(top - 1, DARK); if (fd > 2.5) set(top, WHITE); else set(top, Blocks.WATER.defaultBlockState()); if (fd < 0.8) { fill(top, top + 2, PILLAR); set(top + 3, LAMP); } }
                }
            }
            // жилые кварталы — белые дома с синими крышами на нижних террасах
            if (d >= 46 && d < 92 && !stair && Math.abs(lx) > 4 && Math.abs(lz) > 4) house(lx, lz, top);
            // Храм Бога Моря на вершине
            if (d < 24) temple(lx, lz, top, d);
        }

        void house(int lx, int lz, int top) {
            int cell = 11;
            int u = Math.floorMod(lx, cell), v = Math.floorMod(lz, cell);
            if (u < 2 || v < 2) { set(top - 1, ((u + v) & 1) == 0 ? WHITE_B : SAND); return; }
            int a = u - 2, b = v - 2; // 0..8
            long h = Math.floorDiv(lx, cell) * 73856093L ^ Math.floorDiv(lz, cell) * 19349663L;
            if ((h & 7) == 0) { // садик
                set(top - 1, Blocks.GRASS_BLOCK.defaultBlockState());
                if (a == 4 && b == 4) { fill(top, top + 3, Blocks.BIRCH_LOG.defaultBlockState()); fill(top + 3, top + 5, Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState()); }
                return;
            }
            int hh = 4 + (int) (h >>> 3 & 1) * 2;
            boolean wallC = a == 0 || b == 0 || a == 8 || b == 8;
            boolean corner = (a == 0 || a == 8) && (b == 0 || b == 8);
            set(top - 1, Blocks.BIRCH_PLANKS.defaultBlockState());
            if (wallC) {
                fill(top, top + hh - 1, corner ? PILLAR : WHITE);
                if (!corner && (a == 4 || b == 4)) {
                    if ((b == 0 && a == 4) ) { set(top, Blocks.AIR.defaultBlockState()); set(top + 1, Blocks.AIR.defaultBlockState()); }
                    else set(top + 1, GLASS);
                }
            } else {
                fill(top, top + hh - 1, Blocks.AIR.defaultBlockState());
                // интерьер: кровать, сундук, бочка, свет
                if (a == 1 && b == 7) set(top, Blocks.BARREL.defaultBlockState());
                if (a == 7 && b == 7) chest(top, "chests/sea_isle", Direction.NORTH);
                if (a == 4 && b == 4) set(top + hh - 1, LAMP);
                if (a == 7 && b == 1) set(top, Blocks.CYAN_CARPET.defaultBlockState());
                if (a == 1 && b == 1) set(top, Blocks.POTTED_BLUE_ORCHID.defaultBlockState());
            }
            // плоская синяя крыша с куполком
            int ry = top + hh;
            set(ry, BLUE);
            if (a >= 2 && a <= 6 && b >= 2 && b <= 6) set(ry + 1, a == 4 && b == 4 ? LAMP : DARK);
            if (a == 4 && b == 4) set(ry + 2, GOLD);
        }

        void temple(int lx, int lz, int top, double d) {
            int ax = Math.abs(lx), az = Math.abs(lz);
            int m = Math.max(ax, az);
            set(top - 1, (ax + az) % 3 == 0 ? GOLD : WHITE_B);
            // ступенчатое основание
            if (m <= 16) set(top, WHITE);
            if (m <= 14) { set(top + 1, WHITE_B); }
            int fl = top + 2;
            if (m <= 14) set(fl - 1, (ax + az) % 4 == 0 ? BLUE : WHITE);
            // колоннада по периметру
            if (m == 13 && (ax % 3 == 1 || az % 3 == 1) && !(az <= 2 && lz > 0)) { fill(fl, fl + 9, PILLAR); set(fl + 10, GOLD); }
            // внутренний наос
            if (m == 9 && !(az == 9 && lz > 0 && ax <= 2)) { fill(fl, fl + 9, WHITE); if ((ax + az) % 4 == 0) set(fl + 4, GLASS); }
            if (m <= 8) fill(fl, fl + 9, Blocks.AIR.defaultBlockState());
            // крыша: ступенчатая пирамида с синей черепицей
            if (m <= 14) set(fl + 11, BLUE);
            if (m <= 11) set(fl + 12, DARK);
            if (m <= 8) set(fl + 13, BLUE);
            if (m <= 5) set(fl + 14, DARK);
            if (m <= 2) set(fl + 15, GOLD);
            // внутри: алтарь Бога Моря и трезубец
            if (m <= 2) set(fl, DARK);
            if (lx == 0 && lz == 0) {
                set(fl + 1, LAMP);
                fill(fl + 16, fl + 26, GOLD);
                set(fl + 27, LAMP);
            }
            // зубцы трезубца на вершине
            if (lz == 0 && ax == 2) { fill(fl + 22, fl + 28, GOLD); set(fl + 29, LAMP); }
            if (lz == 0 && ax == 1) set(fl + 22, GOLD);
            if (ax == 0 && lz == 0) fill(fl + 27, fl + 31, GOLD);
            // чаша воды у алтаря
            if (m == 4 && (ax + az) % 2 == 0) set(fl, Blocks.WATER.defaultBlockState());
            if ((lx == 6 || lx == -6) && lz == -6) chest(fl, "chests/sea_isle", Direction.SOUTH);
        }

        /** Семь Святых Столпов в море вокруг острова. */
        void holyPillars(int lx, int lz, double d) {
            for (int k = 0; k < 7; k++) {
                double a = Math.PI * 2 * k / 7;
                double px = Math.cos(a) * (ISLE_CORE + 40), pz = Math.sin(a) * (ISLE_CORE + 40);
                double pd = Math.hypot(lx - px, lz - pz);
                if (pd > 5) continue;
                if (pd <= 4) fill(BASE - 26, BASE + 1, DARK);
                if (pd <= 2.5) {
                    fill(BASE + 2, BASE + 38, pd <= 1.2 ? LAMP : BLUE);
                    set(BASE + 39, GOLD);
                    if (pd < 0.8) { set(BASE + 40, LAMP); set(BASE + 41, Blocks.END_ROD.defaultBlockState()); }
                }
                if (pd > 3.2 && pd <= 4.2) { set(BASE + 2, WHITE); if (((int) (Math.atan2(lz - pz, lx - px) * 6) & 1) == 0) set(BASE + 3, PILLAR); }
            }
        }

        /** Причалы на 4 стороны. */
        void pier(int lx, int lz, double d) {
            if (d > ISLE_CORE + 34) return;
            boolean ns = Math.abs(lx) <= 2, ew = Math.abs(lz) <= 2;
            if (!ns && !ew) return;
            set(BASE - 1, Blocks.BIRCH_PLANKS.defaultBlockState());
            fill(BASE, BASE + 3, Blocks.AIR.defaultBlockState());
            if ((Math.abs(lx) == 2 || Math.abs(lz) == 2)) {
                if (((int) d) % 6 == 0) { fill(BASE - 8, BASE - 1, Blocks.BIRCH_LOG.defaultBlockState()); set(BASE, Blocks.BIRCH_FENCE.defaultBlockState()); set(BASE + 1, Blocks.LANTERN.defaultBlockState()); }
            }
        }
    }
}
