package com.stylestars;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** Một ngôi sao: bật to lên (pop), xoay nhẹ, trôi chậm rồi nhỏ dần + mờ dần. */
public class StarParticle extends TextureSheetParticle {
    private final float baseSize;
    private final float spin;

    protected StarParticle(ClientLevel level, double x, double y, double z,
                           double vx, double vy, double vz, SpriteSet sprites) {
        super(level, x, y, z);
        this.pickSprite(sprites);               // chọn ngẫu nhiên 1 kiểu sao
        this.lifetime = 24 + this.random.nextInt(26);
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.friction = 0.96F;
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        // đa số sao nhỏ, thỉnh thoảng có sao to
        float r = this.random.nextFloat();
        this.baseSize = 0.05F + r * r * 0.30F;
        this.quadSize = 0.0F;
        this.alpha = 0.0F;
        this.roll = (this.random.nextFloat() - 0.5F) * 1.2F;
        this.oRoll = this.roll;
        this.spin = (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.move(this.xd, this.yd, this.zd);
        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;

        this.oRoll = this.roll;
        this.roll += this.spin;

        float t = (float) this.age / (float) this.lifetime;
        float scale;
        if (t < 0.2F) {                          // bật to lên, hơi "nảy"
            float p = t / 0.2F;
            float c = 1.70158F;
            float q = p - 1.0F;
            scale = 1.0F + (c + 1.0F) * q * q * q + c * q * q;
        } else {                                 // nhỏ dần
            float p = (t - 0.2F) / 0.8F;
            scale = 1.0F - 0.85F * p * p;
        }
        this.quadSize = this.baseSize * Math.max(scale, 0.0F);

        if (t < 0.1F) {
            this.alpha = t / 0.1F;
        } else if (t > 0.6F) {
            this.alpha = (1.0F - t) / 0.4F;
        } else {
            this.alpha = 1.0F;
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0;                         // sáng full, không bị tối theo ánh sáng thế giới
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new StarParticle(level, x, y, z, vx, vy, vz, this.sprites);
        }
    }
}
