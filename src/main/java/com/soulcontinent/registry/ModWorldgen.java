package com.soulcontinent.registry;

import com.mojang.serialization.Codec;
import com.soulcontinent.SoulContinent;
import com.soulcontinent.world.AwakeningShrineFeature;
import com.soulcontinent.world.ContinentBiomeSource;
import com.soulcontinent.world.ContinentTerrainFunction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModWorldgen {
    public static final DeferredRegister<Codec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, SoulContinent.MODID);
    public static final DeferredRegister<Codec<? extends DensityFunction>> DENSITY_FUNCTIONS =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, SoulContinent.MODID);
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, SoulContinent.MODID);

    public static final RegistryObject<Codec<? extends BiomeSource>> CONTINENT_SOURCE =
            BIOME_SOURCES.register("continent", () -> ContinentBiomeSource.CODEC);
    public static final RegistryObject<Codec<? extends DensityFunction>> TERRAIN =
            DENSITY_FUNCTIONS.register("terrain", () -> ContinentTerrainFunction.CODEC.codec());

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> AWAKENING_SHRINE =
            FEATURES.register("awakening_shrine", () -> new AwakeningShrineFeature(NoneFeatureConfiguration.CODEC, false));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TEMPLE_RUIN =
            FEATURES.register("temple_ruin", () -> new AwakeningShrineFeature(NoneFeatureConfiguration.CODEC, true));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> CITY =
            FEATURES.register("city", () -> new com.soulcontinent.world.city.CityFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TREE_AZURE = tree("spirit_tree_azure", ModBlocks.SPIRIT_LEAVES_AZURE, false);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TREE_VIOLET = tree("spirit_tree_violet", ModBlocks.SPIRIT_LEAVES_VIOLET, false);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TREE_GOLD = tree("spirit_tree_gold", ModBlocks.SPIRIT_LEAVES_GOLD, false);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TREE_CRIMSON = tree("spirit_tree_crimson", ModBlocks.SPIRIT_LEAVES_CRIMSON, false);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TREE_GIANT = tree("spirit_tree_giant", ModBlocks.SPIRIT_LEAVES_VIOLET, true);

    private static RegistryObject<Feature<NoneFeatureConfiguration>> tree(String name, RegistryObject<net.minecraft.world.level.block.Block> leaves, boolean giant) {
        return FEATURES.register(name, () -> new com.soulcontinent.world.SpiritTreeFeature(NoneFeatureConfiguration.CODEC,
                () -> ModBlocks.SPIRIT_LOG.get().defaultBlockState(), () -> leaves.get().defaultBlockState(), giant));
    }
}
