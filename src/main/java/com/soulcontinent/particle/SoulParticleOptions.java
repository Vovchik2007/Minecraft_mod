package com.soulcontinent.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.soulcontinent.registry.ModParticles;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

/**
 * Цветная светящаяся частица души. kind: 0 = искра, 1 = руна.
 */
public record SoulParticleOptions(ParticleType<SoulParticleOptions> type, float r, float g, float b, float scale, int life) implements ParticleOptions {

    public static SoulParticleOptions flare(int rgb, float scale, int life) {
        return new SoulParticleOptions(ModParticles.SOUL_FLARE.get(), ((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f, scale, life);
    }

    public static SoulParticleOptions rune(int rgb, float scale, int life) {
        return new SoulParticleOptions(ModParticles.SOUL_RUNE.get(), ((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f, scale, life);
    }

    @Override
    public ParticleType<?> getType() {
        return type;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        buf.writeFloat(r);
        buf.writeFloat(g);
        buf.writeFloat(b);
        buf.writeFloat(scale);
        buf.writeVarInt(life);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.2f %d", ForgeRegistries.PARTICLE_TYPES.getKey(type), r, g, b, scale, life);
    }

    @SuppressWarnings("deprecation")
    public static final ParticleOptions.Deserializer<SoulParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        @Override
        public SoulParticleOptions fromCommand(ParticleType<SoulParticleOptions> type, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float r = reader.readFloat();
            reader.expect(' ');
            float g = reader.readFloat();
            reader.expect(' ');
            float b = reader.readFloat();
            reader.expect(' ');
            float s = reader.readFloat();
            reader.expect(' ');
            int l = reader.readInt();
            return new SoulParticleOptions(type, r, g, b, s, l);
        }

        @Override
        public SoulParticleOptions fromNetwork(ParticleType<SoulParticleOptions> type, FriendlyByteBuf buf) {
            return new SoulParticleOptions(type, buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readVarInt());
        }
    };

    @SuppressWarnings("deprecation")
    public static ParticleType<SoulParticleOptions> createType() {
        return new ParticleType<SoulParticleOptions>(true, DESERIALIZER) {
            private Codec<SoulParticleOptions> codec;

            @Override
            public Codec<SoulParticleOptions> codec() {
                if (codec == null) {
                    final ParticleType<SoulParticleOptions> self = this;
                    codec = RecordCodecBuilder.create(i -> i.group(
                            Codec.FLOAT.fieldOf("r").forGetter(SoulParticleOptions::r),
                            Codec.FLOAT.fieldOf("g").forGetter(SoulParticleOptions::g),
                            Codec.FLOAT.fieldOf("b").forGetter(SoulParticleOptions::b),
                            Codec.FLOAT.fieldOf("scale").forGetter(SoulParticleOptions::scale),
                            Codec.INT.fieldOf("life").forGetter(SoulParticleOptions::life)
                    ).apply(i, (r, g, b, s, l) -> new SoulParticleOptions(self, r, g, b, s, l)));
                }
                return codec;
            }
        };
    }
}
