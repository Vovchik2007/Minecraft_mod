package com.soulcontinent.world;

import com.soulcontinent.SoulContinent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

/**
 * Карта Континента Душ. Источник — data/soulcontinent/continent/map.png:
 * R = регион (биом), G = высота поверхности (y), B = ярус зверей духа (0..4, ×50).
 * 1 пиксель = {@link #SCALE} блоков; пиксель {@link ContinentMapMeta#ORIGIN_X},{@link ContinentMapMeta#ORIGIN_Z} = блок (0, 0).
 */
public final class ContinentMap {
    private ContinentMap() {}

    public static final int SCALE = 32;

    /** Порядок совпадает с R-каналом карты и с tools/gen_world.py. */
    public static final String[] REGIONS = {
            "abyssal_sea", "eastern_sea", "coast", "river",
            "imperial_plains", "eastern_plains", "sunset_woods",
            "starbeast_forest_outer", "starbeast_forest_inner", "starbeast_forest_core", "life_lake",
            "thunder_peaks", "frozen_north", "ash_valley", "holy_plateau", "poison_marsh",
            "sea_temple_isle", "golden_sands", "jade_hills", "soul_city",
            "sunset_depths", "mist_forest", "mist_depths", "scarlet_forest", "scarlet_depths"
    };
    public static final int ABYSS = 0, SEA = 1, COAST = 2, RIVER = 3, LIFE_LAKE = 10, PEAKS = 11, FROZEN = 12, MARSH = 15, ISLE = 16, CITY = 19;

    /** Амплитуда рельефа по регионам (в блоках). */
    static final double[] AMPLITUDE = {
            8, 6, 2, 1.5,
            5, 7, 9,
            11, 14, 18, 2,
            55, 22, 16, 6, 3,
            10, 9, 20, 0.5,
            12, 16, 20, 9, 11
    };

    public static int width = 1, height = 1;
    private static byte[] region = new byte[1];
    private static float[] heightGrid = new float[1];
    private static float[] ampGrid = new float[1];
    private static byte[] tier = new byte[1];
    private static volatile boolean loaded;

    /** Точка прибытия: деревня в Империи Тяньлань, к востоку от Закатного леса (= пиксель ORIGIN карты). */
    public static final BlockPos START = new BlockPos(16, 80, 16);

    private static final SimplexNoise WARP_A = new SimplexNoise(new LegacyRandomSource(9137L));
    private static final SimplexNoise WARP_B = new SimplexNoise(new LegacyRandomSource(4421L));

    public static void ensureLoaded() {
        if (!loaded) load();
    }

    private static synchronized void load() {
        if (loaded) return;
        try (InputStream in = ContinentMap.class.getResourceAsStream("/data/soulcontinent/continent/map.png")) {
            if (in == null) throw new IllegalStateException("map.png not found");
            BufferedImage img = ImageIO.read(in);
            width = img.getWidth();
            height = img.getHeight();
            region = new byte[width * height];
            heightGrid = new float[width * height];
            ampGrid = new float[width * height];
            tier = new byte[width * height];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int rgb = img.getRGB(x, y);
                    int i = y * width + x;
                    int r = (rgb >> 16) & 255;
                    region[i] = (byte) Math.min(r, REGIONS.length - 1);
                    heightGrid[i] = (rgb >> 8) & 255;
                    tier[i] = (byte) (rgb & 255);
                }
            }
            // Сглаженная амплитуда (чтобы горы плавно переходили в равнины)
            float[] raw = new float[width * height];
            for (int i = 0; i < raw.length; i++) raw[i] = (float) AMPLITUDE[region[i] & 255];
            ampGrid = blur(blur(raw));
            SoulContinent.LOGGER.info("Soul Continent map loaded: {}x{} px ({}x{} blocks)", width, height, width * SCALE, height * SCALE);
        } catch (Exception e) {
            SoulContinent.LOGGER.error("Failed to load continent map", e);
            width = height = 1;
            region = new byte[]{4};
            heightGrid = new float[]{70};
            ampGrid = new float[]{5};
            tier = new byte[]{0};
        }
        loaded = true;
    }

    private static float[] blur(float[] src) {
        float[] dst = new float[src.length];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float s = 0;
                int n = 0;
                for (int dy = -2; dy <= 2; dy++) for (int dx = -2; dx <= 2; dx++) {
                    int xx = Math.max(0, Math.min(width - 1, x + dx)), yy = Math.max(0, Math.min(height - 1, y + dy));
                    s += src[yy * width + xx];
                    n++;
                }
                dst[y * width + x] = s / n;
            }
        }
        return dst;
    }

    // -------------------------------------------------------------- выборка

    private static double gx(double blockX) { return blockX / SCALE + ContinentMapMeta.ORIGIN_X; }
    private static double gz(double blockZ) { return blockZ / SCALE + ContinentMapMeta.ORIGIN_Z; }

    private static float sample(float[] grid, double fx, double fz, float outside) {
        int x0 = (int) Math.floor(fx), z0 = (int) Math.floor(fz);
        double tx = fx - x0, tz = fz - z0;
        float a = at(grid, x0, z0, outside), b = at(grid, x0 + 1, z0, outside);
        float c = at(grid, x0, z0 + 1, outside), d = at(grid, x0 + 1, z0 + 1, outside);
        // smoothstep для мягких склонов
        tx = tx * tx * (3 - 2 * tx);
        tz = tz * tz * (3 - 2 * tz);
        return (float) ((a * (1 - tx) + b * tx) * (1 - tz) + (c * (1 - tx) + d * tx) * tz);
    }

    private static float at(float[] grid, int x, int z, float outside) {
        if (x < 0 || z < 0 || x >= width || z >= height) return outside;
        return grid[z * width + x];
    }

    public static double baseHeight(double x, double z) {
        ensureLoaded();
        return sample(heightGrid, gx(x) - 0.5, gz(z) - 0.5, 28f);
    }

    public static double amplitude(double x, double z) {
        ensureLoaded();
        return sample(ampGrid, gx(x) - 0.5, gz(z) - 0.5, 8f);
    }

    /** Регион с «рваными» природными границами (смещение координат шумом). */
    public static int regionAt(int x, int z) {
        ensureLoaded();
        double wx = x + WARP_A.getValue(x / 140.0, z / 140.0) * 48 + WARP_B.getValue(x / 40.0, z / 40.0) * 10;
        double wz = z + WARP_A.getValue(z / 140.0 + 31.7, x / 140.0 - 12.3) * 48 + WARP_B.getValue(z / 40.0 + 5.1, x / 40.0) * 10;
        int px = (int) Math.floor(gx(wx)), pz = (int) Math.floor(gz(wz));
        if (px < 0 || pz < 0 || px >= width || pz >= height) return ABYSS;
        return region[pz * width + px] & 255;
    }

    /** Базовый log10 возраста зверей вне лесов (B-канал карты / 40). */
    public static double baseLogAge(int x, int z) {
        ensureLoaded();
        int px = (int) Math.floor(gx(x)), pz = (int) Math.floor(gz(z));
        if (px < 0 || pz < 0 || px >= width || pz >= height) return 1.2;
        return (tier[pz * width + px] & 255) / 40.0;
    }

    public static boolean isContinent(ServerLevel level) {
        return level.getChunkSource().getGenerator().getBiomeSource() instanceof ContinentBiomeSource;
    }

    /** Ярус зверей духа (0..4) для точки. Вне Континента — по расстоянию от спавна. */
    public static int beastTierAt(ServerLevel level, int x, int z) {
        if (level == null) return 0;
        if (isContinent(level)) return ContinentLayout.tier(x, z);
        BlockPos spawn = level.getSharedSpawnPos();
        double d = Math.sqrt(spawn.distSqr(new BlockPos(x, spawn.getY(), z)));
        return d < 800 ? 0 : d < 2500 ? 1 : d < 6000 ? 2 : 3;
    }

    /** Возраст нового зверя духа в точке. */
    public static int rollBeastAge(ServerLevel level, int x, int z, net.minecraft.util.RandomSource rnd) {
        if (level != null && isContinent(level)) return ContinentLayout.rollAge(x, z, rnd);
        int t = beastTierAt(level, x, z);
        double l = 1.2 + t * 0.9 + rnd.nextGaussian() * 0.3;
        return (int) Math.round(Math.pow(10, Math.max(1.0, Math.min(l, 5.2))));
    }
}
