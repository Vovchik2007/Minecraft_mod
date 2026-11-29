package com.soulcontinent.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.soulcontinent.SoulContinent;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/** Источник биомов по нарисованной карте континента. */
public class ContinentBiomeSource extends BiomeSource {
    public static final Codec<ContinentBiomeSource> CODEC = RecordCodecBuilder.create(i -> i.group(
            RegistryOps.retrieveGetter(Registries.BIOME)
    ).apply(i, i.stable(ContinentBiomeSource::new)));

    private final List<Holder<Biome>> biomes;

    public ContinentBiomeSource(HolderGetter<Biome> getter) {
        this.biomes = Arrays.stream(ContinentMap.REGIONS)
                .map(name -> (Holder<Biome>) getter.getOrThrow(ResourceKey.create(Registries.BIOME, SoulContinent.id(name))))
                .toList();
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return biomes.stream();
    }

    @Override
    public Holder<Biome> getNoiseBiome(int qx, int qy, int qz, Climate.Sampler sampler) {
        int x = qx << 2, z = qz << 2;
        if (ContinentLayout.cityAt(x, z, 20) != null) return biomes.get(ContinentMap.CITY);
        int r = ContinentMap.regionAt(x, z);
        if (r == ContinentMap.CITY) r = 4;
        double h = ContinentMap.baseHeight(x, z);
        // Низины всегда вода, прибрежные полосы — побережье
        if (r != ContinentMap.LIFE_LAKE && r != ContinentMap.RIVER && r != 15) {
            if (h < 40) r = ContinentMap.ABYSS;
            else if (h < 59) r = ContinentMap.SEA;
            else if (h < 65.5 && r != ContinentMap.PEAKS && r != 12 && r != ContinentMap.ISLE) r = ContinentMap.COAST;
        }
        return biomes.get(r);
    }
}
