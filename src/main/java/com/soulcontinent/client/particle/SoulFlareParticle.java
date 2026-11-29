package com.soulcontinent.client.particle;

import com.soulcontinent.particle.SoulParticleOptions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.util.Mth;

/** Светящаяся частица энергии души: цвет задаётся опциями, всегда полностью освещена, плавно гаснет. */
public class SoulFlareParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final float baseSize;

    protected SoulFlareParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz,
                                SoulParticleOptions opt, SpriteSet sprites) {
        super(level, x, y, z, dx, dy, dz);
        this.sprites = sprites;
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.rCol = opt.r();
        this.gCol = opt.g();
        this.bCol = opt.b();
        this.lifetime = Math.max(4, opt.life() + random.nextInt(Math.max(1, opt.life() / 3)));
        this.baseSize = opt.scale() * (0.8f + random.nextFloat() * 0.4f);
        this.quadSize = baseSize;
        this.friction = 0.9f;
        this.gravity = -0.002f;
        this.hasPhysics = false;
        this.roll = random.nextFloat() * Mth.TWO_PI;
        this.oRoll = roll;
        setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        setSpriteFromAge(sprites);
        float life = (float) age / lifetime;
        this.alpha = 1f - life * life;
        this.quadSize = baseSize * (1f - life * 0.5f);
        this.oRoll = roll;
        this.roll += 0.05f;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partial) {
        return 0xF000F0;
    }

    public static class Provider implements ParticleProvider<SoulParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SoulParticleOptions opt, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new SoulFlareParticle(level, x, y, z, dx, dy, dz, opt, sprites);
        }
    }
}
