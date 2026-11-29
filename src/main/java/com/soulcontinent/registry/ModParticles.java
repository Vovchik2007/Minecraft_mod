package com.soulcontinent.registry;

import com.mojang.serialization.Codec;
import com.soulcontinent.SoulContinent;
import com.soulcontinent.particle.SoulParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, SoulContinent.MODID);

    public static final RegistryObject<ParticleType<SoulParticleOptions>> SOUL_FLARE = PARTICLES.register("soul_flare", SoulParticleOptions::createType);
    public static final RegistryObject<ParticleType<SoulParticleOptions>> SOUL_RUNE = PARTICLES.register("soul_rune", SoulParticleOptions::createType);
}
