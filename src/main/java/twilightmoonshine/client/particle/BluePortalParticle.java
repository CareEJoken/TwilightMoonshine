package twilightmoonshine.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.PortalParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

public class BluePortalParticle extends PortalParticle {
    protected BluePortalParticle(
        ClientLevel level,
        double x,
        double y,
        double z,
        double xd,
        double yd,
        double zd
    ) {
        super(level, x, y, z, xd, yd, zd);
        float brightness = this.random.nextFloat() * 0.6F + 0.4F;
        this.rCol = brightness * 0.25F;
        this.gCol = brightness * 0.68F;
        this.bCol = brightness;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(SpriteSet sprite) {
            this.sprite = sprite;
        }

        @Override
        public Particle createParticle(
            SimpleParticleType type,
            ClientLevel level,
            double x,
            double y,
            double z,
            double xd,
            double yd,
            double zd
        ) {
            BluePortalParticle particle = new BluePortalParticle(level, x, y, z, xd, yd, zd);
            particle.pickSprite(this.sprite);
            return particle;
        }
    }
}
