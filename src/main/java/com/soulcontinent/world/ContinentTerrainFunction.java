package com.soulcontinent.world;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Функция плотности рельефа: высота с карты + фрактальный шум, амплитуда зависит от региона
 * (горы — скалистые пики с нависаниями, равнины — мягкие холмы).
 */
public final class ContinentTerrainFunction implements DensityFunction.SimpleFunction {
    public static final ContinentTerrainFunction INSTANCE = new ContinentTerrainFunction();
    public static final KeyDispatchDataCodec<ContinentTerrainFunction> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));

    private static final SimplexNoise N1 = new SimplexNoise(new LegacyRandomSource(20261129L));
    private static final SimplexNoise N2 = new SimplexNoise(new LegacyRandomSource(777L));
    private static final SimplexNoise N3 = new SimplexNoise(new LegacyRandomSource(31337L));

    private ContinentTerrainFunction() {}

    private static double fractal(SimplexNoise n, double x, double z, int octaves) {
        double v = 0, amp = 1, freq = 1, norm = 0;
        for (int i = 0; i < octaves; i++) {
            v += n.getValue(x * freq, z * freq) * amp;
            norm += amp;
            amp *= 0.5;
            freq *= 2.03;
        }
        return v / norm;
    }

    @Override
    public double compute(FunctionContext ctx) {
        int x = ctx.blockX(), y = ctx.blockY(), z = ctx.blockZ();
        double base = ContinentMap.baseHeight(x, z);
        double amp = ContinentMap.amplitude(x, z);
        double n = fractal(N1, x / 220.0, z / 220.0, 5);
        // Хребты для гор: |шум| перевёрнутый
        double ridge = 1 - Math.abs(fractal(N2, x / 160.0, z / 160.0, 4));
        double mountainness = Math.max(0, (amp - 15) / 40.0);
        double surface = base + n * amp + ridge * ridge * amp * 0.9 * mountainness;
        double cave = N3.getValue(x / 70.0, y / 45.0, z / 70.0) * amp * 0.35;
        // Города: идеально ровная площадка внутри стен и плавный склон снаружи
        for (ContinentLayout.City c : ContinentLayout.cities()) {
            double d = c.dist(x, z);
            double inner = c.radius() + 14, outer = c.radius() + 90;
            if (d < outer) {
                double t = d <= inner ? 0 : (d - inner) / (outer - inner);
                t = t * t * (3 - 2 * t);
                surface = c.baseY() - 0.5 + (surface - c.baseY() + 0.5) * t;
                cave *= t;
                break;
            }
        }
        return (surface - y + cave) / 14.0;
    }

    @Override
    public double minValue() {
        return -64;
    }

    @Override
    public double maxValue() {
        return 64;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }
}
