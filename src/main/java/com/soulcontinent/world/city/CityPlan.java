package com.soulcontinent.world.city;

import com.soulcontinent.world.ContinentLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * План города: сетка кварталов 26×26 (улицы шириной 3 по краям), тип постройки в каждом квартале.
 * План детерминирован, поэтому каждый чанк строит свою часть города независимо.
 */
public final class CityPlan {
    public static final int CELL = 26;
    public static final int STREET = 3;
    public static final int LOT = CELL - STREET; // 23

    public enum Lot {
        NONE, AWAKENING_HALL, HOUSE, HOUSE_TALL, MANOR, SHOP, SMITHY, PAGODA, GARDEN, FARM, WELL, INN, BARRACKS,
        ALCHEMY_HALL, RITUAL_TEMPLE, MARKET, LIBRARY, ACADEMY, HUNTER_GUILD, TEAHOUSE
    }

    private static final Map<Integer, CityPlan> CACHE = new ConcurrentHashMap<>();

    public final ContinentLayout.City city;
    public final CityPalette palette;
    public final double plazaRadius;
    private final Map<Long, Lot> lots = new HashMap<>();

    private CityPlan(ContinentLayout.City city) {
        this.city = city;
        this.palette = CityPalette.of(city.style());
        this.plazaRadius = Math.max(16, city.radius() * 0.24);
        build();
    }

    public static CityPlan of(ContinentLayout.City c) {
        return CACHE.computeIfAbsent(c.index(), k -> new CityPlan(c));
    }

    public static long key(int lx, int lz) {
        return ((long) lx << 32) ^ (lz & 0xffffffffL);
    }

    /** Мин. координата квартала (локальная, относительно центра города). */
    public static int lotMin(int lotIndex) {
        return lotIndex * CELL - 1 + STREET;
    }

    private void build() {
        int r = city.radius();
        int n = r / CELL + 2;
        List<int[]> valid = new ArrayList<>();
        for (int i = -n; i <= n; i++) {
            for (int j = -n; j <= n; j++) {
                int x0 = lotMin(i), z0 = lotMin(j), x1 = x0 + LOT - 1, z1 = z0 + LOT - 1;
                double far = 0, near = Double.MAX_VALUE;
                for (int[] c : new int[][]{{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}}) {
                    double d = Math.sqrt((double) c[0] * c[0] + (double) c[1] * c[1]);
                    far = Math.max(far, d);
                    near = Math.min(near, d);
                }
                // ближайшая точка прямоугольника к центру
                double nx = Math.max(x0, Math.min(0, x1)), nz = Math.max(z0, Math.min(0, z1));
                double nearRect = Math.sqrt(nx * nx + nz * nz);
                if (far < r - 5 && nearRect > plazaRadius + 2) valid.add(new int[]{i, j, (int) Math.sqrt((x0 + 11.0) * (x0 + 11.0) + (z0 + 11.0) * (z0 + 11.0))});
            }
        }
        valid.sort((a, b) -> Integer.compare(a[2], b[2]));
        // У каждого города свой набор главных зданий и свой характер застройки
        Lot[] key = switch (city.style()) {
            case WOOD -> new Lot[]{Lot.AWAKENING_HALL, Lot.ALCHEMY_HALL, Lot.MARKET, Lot.INN, Lot.SMITHY, Lot.RITUAL_TEMPLE, Lot.HUNTER_GUILD};
            case IMPERIAL -> new Lot[]{Lot.AWAKENING_HALL, Lot.ACADEMY, Lot.ALCHEMY_HALL, Lot.MARKET, Lot.RITUAL_TEMPLE, Lot.LIBRARY, Lot.MARKET, Lot.TEAHOUSE, Lot.PAGODA, Lot.SMITHY, Lot.INN, Lot.HUNTER_GUILD};
            case BORDER -> new Lot[]{Lot.AWAKENING_HALL, Lot.BARRACKS, Lot.HUNTER_GUILD, Lot.SMITHY, Lot.ALCHEMY_HALL, Lot.MARKET, Lot.BARRACKS, Lot.INN, Lot.RITUAL_TEMPLE};
            case JADE -> new Lot[]{Lot.AWAKENING_HALL, Lot.LIBRARY, Lot.TEAHOUSE, Lot.ALCHEMY_HALL, Lot.PAGODA, Lot.RITUAL_TEMPLE, Lot.MARKET, Lot.ACADEMY, Lot.TEAHOUSE, Lot.PAGODA, Lot.GARDEN};
            case HOLY -> new Lot[]{Lot.AWAKENING_HALL, Lot.RITUAL_TEMPLE, Lot.ACADEMY, Lot.LIBRARY, Lot.ALCHEMY_HALL, Lot.RITUAL_TEMPLE, Lot.MARKET, Lot.PAGODA, Lot.TEAHOUSE};
            case ASH -> new Lot[]{Lot.AWAKENING_HALL, Lot.HUNTER_GUILD, Lot.SMITHY, Lot.MARKET, Lot.ALCHEMY_HALL, Lot.BARRACKS, Lot.RITUAL_TEMPLE, Lot.HUNTER_GUILD, Lot.INN};
            case PORT -> new Lot[]{Lot.AWAKENING_HALL, Lot.MARKET, Lot.TEAHOUSE, Lot.ALCHEMY_HALL, Lot.MARKET, Lot.INN, Lot.HUNTER_GUILD, Lot.RITUAL_TEMPLE, Lot.LIBRARY};
        };
        int idx = 0;
        for (int[] v : valid) {
            Lot t;
            double ring = v[2] / (double) r;
            long h = hash(city.index(), v[0], v[1]);
            int roll = (int) (Math.abs(h) % 100);
            if (idx < key.length) t = key[idx];
            else switch (city.style()) {
                case WOOD -> t = roll < 45 ? Lot.HOUSE : roll < 70 ? Lot.FARM : roll < 85 ? Lot.GARDEN : roll < 93 ? Lot.WELL : Lot.SHOP;
                case IMPERIAL -> t = ring < 0.6 ? (roll < 30 ? Lot.MANOR : roll < 55 ? Lot.HOUSE_TALL : roll < 68 ? Lot.SHOP : roll < 76 ? Lot.PAGODA : roll < 84 ? Lot.TEAHOUSE : Lot.GARDEN)
                        : (roll < 45 ? Lot.HOUSE : roll < 65 ? Lot.HOUSE_TALL : roll < 78 ? Lot.SHOP : roll < 90 ? Lot.GARDEN : Lot.FARM);
                case BORDER -> t = roll < 25 ? Lot.BARRACKS : roll < 55 ? Lot.HOUSE : roll < 70 ? Lot.SMITHY : roll < 85 ? Lot.FARM : Lot.WELL;
                case JADE -> t = roll < 22 ? Lot.PAGODA : roll < 45 ? Lot.GARDEN : roll < 62 ? Lot.HOUSE_TALL : roll < 75 ? Lot.TEAHOUSE : roll < 88 ? Lot.MANOR : Lot.SHOP;
                case HOLY -> t = roll < 20 ? Lot.PAGODA : roll < 45 ? Lot.HOUSE_TALL : roll < 60 ? Lot.GARDEN : roll < 72 ? Lot.MANOR : roll < 86 ? Lot.HOUSE : Lot.LIBRARY;
                case ASH -> t = roll < 40 ? Lot.HOUSE : roll < 58 ? Lot.SMITHY : roll < 72 ? Lot.BARRACKS : roll < 86 ? Lot.SHOP : Lot.WELL;
                case PORT -> t = roll < 40 ? Lot.HOUSE : roll < 58 ? Lot.SHOP : roll < 72 ? Lot.HOUSE_TALL : roll < 84 ? Lot.MARKET : Lot.WELL;
                default -> t = Lot.HOUSE;
            }
            lots.put(key(v[0], v[1]), t);
            idx++;
        }
    }

    public Lot lot(int i, int j) {
        return lots.getOrDefault(key(i, j), Lot.NONE);
    }

    public static long hash(int a, int b, int c) {
        long h = a * 0x9E3779B97F4A7C15L ^ (b * 0xC2B2AE3D27D4EB4FL) ^ (c * 0x165667B19E3779F9L);
        h ^= (h >>> 31);
        h *= 0xBF58476D1CE4E5B9L;
        return h ^ (h >>> 29);
    }
}
