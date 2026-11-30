package com.soulcontinent.world.city;

import com.mojang.serialization.Codec;
import com.soulcontinent.SoulContinent;
import com.soulcontinent.registry.ModBlocks;
import com.soulcontinent.world.ContinentLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Строит города Континента Душ. Запускается в каждом чанке; если чанк попадает в город,
 * постройки вычисляются по колонкам блоков из детерминированного {@link CityPlan}.
 */
public class CityFeature extends Feature<NoneFeatureConfiguration> {
    public CityFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        int x0 = ctx.origin().getX() & ~15, z0 = ctx.origin().getZ() & ~15;
        ContinentLayout.City city = ContinentLayout.cityAt(x0 + 8, z0 + 8, 100);
        if (city == null) return com.soulcontinent.world.SpecialStructures.place(level, x0, z0);
        CityPlan plan = CityPlan.of(city);
        Builder b = new Builder(level, plan);
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                b.column(x0 + dx, z0 + dz);
            }
        }
        return true;
    }

    /** Строитель колонок одного города. */
    static final class Builder {
        final WorldGenLevel level;
        final CityPlan plan;
        final CityPalette p;
        final ContinentLayout.City c;
        final int base;
        final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int x, z;

        Builder(WorldGenLevel level, CityPlan plan) {
            this.level = level;
            this.plan = plan;
            this.p = plan.palette;
            this.c = plan.city;
            this.base = c.baseY();
        }

        void set(int y, BlockState s) {
            pos.set(x, y, z);
            level.setBlock(pos, s, 2);
        }

        BlockState get(int y) {
            pos.set(x, y, z);
            return level.getBlockState(pos);
        }

        void fill(int y0, int y1, BlockState s) {
            for (int y = y0; y <= y1; y++) set(y, s);
        }

        // ================================================================ колонка

        void column(int wx, int wz) {
            x = wx;
            z = wz;
            int lx = wx - c.cx(), lz = wz - c.cz();
            double d = Math.sqrt((double) lx * lx + (double) lz * lz);
            int R = c.radius();
            if (d > R + 4) {
                outsideRoad(lx, lz, d);
                return;
            }
            // Фундамент: заделать пещеры под городом
            for (int y = base - 1; y >= base - 6; y--) {
                if (get(y).isAir() || !get(y).getFluidState().isEmpty()) set(y, y == base - 1 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState());
            }
            if (d >= R) {
                cityWall(lx, lz, d);
                return;
            }
            if (d < plan.plazaRadius) {
                plaza(lx, lz, d);
                centerpiece(lx, lz, d);
                return;
            }
            int u = Math.floorMod(lx + 1, CityPlan.CELL), v = Math.floorMod(lz + 1, CityPlan.CELL);
            if (u < CityPlan.STREET || v < CityPlan.STREET) {
                street(lx, lz, u, v);
                return;
            }
            int li = Math.floorDiv(lx + 1, CityPlan.CELL), lj = Math.floorDiv(lz + 1, CityPlan.CELL);
            CityPlan.Lot lot = plan.lot(li, lj);
            int a = u - CityPlan.STREET, b = v - CityPlan.STREET;
            long h = CityPlan.hash(c.index() * 31 + 7, li, lj);
            switch (lot) {
                case AWAKENING_HALL -> awakeningHall(a, b);
                case HOUSE -> house(a, b, 4 + (int) (h & 1), 4, 18 - (int) ((h >> 3) & 3), 15 - (int) ((h >> 5) & 1), 5, false, Job.BED, h);
                case HOUSE_TALL -> house(a, b, 3, 3, 19, 17, 9, true, Job.BED, h);
                case INN -> house(a, b, 2, 3, 20, 19, 9, true, Job.INN, h);
                case BARRACKS -> house(a, b, 1, 3, 21, 18, 6, false, Job.ARMORER, h);
                case SHOP -> shop(a, b, h);
                case ALCHEMY_HALL -> alchemyHall(a, b, h);
                case RITUAL_TEMPLE -> ritualTemple(a, b, h);
                case MARKET -> market(a, b, h);
                case LIBRARY -> library(a, b, h);
                case ACADEMY -> academy(a, b, h);
                case HUNTER_GUILD -> hunterGuild(a, b, h);
                case TEAHOUSE -> teahouse(a, b, h);
                case SMITHY -> house(a, b, 3, 4, 19, 17, 6, false, Job.SMITH, h);
                case MANOR -> manor(a, b, h);
                case PAGODA -> pagoda(a - 11, b - 11, 5, 5, base, h);
                case GARDEN -> garden(a, b, h);
                case FARM -> farm(a, b, h);
                case WELL -> wellLot(a, b);
                default -> grassLot(a, b, h);
            }
        }

        // ================================================================ улицы и стены

        void street(int lx, int lz, int u, int v) {
            boolean avenue = Math.abs(lx) <= 1 || Math.abs(lz) <= 1;
            BlockState s = avenue ? (Math.abs(lx) == 0 || Math.abs(lz) == 0 ? p.avenue() : p.street())
                    : (((x + z) & 3) == 0 ? p.streetAlt() : p.street());
            set(base - 1, s);
            // Фонари по краю улиц
            boolean nsStreet = u < CityPlan.STREET && v >= CityPlan.STREET;
            boolean ewStreet = v < CityPlan.STREET && u >= CityPlan.STREET;
            if ((nsStreet && u == 0 && v == 14) || (ewStreet && v == 0 && u == 14)) {
                fill(base, base + 2, p.lampPost());
                set(base + 3, p.lamp());
            }
        }

        void outsideRoad(int lx, int lz, double d) {
            int R = c.radius();
            if (d > R + 90) return;
            boolean ns = Math.abs(lx) <= 1 && Math.abs(lz) > R;
            boolean ew = Math.abs(lz) <= 1 && Math.abs(lx) > R;
            if (!ns && !ew) return;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
            BlockState top = get(y);
            if (top.isAir() || !top.getFluidState().isEmpty()) return;
            set(y, Blocks.DIRT_PATH.defaultBlockState());
            fill(y + 1, y + 3, Blocks.AIR.defaultBlockState());
        }

        void cityWall(int lx, int lz, double d) {
            int R = c.radius();
            double r = d - R;
            int wh = p.wallHeight();
            boolean gate = Math.abs(lx) <= 3 || Math.abs(lz) <= 3;
            if (p.palisade()) {
                if (r < 1 || r >= 3) { set(base - 1, Blocks.COARSE_DIRT.defaultBlockState()); return; }
                if (gate) { set(base - 1, p.street()); if (Math.abs(lx) == 3 || Math.abs(lz) == 3) { fill(base, base + wh, p.pillar()); set(base + wh + 1, p.lamp()); } return; }
                int extra = ((x + z) & 1) == 0 ? 1 : 0;
                fill(base, base + wh - 1 + extra, p.pillar());
                return;
            }
            // Башни: 8 штук по кругу
            double ang = Math.atan2(lz, lx);
            for (int k = 0; k < 8; k++) {
                double ta = Math.PI * 2 * k / 8 + Math.PI / 8;
                double tx = Math.cos(ta) * (R + 2), tz = Math.sin(ta) * (R + 2);
                double td = Math.sqrt((lx - tx) * (lx - tx) + (lz - tz) * (lz - tz));
                if (td <= 5.2) {
                    tower(td, wh + 7);
                    return;
                }
            }
            set(base - 1, p.cityWall());
            int top = base + wh - 1;
            if (gate) {
                int open = Math.min(7, wh - 3);
                set(base - 1, p.avenue());
                fill(base + open, top, p.cityWall());
                set(base + open, p.cityWallTop());
                if (Math.abs(lx) == 3 || Math.abs(lz) == 3) fill(base, base + open - 1, p.palacePillar());
                if (r >= 3) set(top + 1, ((int) (ang * R)) % 2 == 0 ? p.cityWallTop() : Blocks.AIR.defaultBlockState());
                return;
            }
            fill(base, top, p.cityWall());
            if (r < 1) set(top, p.cityWallTop());
            if (r >= 3) {
                int step = (int) Math.floor(ang * R);
                if (Math.floorMod(step, 2) == 0) set(top + 1, p.cityWallTop());
            }
            if (r >= 1 && r < 2 && Math.floorMod((int) Math.floor(ang * R), 9) == 0) set(top + 1, p.lamp());
        }

        void tower(double td, int h) {
            set(base - 1, p.cityWall());
            if (td > 4.2) {
                fill(base, base + h - 1, p.cityWall());
                set(base + h, ((x + z) & 1) == 0 ? p.cityWallTop() : Blocks.AIR.defaultBlockState());
            } else {
                fill(base, base + h - 1, p.cityWall());
                set(base + h - 1, p.floor());
                // Конусная крыша
                int k = (int) (4.2 - td);
                for (int y = 0; y <= k; y++) set(base + h + 2 + y, p.roofRidge());
                set(base + h, Blocks.AIR.defaultBlockState());
                set(base + h + 1, Blocks.AIR.defaultBlockState());
                if (td < 0.8) { set(base + h + 7, p.accent()); set(base + h + 8, Blocks.LIGHTNING_ROD.defaultBlockState()); }
                if (Math.abs(td - 3.6) < 0.5) { set(base + h, p.pillar()); set(base + h + 1, p.pillar()); }
            }
        }

        // ================================================================ центральная площадь

        void plaza(int lx, int lz, double d) {
            int ring = (int) (d / 3);
            double ang = Math.atan2(lz, lx);
            boolean spoke = Math.abs(Math.sin(ang * 4)) < 0.08;
            set(base - 1, spoke || ring % 3 == 2 ? p.plazaAccent() : p.plaza());
            if (Math.abs(d - (plan.plazaRadius - 1.5)) < 0.6 && Math.floorMod((int) (ang * plan.plazaRadius), 8) == 0) {
                fill(base, base + 2, p.lampPost());
                set(base + 3, p.lamp());
            }
        }

        void centerpiece(int lx, int lz, double d) {
            switch (c.style()) {
                case WOOD -> ancientTree(lx, lz, d);
                case IMPERIAL -> palace(lx, lz);
                case JADE -> { palacePlatform(lx, lz, 12); pagoda(lx, lz, 7, 7, base + 3, 99); }
                case HOLY -> soulTemple(lx, lz, d);
                case ASH -> arena(lx, lz, d);
                case PORT -> lighthouse(lx, lz, d);
                case BORDER -> watchtower(lx, lz, d);
            }
            int pr = (int) plan.plazaRadius;
            // Фонари души и статуи-стражи по краю площади (алтари и котлы — в особых зданиях города)
            if (Math.abs(lx) == 2 && lz == pr - 2) set(base, ModBlocks.SOUL_LANTERN.get().defaultBlockState());
            if (Math.abs(lx) == 6 && Math.abs(lz) == pr - 5) set(base, ModBlocks.GUARDIAN_STATUE.get().defaultBlockState());
            if (lx == 3 && lz == pr - 6 && ((c.index() & 1) == 0)) spawnGolem();
        }

        void ancientTree(int lx, int lz, double d) {
            if (d < 1.6) fill(base, base + 11, Blocks.OAK_LOG.defaultBlockState());
            if (d < 3.5 && d >= 1.6) set(base - 1, Blocks.MOSS_BLOCK.defaultBlockState());
            for (int y = 7; y <= 15; y++) {
                double rr = 6.5 - Math.abs(y - 11) * 0.9;
                if (d < rr && !(d < 1.6 && y <= 11)) {
                    if (((x * 7 + z * 13 + y * 3) % 11) != 0) set(base + y, Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
                }
            }
            if (Math.abs(d - 3.0) < 0.5 && ((x + z) % 3 == 0)) set(base + 6, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
            if (d > 4.5 && d < 5.5) set(base, Blocks.SPRUCE_FENCE.defaultBlockState());
        }

        void palacePlatform(int lx, int lz, int half) {
            int cheb = Math.max(Math.abs(lx), Math.abs(lz));
            if (cheb <= half) fill(base, base + 2, p.platform());
            else if (cheb == half + 1) fill(base, base + 1, p.platform());
            else if (cheb == half + 2) set(base, p.platform());
            if (cheb <= half + 2 && (Math.abs(lx) <= 2 || Math.abs(lz) <= 2) && cheb > half) {
                // Лестницы с 4 сторон
                int hgt = half + 3 - cheb;
                fill(base, base + hgt - 1, p.avenue());
            }
        }

        void palace(int lx, int lz) {
            palacePlatform(lx, lz, 14);
            int pb = base + 3;
            // Главный зал с двойной крышей
            houseShell(lx, lz, -10, -7, 10, 7, pb, 8, false, Job.NONE, 0, true);
            // Нижний ярус карниза
            int cheb = Math.max(Math.abs(lx) - 10, Math.abs(lz) - 7);
            if (cheb >= 1 && cheb <= 2) {
                Direction f = inwardDir(lx, lz, 10, 7);
                set(pb + 4 - (cheb - 1), stair(f));
            }
            // Красные колонны галереи
            if (cheb == 2 && (Math.floorMod(lx, 3) == 0 || Math.floorMod(lz, 3) == 0) && (Math.abs(lx) == 12 || Math.abs(lz) == 9)) {
                fill(pb, pb + 3, p.palacePillar());
            }
            if (lx == 0 && lz == 3) set(pb, Blocks.GOLD_BLOCK.defaultBlockState());
        }

        void soulTemple(int lx, int lz, double d) {
            // Башня Девяти Колец: белая колонна, вокруг неё парят кольца цветов возраста
            if (d < 6) {
                set(base - 1, p.platform());
                if (d >= 5) fill(base, base + 44, p.houseWall());
                else {
                    set(base + 44, p.accent());
                    if (lx == 0 && lz == 0) { set(base, ModBlocks.AWAKENING_ALTAR.get().defaultBlockState()); fill(base + 40, base + 43, p.glow()); }
                    else if (d < 1.5) set(base + 43, p.glow());
                }
                // Вход
                if (lz < -4 && Math.abs(lx) <= 1) fill(base, base + 3, Blocks.AIR.defaultBlockState());
                if (d < 4 && d > 3) set(base + 45, p.accent());
                if (d < 2.5) { set(base + 46, p.accent()); set(base + 47, Blocks.END_ROD.defaultBlockState()); }
            }
            BlockState[] rings = {Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(),
                    Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState(),
                    Blocks.PURPLE_CONCRETE.defaultBlockState(), Blocks.PURPLE_CONCRETE.defaultBlockState(),
                    Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState()};
            if (Math.abs(d - 9.5) < 0.75) {
                for (int i = 0; i < 9; i++) set(base + 6 + i * 4, rings[i]);
            }
            if (Math.abs(d - 9.5) < 0.6 && ((int) Math.floor(Math.atan2(lz, lx) * 9.5)) % 6 == 0) {
                for (int i = 0; i < 9; i++) set(base + 6 + i * 4 + 1, p.glow());
            }
        }

        void arena(int lx, int lz, double d) {
            if (d < 10) { set(base - 1, Blocks.SAND.defaultBlockState()); return; }
            int seat = (int) (d - 10);
            boolean entrance = Math.abs(lx) <= 1 || Math.abs(lz) <= 1;
            if (entrance) { set(base - 1, p.avenue()); return; }
            fill(base, base + seat, p.platform());
            if (seat >= 1 && ((x + z) & 3) == 0) set(base + seat + 1, Blocks.RED_CARPET.defaultBlockState());
            if (d > plan.plazaRadius - 1.6) fill(base + seat, base + seat + 3, p.cityWall());
        }

        void lighthouse(int lx, int lz, double d) {
            if (d < 4.5) {
                if (d >= 3.5) {
                    for (int y = 0; y < 28; y++) set(base + y, (y / 4) % 2 == 0 ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.RED_CONCRETE.defaultBlockState());
                    fill(base + 28, base + 31, Blocks.GLASS.defaultBlockState());
                    set(base + 32, Blocks.RED_CONCRETE.defaultBlockState());
                } else {
                    fill(base + 28, base + 31, d < 1.5 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.AIR.defaultBlockState());
                    set(base + 32, Blocks.RED_CONCRETE.defaultBlockState());
                    if (d < 2) set(base + 33, Blocks.LIGHTNING_ROD.defaultBlockState());
                }
                if (lz < -3 && Math.abs(lx) <= 0) fill(base, base + 2, Blocks.AIR.defaultBlockState());
            } else if (d < 7) set(base - 1, Blocks.WATER.defaultBlockState());
        }

        void watchtower(int lx, int lz, double d) {
            if (d < 5.2) {
                if (d >= 4.2) fill(base, base + 21, p.cityWall());
                set(base + 21, p.floor());
                set(base + 22, d >= 4.2 && ((x + z) & 1) == 0 ? p.cityWallTop() : Blocks.AIR.defaultBlockState());
                int k = (int) (5.2 - d);
                set(base + 24 + k, p.roofRidge());
                if (lz < -3 && lx == 0) fill(base, base + 2, Blocks.AIR.defaultBlockState());
                if (d < 1) set(base + 30, Blocks.CAMPFIRE.defaultBlockState());
            }
        }

        // ================================================================ дома

        enum Job { NONE, BED, INN, SMITH, SHOP, CLERIC, ARMORER }

        /** Дом в квартале: стены, окна, дверь на север, вальмовая крыша с загнутыми углами, мебель, житель. */
        void house(int a, int b, int fx0, int fz0, int fx1, int fz1, int h, boolean twoFloors, Job job, long hash) {
            groundLot(a, b, hash);
            // Тропинка от улицы к двери
            int doorX = (fx0 + fx1) / 2;
            if (a == doorX && b < fz0) set(base - 1, p.street());
            houseShell(a, b, fx0, fz0, fx1, fz1, base, h, twoFloors, job, hash, false);
        }

        void houseShell(int a, int b, int fx0, int fz0, int fx1, int fz1, int y0, int h, boolean twoFloors, Job job, long hash, boolean grand) {
            boolean inF = a >= fx0 && a <= fx1 && b >= fz0 && b <= fz1;
            boolean inR = a >= fx0 - 1 && a <= fx1 + 1 && b >= fz0 - 1 && b <= fz1 + 1;
            if (!inR) return;
            int doorX = (fx0 + fx1) / 2;
            int cx = (fx0 + fx1) / 2, cz = (fz0 + fz1) / 2;
            if (inF) {
                set(y0 - 1, p.floor());
                boolean edgeX = a == fx0 || a == fx1, edgeZ = b == fz0 || b == fz1;
                boolean corner = edgeX && edgeZ;
                if (edgeX || edgeZ) {
                    for (int y = 0; y < h; y++) {
                        BlockState s;
                        if (corner || (grand && ((edgeZ && Math.floorMod(a - fx0, 4) == 0) || (edgeX && Math.floorMod(b - fz0, 4) == 0)))) s = grand ? p.palacePillar() : p.pillar();
                        else if (y == h - 1 || (twoFloors && y == 4)) s = p.beam(edgeZ ? Direction.Axis.X : Direction.Axis.Z);
                        else if ((y == 1 || y == 2 || (twoFloors && (y == 6 || y == 7))) && windowAt(edgeZ ? a - fx0 : b - fz0)) s = p.window();
                        else s = p.houseWall();
                        set(y0 + y, s);
                    }
                    if (b == fz0 && a == doorX) {
                        set(y0, door(DoubleBlockHalf.LOWER));
                        set(y0 + 1, door(DoubleBlockHalf.UPPER));
                    }
                } else {
                    // Интерьер
                    fill(y0, y0 + h - 1, Blocks.AIR.defaultBlockState());
                    set(y0 + h - 1, p.floor());
                    if (twoFloors) set(y0 + 4, p.floor());
                    if (twoFloors && a == fx0 + 1 && b == fz1 - 1) {
                        for (int y = 0; y <= 4; y++) set(y0 + y, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
                    }
                    if (a == cx && b == cz) {
                        set(y0 + h - 2, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
                        if (twoFloors) set(y0 + 3, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
                        if (job != Job.NONE) spawnVillager(y0);
                    }
                    furniture(a, b, fx0, fz0, fx1, fz1, y0, job, hash, twoFloors);
                }
            }
            // Крыша
            int kw = a - (fx0 - 1), ke = (fx1 + 1) - a, kn = b - (fz0 - 1), ks = (fz1 + 1) - b;
            int k = Math.min(Math.min(kw, ke), Math.min(kn, ks));
            int kMax = Math.min((fx1 - fx0 + 2) / 2, (fz1 - fz0 + 2) / 2);
            int ry = y0 + h + k - 1;
            if (k >= kMax) {
                set(ry, p.roofRidge());
                if (a == cx && b == cz && grand) { set(ry + 1, p.accent()); set(ry + 2, Blocks.LIGHTNING_ROD.defaultBlockState()); }
            } else {
                Direction f = k == kw ? Direction.EAST : k == ke ? Direction.WEST : k == kn ? Direction.SOUTH : Direction.NORTH;
                set(ry, stair(f));
                // Загнутые вверх углы карниза
                boolean roofCorner = (kw == 0 || ke == 0) && (kn == 0 || ks == 0);
                if (roofCorner) set(ry + 1, stair(f.getOpposite()));
            }
        }

        void furniture(int a, int b, int fx0, int fz0, int fx1, int fz1, int y0, Job job, long hash, boolean two) {
            if (a == fx0 + 1 && b == fz1 - 1 && !two) chest(y0, "chests/city_house");
            if (a == fx1 - 1 && b == fz1 - 1) {
                set(y0, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.HEAD));
            }
            if (a == fx1 - 1 && b == fz1 - 2) {
                set(y0, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.FOOT));
            }
            if (a == fx1 - 2 && b == fz1 - 1) {
                BlockState js = switch (job) {
                    case SMITH -> Blocks.SMITHING_TABLE.defaultBlockState();
                    case SHOP -> (hash & 1) == 0 ? Blocks.CARTOGRAPHY_TABLE.defaultBlockState() : Blocks.LOOM.defaultBlockState();
                    case CLERIC -> Blocks.BREWING_STAND.defaultBlockState();
                    case ARMORER -> Blocks.BLAST_FURNACE.defaultBlockState();
                    case INN -> Blocks.SMOKER.defaultBlockState();
                    default -> switch ((int) ((hash >> 7) & 3)) {
                        case 0 -> Blocks.CRAFTING_TABLE.defaultBlockState();
                        case 1 -> Blocks.COMPOSTER.defaultBlockState();
                        case 2 -> Blocks.BARREL.defaultBlockState();
                        default -> Blocks.LECTERN.defaultBlockState();
                    };
                };
                set(y0, js);
            }
            if (job == Job.SMITH) {
                if (a == fx0 + 1 && b == fz1 - 1) set(y0, Blocks.ANVIL.defaultBlockState());
                if (a == fx0 + 2 && b == fz1 - 1) set(y0, Blocks.LAVA_CAULDRON.defaultBlockState());
                if (a == fx0 + 3 && b == fz1 - 1) set(y0, Blocks.GRINDSTONE.defaultBlockState());
            }
            if (job == Job.INN && b == fz0 + 2 && a > fx0 + 1 && a < fx1 - 1 && (a % 2 == 0)) {
                set(y0, Blocks.SPRUCE_FENCE.defaultBlockState());
                set(y0 + 1, Blocks.SPRUCE_PRESSURE_PLATE.defaultBlockState());
            }
            if (a == fx0 + 1 && b == fz0 + 1 && !two) set(y0, Blocks.POTTED_AZALEA.defaultBlockState());
            if (b == (fz0 + fz1) / 2 && a > fx0 + 1 && a < fx1 - 1 && get(y0).isAir()) set(y0, Blocks.RED_CARPET.defaultBlockState());
        }

        boolean windowAt(int i) {
            return Math.floorMod(i, 3) == 2;
        }

        BlockState door(DoubleBlockHalf half) {
            return p.door().defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, half).setValue(DoorBlock.HINGE, DoorHingeSide.LEFT);
        }

        BlockState stair(Direction facing) {
            return p.roofStair().defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, Half.BOTTOM);
        }

        Direction inwardDir(int lx, int lz, int hx, int hz) {
            double ax = Math.abs(lx) / (double) hx, az = Math.abs(lz) / (double) hz;
            if (ax >= az) return lx < 0 ? Direction.EAST : Direction.WEST;
            return lz < 0 ? Direction.SOUTH : Direction.NORTH;
        }

        void shop(int a, int b, long hash) {
            groundLot(a, b, hash);
            house(a, b, 3, 5, 19, 16, 5, false, Job.SHOP, hash);
            // Навес и прилавок перед входом
            if (b >= 1 && b <= 4 && a >= 4 && a <= 18) {
                set(base - 1, p.street());
                if (b == 1 && (a == 4 || a == 18 || a == 11)) fill(base, base + 2, p.lampPost());
                if (b == 1 || b == 2 || b == 3) {
                    BlockState wool = switch ((int) ((hash >> 11) % 4 + 4) % 4) {
                        case 0 -> Blocks.RED_WOOL.defaultBlockState();
                        case 1 -> Blocks.BLUE_WOOL.defaultBlockState();
                        case 2 -> Blocks.YELLOW_WOOL.defaultBlockState();
                        default -> Blocks.GREEN_WOOL.defaultBlockState();
                    };
                    set(base + 3, ((a + b) & 1) == 0 ? wool : Blocks.WHITE_WOOL.defaultBlockState());
                }
                if (b == 3 && a != 11 && (a % 3 != 0)) set(base, Blocks.BARREL.defaultBlockState());
            }
        }

        // ================================================================ особые здания

        /** Зал алхимии: котлы над огнём, полки трав, курильницы, книга рецептов, алхимик-торговец. */
        void alchemyHall(int a, int b, long h) {
            groundLot(a, b, h);
            if (a == 11 && b < 3) set(base - 1, p.avenue());
            houseShell(a, b, 3, 3, 19, 19, base, 7, false, Job.NONE, h, true);
            if (a <= 3 || a >= 19 || b <= 3 || b >= 19) return;
            if (b == 15 && (a == 6 || a == 11 || a == 16)) { set(base - 1, Blocks.MAGMA_BLOCK.defaultBlockState()); set(base, ModBlocks.ALCHEMY_CAULDRON.get().defaultBlockState()); }
            if (b == 18 && a >= 5 && a <= 17) set(base, ModBlocks.ALCHEMY_SHELF.get().defaultBlockState());
            if (a == 4 && b >= 6 && b <= 12 && b % 2 == 0) set(base, ModBlocks.HERB_PLANTER.get().defaultBlockState());
            if (a == 18 && b >= 6 && b <= 12 && b % 2 == 0) set(base, Blocks.BREWING_STAND.defaultBlockState());
            if (a == 9 && b == 9) set(base, ModBlocks.INCENSE_BURNER.get().defaultBlockState());
            if (a == 13 && b == 9) chest(base, "chests/alchemy");
            if (a == 11 && b == 7) spawnTrader(base, 0);
            if ((a == 6 || a == 16) && b == 6) set(base, Blocks.LECTERN.defaultBlockState());
        }

        /** Храм ритуалов: алтари перерождения и разрушения колец, подушки медитации, массив сбора души. */
        void ritualTemple(int a, int b, long h) {
            groundLot(a, b, h);
            if (a == 11 && b < 2) set(base - 1, p.avenue());
            houseShell(a, b, 2, 2, 20, 20, base, 10, false, Job.NONE, h, true);
            if (a <= 2 || a >= 20 || b <= 2 || b >= 20) return;
            double d = Math.sqrt((a - 11) * (a - 11) + (b - 13) * (b - 13));
            if (Math.abs(d - 5) < 0.5) set(base - 1, ModBlocks.SOUL_STONE_GLOWING.get().defaultBlockState());
            if (a == 7 && b == 13) { set(base - 1, Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState()); set(base, ModBlocks.REBIRTH_ALTAR.get().defaultBlockState()); }
            if (a == 15 && b == 13) { set(base - 1, Blocks.CHISELED_DEEPSLATE.defaultBlockState()); set(base, ModBlocks.SHATTER_ALTAR.get().defaultBlockState()); }
            if (a == 11 && b == 13) set(base, ModBlocks.GATHERING_ARRAY.get().defaultBlockState());
            if (b == 18 && a % 3 == 0) set(base, ModBlocks.MEDITATION_CUSHION.get().defaultBlockState());
            if ((a == 4 || a == 18) && b == 17) set(base, ModBlocks.INCENSE_BURNER.get().defaultBlockState());
            if ((a == 4 || a == 18) && (b == 5 || b == 10)) { fill(base, base + 8, p.palacePillar()); set(base + 4, p.glow()); }
            if (a == 11 && b == 18) set(base, ModBlocks.ANCESTRAL_TABLET.get().defaultBlockState());
        }

        /** Рынок: ряды прилавков с навесами и торговцы разных товаров. */
        void market(int a, int b, long h) {
            set(base - 1, ((a + b) & 3) == 0 ? p.streetAlt() : p.street());
            fill(base, base + 6, Blocks.AIR.defaultBlockState());
            int row = (b - 2) % 7;
            boolean stall = a >= 2 && a <= 20 && b >= 2 && b <= 20 && (a - 2) % 6 < 5;
            if (!stall) return;
            int col = (a - 2) % 6;
            if (row == 0 && (col == 0 || col == 4)) fill(base, base + 2, p.lampPost());
            if (row <= 2) {
                BlockState wool = switch ((int) (((a - 2) / 6 + (b - 2) / 7 + h) & 3)) {
                    case 0 -> Blocks.RED_WOOL.defaultBlockState();
                    case 1 -> Blocks.BLUE_WOOL.defaultBlockState();
                    case 2 -> Blocks.YELLOW_WOOL.defaultBlockState();
                    default -> Blocks.CYAN_WOOL.defaultBlockState();
                };
                set(base + 3, ((a + b) & 1) == 0 ? wool : Blocks.WHITE_WOOL.defaultBlockState());
            }
            if (row == 1 && col >= 1 && col <= 3) set(base, col == 2 ? Blocks.BARREL.defaultBlockState() : Blocks.SPRUCE_SLAB.defaultBlockState());
            if (row == 2 && col == 2) spawnTrader(base, (int) Math.floorMod(((a - 2) / 6) * 3 + (b - 2) / 7 + h, 5));
        }

        /** Библиотека: стеллажи, кафедры, свитки — трактаты техник в сундуках. */
        void library(int a, int b, long h) {
            groundLot(a, b, h);
            if (a == 11 && b < 3) set(base - 1, p.avenue());
            houseShell(a, b, 3, 3, 19, 19, base, 9, true, Job.NONE, h, false);
            if (a <= 3 || a >= 19 || b <= 3 || b >= 19) return;
            if ((b == 7 || b == 11 || b == 15) && a >= 5 && a <= 17 && a != 11) { fill(base, base + 2, Blocks.BOOKSHELF.defaultBlockState()); fill(base + 5, base + 7, Blocks.BOOKSHELF.defaultBlockState()); }
            if (a == 11 && b == 17) set(base, Blocks.LECTERN.defaultBlockState());
            if ((a == 5 || a == 17) && b == 17) chest(base, "chests/library");
            if (a == 11 && b == 5) set(base, ModBlocks.STAR_GLOBE.get().defaultBlockState());
            if (a == 9 && b == 5) spawnTrader(base, 3);
        }

        /** Академия мастеров души: площадка с манекенами, стойки оружия, тренировочный зал. */
        void academy(int a, int b, long h) {
            set(base - 1, ((a + b) % 4 == 0) ? p.plazaAccent() : Blocks.PACKED_MUD.defaultBlockState());
            fill(base, base + 8, Blocks.AIR.defaultBlockState());
            boolean edge = a == 1 || a == 21 || b == 1 || b == 21;
            if (edge && !(b == 1 && a >= 9 && a <= 13)) { set(base, p.lampPost()); if ((a + b) % 4 == 0) { fill(base, base + 2, p.pillar()); set(base + 3, p.lamp()); } }
            if (b >= 4 && b <= 10 && a >= 4 && a <= 18 && a % 3 == 1 && b % 3 == 1) set(base, ModBlocks.TRAINING_DUMMY.get().defaultBlockState());
            if (b == 19 && a >= 3 && a <= 19 && a % 2 == 1) set(base, ModBlocks.WEAPON_RACK.get().defaultBlockState());
            if (b == 15 && (a == 5 || a == 17)) set(base, ModBlocks.WAR_DRUM.get().defaultBlockState());
            if (b == 15 && a == 11) set(base, ModBlocks.SECT_BANNER.get().defaultBlockState());
            if (b == 13 && a == 11) spawnVillager(base);
            if (b == 17 && a == 3) chest(base, "chests/library");
        }

        /** Гильдия охотников на зверей: трофеи, ядра, торговец ядрами и кровью. */
        void hunterGuild(int a, int b, long h) {
            groundLot(a, b, h);
            if (a == 11 && b < 3) set(base - 1, p.avenue());
            houseShell(a, b, 2, 3, 20, 19, base, 7, false, Job.NONE, h, false);
            if (a <= 2 || a >= 20 || b <= 3 || b >= 19) return;
            if (b == 18 && a % 3 == 0) set(base + 2, ModBlocks.CORE_LAMP.get().defaultBlockState());
            if (a == 3 && b % 4 == 0) set(base, ModBlocks.WEAPON_RACK.get().defaultBlockState());
            if (a == 19 && b % 4 == 0) set(base, ModBlocks.BEAST_TRAP.get().defaultBlockState());
            if (a == 11 && b == 9) spawnTrader(base, 1);
            if ((a == 6 || a == 16) && b == 16) chest(base, "chests/hunter_guild");
            if (b == 12 && a >= 7 && a <= 15) set(base, a % 2 == 0 ? Blocks.SPRUCE_SLAB.defaultBlockState() : Blocks.AIR.defaultBlockState());
        }

        /** Чайный дом: низкие столики, подушки, фонтан, торговец снадобьями и угощениями. */
        void teahouse(int a, int b, long h) {
            groundLot(a, b, h);
            if (a == 11 && b < 3) set(base - 1, p.avenue());
            houseShell(a, b, 3, 3, 19, 19, base, 6, false, Job.NONE, h, false);
            if (a <= 3 || a >= 19 || b <= 3 || b >= 19) return;
            if (a % 4 == 2 && b % 4 == 2) set(base, Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.HALF, Half.TOP));
            if (a % 4 == 2 && b % 4 == 3) set(base, ModBlocks.MEDITATION_CUSHION.get().defaultBlockState());
            if (a == 11 && b == 11) set(base, ModBlocks.SPIRIT_FOUNTAIN.get().defaultBlockState());
            if (a == 11 && b == 17) spawnTrader(base, 4);
            if (a == 17 && b == 17) chest(base, "chests/city_house");
            if (a == 5 && b == 17) set(base, ModBlocks.WIND_CHIME.get().defaultBlockState());
        }

        void spawnTrader(int y, int type) {
            var t = com.soulcontinent.registry.ModEntities.TRADER.get().create(level.getLevel());
            if (t == null) return;
            t.moveTo(x + 0.5, y, z + 0.5, level.getRandom().nextFloat() * 360f, 0);
            t.setTraderType(type);
            t.setPersistenceRequired();
            level.addFreshEntityWithPassengers(t);
        }

        void awakeningHall(int a, int b) {
            groundLot(a, b, 1);
            int doorX = 11;
            if (a == doorX && b < 2) set(base - 1, p.avenue());
            houseShell(a, b, 2, 2, 20, 20, base, 8, false, Job.CLERIC, 3, true);
            boolean inside = a > 2 && a < 20 && b > 2 && b < 20;
            if (inside) {
                double d = Math.sqrt((a - 11) * (a - 11) + (b - 12) * (b - 12));
                if (Math.abs(a - 11) <= 1 && b < 10 && get(base).isAir()) set(base, Blocks.PURPLE_CARPET.defaultBlockState());
                if (d < 1) { set(base - 1, Blocks.CHISELED_DEEPSLATE.defaultBlockState()); set(base, ModBlocks.AWAKENING_ALTAR.get().defaultBlockState()); }
                else if (d < 2.5) set(base - 1, ModBlocks.SOUL_STONE.get().defaultBlockState());
                else if (Math.abs(d - 4) < 0.5) set(base - 1, ModBlocks.SOUL_STONE_GLOWING.get().defaultBlockState());
                if ((a == 4 || a == 18) && (b == 4 || b == 18)) fill(base, base + 6, ModBlocks.SOUL_STONE.get().defaultBlockState());
                if ((a == 4 || a == 18) && (b == 4 || b == 18)) set(base + 3, p.glow());
            }
        }

        void manor(int a, int b, long hash) {
            groundLot(a, b, hash);
            // Кольцевая усадьба со двором-садом
            int ox0 = 1, oz0 = 2, ox1 = 21, oz1 = 21, ix0 = 7, iz0 = 8, ix1 = 15, iz1 = 15;
            boolean inOuter = a >= ox0 && a <= ox1 && b >= oz0 && b <= oz1;
            boolean inCourt = a > ix0 && a < ix1 && b > iz0 && b < iz1;
            boolean passage = Math.abs(a - 11) <= 1 && b >= oz0 && b <= iz0;
            if (inCourt) {
                set(base - 1, Blocks.GRASS_BLOCK.defaultBlockState());
                double d = Math.sqrt((a - 11) * (a - 11) + (b - 11.5) * (b - 11.5));
                if (d < 1.2) { fill(base, base + 4, Blocks.CHERRY_LOG.defaultBlockState()); }
                for (int y = 3; y <= 7; y++) if (d < 3.4 - Math.abs(y - 5) * 0.7 && !(d < 1.2 && y <= 4))
                    set(base + y, Blocks.CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
                if (d > 2.5 && ((a * 3 + b) % 5 == 0)) set(base, Blocks.PINK_PETALS.defaultBlockState());
                return;
            }
            if (!inOuter && !(a >= ox0 - 1 && a <= ox1 + 1 && b >= oz0 - 1 && b <= oz1 + 1)) return;
            if (inOuter && !inCourt) {
                set(base - 1, p.floor());
                boolean outerEdge = a == ox0 || a == ox1 || b == oz0 || b == oz1;
                boolean innerEdge = (a == ix0 || a == ix1) && b >= iz0 && b <= iz1 || (b == iz0 || b == iz1) && a >= ix0 && a <= ix1;
                if (passage && !outerEdge) { fill(base, base + 4, Blocks.AIR.defaultBlockState()); set(base + 5, p.floor()); set(base - 1, p.street()); }
                else if (outerEdge || innerEdge) {
                    boolean corner = (a == ox0 || a == ox1) && (b == oz0 || b == oz1) || (a == ix0 || a == ix1) && (b == iz0 || b == iz1);
                    for (int y = 0; y < 6; y++) {
                        BlockState s = corner ? p.pillar() : y == 5 ? p.beam(Direction.Axis.X) : (y == 2 && windowAt(a + b)) ? p.window() : p.houseWall();
                        set(base + y, s);
                    }
                    if (passage) { fill(base, base + 3, Blocks.AIR.defaultBlockState()); }
                } else {
                    fill(base, base + 4, Blocks.AIR.defaultBlockState());
                    set(base + 5, p.floor());
                    if (a == 4 && b == 5) spawnVillager(base);
                    if (a == 18 && b == 18) chest(base, "chests/city_house");
                    if (a == 4 && b == 18) set(base + 4, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
                }
            }
            // Крыша кольца
            int kOut = Math.min(Math.min(a - (ox0 - 1), (ox1 + 1) - a), Math.min(b - (oz0 - 1), (oz1 + 1) - b));
            int din = Math.max(Math.max(ix0 + 1 - a, a - (ix1 - 1)), Math.max(iz0 + 1 - b, b - (iz1 - 1))) - 1;
            if (a > ix0 && a < ix1 && b > iz0 && b < iz1) return;
            int k = Math.min(kOut, Math.max(0, din));
            int ry = base + 6 + k;
            if (k >= 3) set(ry, p.roofRidge());
            else {
                Direction f;
                if (k == kOut) {
                    int kw = a - (ox0 - 1), ke = (ox1 + 1) - a, kn = b - (oz0 - 1);
                    f = k == kw ? Direction.EAST : k == ke ? Direction.WEST : k == kn ? Direction.SOUTH : Direction.NORTH;
                } else {
                    f = inwardDir(a - 11, b - 11, 1, 1).getOpposite();
                }
                set(ry, stair(f));
            }
        }

        /** Пагода: ярусы с выносными карнизами, шпиль. (ox,oz) — смещение от центра пагоды. */
        void pagoda(int ox, int oz, int tiers, int half0, int y0, long hash) {
            int cheb = Math.max(Math.abs(ox), Math.abs(oz));
            if (hash != 99 && cheb <= half0 + 3) set(y0 - 1, p.plaza());
            for (int i = 0; i < tiers; i++) {
                int half = half0 - i * (half0 >= 7 ? 1 : 1);
                if (half < 1) break;
                int ty = y0 + i * 5;
                if (cheb == half) {
                    boolean corner = Math.abs(ox) == half && Math.abs(oz) == half;
                    for (int y = 0; y < 4; y++) {
                        BlockState s = corner ? p.palacePillar() : (y >= 1 && y <= 2 && Math.abs(ox + oz) % 2 == 0) ? p.window() : p.houseWall();
                        set(ty + y, s);
                    }
                    if (i == 0 && oz == -half && Math.abs(ox) <= 0) { set(ty, door(DoubleBlockHalf.LOWER)); set(ty + 1, door(DoubleBlockHalf.UPPER)); }
                } else if (cheb < half) {
                    fill(ty, ty + 3, Blocks.AIR.defaultBlockState());
                    set(ty - 1, p.floor());
                    if (ox == 0 && oz == 0) set(ty + 3, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
                    if (ox == half - 1 && oz == half - 1) {
                        for (int y = 0; y < 5; y++) set(ty + y, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST));
                    }
                }
                // Карниз яруса
                Direction f = inwardDir(ox, oz, 1, 1);
                if (cheb <= half) set(ty + 4, (ox == half - 1 && oz == half - 1) ? Blocks.AIR.defaultBlockState() : p.floor());
                if (cheb == half + 1) set(ty + 4, stair(f));
                if (cheb == half + 2) {
                    boolean corner = Math.abs(ox) == half + 2 && Math.abs(oz) == half + 2;
                    set(ty + (corner ? 4 : 3), corner ? stair(f.getOpposite()) : stair(f));
                }
            }
            int top = y0 + tiers * 5;
            if (cheb == 0) {
                fill(top, top + 2, p.lampPost());
                set(top + 3, p.accent());
                set(top + 4, Blocks.LIGHTNING_ROD.defaultBlockState());
            }
        }

        // ================================================================ сады, фермы

        void groundLot(int a, int b, long hash) {
            set(base - 1, Blocks.GRASS_BLOCK.defaultBlockState());
            if ((a == 0 || a == 22 || b == 22) && ((a + b) & 1) == 0) set(base, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        }

        void grassLot(int a, int b, long hash) {
            set(base - 1, Blocks.GRASS_BLOCK.defaultBlockState());
            long r = CityPlan.hash(x, z, 5) & 31;
            if (r == 0) set(base, Blocks.POPPY.defaultBlockState());
            else if (r == 1) set(base, Blocks.CORNFLOWER.defaultBlockState());
            else if (r < 6) set(base, Blocks.GRASS.defaultBlockState());
        }

        void garden(int a, int b, long hash) {
            set(base - 1, Blocks.GRASS_BLOCK.defaultBlockState());
            double d = Math.sqrt((a - 11) * (a - 11) + (b - 11) * (b - 11));
            if (Math.abs(a - 11) <= 0 || Math.abs(b - 11) <= 0) set(base - 1, p.streetAlt());
            if (d < 3.2) { set(base - 1, Blocks.WATER.defaultBlockState()); set(base - 2, Blocks.CLAY.defaultBlockState()); if (((a + b) % 3) == 0) set(base, Blocks.LILY_PAD.defaultBlockState()); return; }
            if (Math.abs(d - 3.6) < 0.5) { set(base - 1, p.plaza()); return; }
            // Вишни по углам
            for (int[] t : new int[][]{{4, 4}, {18, 4}, {4, 18}, {18, 18}}) {
                double td = Math.sqrt((a - t[0]) * (a - t[0]) + (b - t[1]) * (b - t[1]));
                if (td < 0.6) fill(base, base + 4, Blocks.CHERRY_LOG.defaultBlockState());
                for (int y = 3; y <= 7; y++) if (td < 3.2 - Math.abs(y - 5) * 0.8 && !(td < 0.6 && y <= 4))
                    set(base + y, Blocks.CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
            }
            long r = CityPlan.hash(x, z, 9) & 15;
            if (get(base).isAir() && Math.abs(a - 11) > 0 && Math.abs(b - 11) > 0) {
                if (r == 0) set(base, Blocks.PEONY.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
                else if (r == 1) set(base, Blocks.ALLIUM.defaultBlockState());
                else if (r == 2) set(base, Blocks.LILY_OF_THE_VALLEY.defaultBlockState());
                else if (r < 5) set(base, Blocks.PINK_PETALS.defaultBlockState());
            }
            if (r == 0 && get(base).is(Blocks.PEONY)) set(base + 1, Blocks.PEONY.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
            if (a == 11 && b == 1) { fill(base, base + 2, p.lampPost()); set(base + 3, p.lamp()); }
        }

        void farm(int a, int b, long hash) {
            if (a == 0 || a == 22 || b == 0 || b == 22) {
                set(base - 1, Blocks.GRASS_BLOCK.defaultBlockState());
                set(base, Blocks.OAK_FENCE.defaultBlockState());
                if (a == 11 && b == 0) set(base, Blocks.OAK_FENCE_GATE.defaultBlockState());
                if ((a == 0 || a == 22) && (b == 0 || b == 22)) { set(base, p.pillar()); set(base + 1, Blocks.LANTERN.defaultBlockState()); }
                return;
            }
            if (b % 5 == 0) { set(base - 1, Blocks.WATER.defaultBlockState()); return; }
            set(base - 1, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
            int crop = (int) ((hash >> 13) % 3 + 3) % 3;
            BlockState s = switch (crop) {
                case 0 -> Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
                case 1 -> Blocks.CARROTS.defaultBlockState().setValue(CarrotBlock.AGE, 7);
                default -> Blocks.POTATOES.defaultBlockState().setValue(PotatoBlock.AGE, 7);
            };
            set(base, s);
            if (a == 2 && b == 2) { set(base - 1, Blocks.GRASS_BLOCK.defaultBlockState()); set(base, Blocks.COMPOSTER.defaultBlockState()); spawnVillager(base); }
        }

        void wellLot(int a, int b) {
            set(base - 1, p.plaza());
            int ox = a - 11, oz = b - 11;
            int cheb = Math.max(Math.abs(ox), Math.abs(oz));
            if (cheb <= 1) { set(base - 1, Blocks.WATER.defaultBlockState()); fill(base - 6, base - 2, Blocks.WATER.defaultBlockState()); }
            else if (cheb == 2) {
                set(base, p.cityWall());
                if (Math.abs(ox) == 2 && Math.abs(oz) == 2) { fill(base + 1, base + 3, p.lampPost()); }
            }
            if (cheb <= 2) set(base + 4, p.roofRidge());
            if (cheb == 3 && Math.abs(ox) == Math.abs(oz)) { fill(base, base + 2, p.lampPost()); set(base + 3, p.lamp()); }
        }

        // ================================================================ сундуки и жители

        void chest(int y, String loot) {
            pos.set(x, y, z);
            level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), 2);
            RandomizableContainerBlockEntity.setLootTable(level, level.getRandom(), pos.immutable(), SoulContinent.id(loot));
        }

        void spawnVillager(int y) {
            Villager v = EntityType.VILLAGER.create(level.getLevel());
            if (v == null) return;
            v.moveTo(x + 0.5, y, z + 0.5, level.getRandom().nextFloat() * 360f, 0);
            v.finalizeSpawn(level, level.getCurrentDifficultyAt(new BlockPos(x, y, z)), MobSpawnType.STRUCTURE, null, null);
            v.setPersistenceRequired();
            level.addFreshEntityWithPassengers(v);
        }

        void spawnGolem() {
            IronGolem g = EntityType.IRON_GOLEM.create(level.getLevel());
            if (g == null) return;
            g.moveTo(x + 0.5, base, z + 0.5, 0, 0);
            g.setPersistenceRequired();
            level.addFreshEntityWithPassengers(g);
        }
    }
}
