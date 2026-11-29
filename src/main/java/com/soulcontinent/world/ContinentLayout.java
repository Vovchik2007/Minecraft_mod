package com.soulcontinent.world;

import net.minecraft.util.RandomSource;

/**
 * Города и леса зверей духа Континента Душ. Чем ближе к центру леса — тем древнее звери:
 * log10(возраст) растёт от ~1 (10 лет) на кромке до {@link Forest#logMaxAge} в самом сердце.
 */
public final class ContinentLayout {
    private ContinentLayout() {}

    public enum Style { WOOD, IMPERIAL, BORDER, JADE, HOLY, ASH, PORT }

    public record City(int index, String key, int cx, int cz, int radius, Style style, int baseY) {
        public double dist(double x, double z) {
            double dx = x - cx, dz = z - cz;
            return Math.sqrt(dx * dx + dz * dz);
        }
    }

    public record Forest(String key, int cx, int cz, int radius, double logMaxAge, String flavor) {
        /** 0 на кромке леса, 1 в центре; отрицательное — вне леса. */
        public double depth(double x, double z) {
            double dx = x - cx, dz = z - cz;
            return 1.0 - Math.sqrt(dx * dx + dz * dz) / radius;
        }
    }

    public static City[] cities() {
        return ContinentLayoutData.CITIES;
    }

    public static Forest[] forests() {
        return ContinentLayoutData.FORESTS;
    }

    /** Город, в чьих стенах (плюс запас margin) находится точка, иначе null. */
    public static City cityAt(double x, double z, double margin) {
        for (City c : ContinentLayoutData.CITIES) {
            if (c.dist(x, z) <= c.radius() + margin) return c;
        }
        return null;
    }

    public static Forest forestAt(double x, double z) {
        Forest best = null;
        double bestT = 0;
        for (Forest f : ContinentLayoutData.FORESTS) {
            double t = f.depth(x, z);
            if (t > bestT) {
                bestT = t;
                best = f;
            }
        }
        return best;
    }

    public static double forestDepth(double x, double z) {
        Forest f = forestAt(x, z);
        return f == null ? 0 : f.depth(x, z);
    }

    /** Средний log10 возраста зверей в точке (без случайности). */
    public static double meanLogAge(int x, int z) {
        Forest f = forestAt(x, z);
        if (f != null) {
            double t = Math.max(0, f.depth(x, z));
            // Кривая: на кромке медленно, к центру — резкий рост, как в аниме
            return 1.0 + Math.pow(t, 1.35) * (f.logMaxAge() - 1.0);
        }
        return ContinentMap.baseLogAge(x, z);
    }

    /** Случайный возраст зверя в точке. */
    public static int rollAge(int x, int z, RandomSource rnd) {
        double mean = meanLogAge(x, z);
        double l = mean + rnd.nextGaussian() * 0.22;
        // Редкие «древние» звери чуть глубже нормы
        if (rnd.nextInt(40) == 0) l += 0.5;
        l = Math.max(1.0, Math.min(l, 5.7));
        return (int) Math.round(Math.pow(10, l));
    }

    /** Ярус 0..4 (для скорости медитации и прочих бонусов). */
    public static int tier(int x, int z) {
        double l = meanLogAge(x, z);
        return (int) Math.max(0, Math.min(4, Math.floor(l - 1.0)));
    }
}
