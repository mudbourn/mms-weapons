package info.mudbourn.mmsweapons.client.magic;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import net.spell_engine.client.particle.SpellParticle;
import net.spell_engine.client.util.Color;
import net.spell_engine.fx.ParticleGroupType;
import net.spell_engine.fx.SpellEngineParticles;

public final class StarParticle extends SingleQuadParticle {

    private StarParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ,
            TextureAtlasSprite sprite) {
        super(
                level,
                x,
                y,
                z,
                sprite);

        scale(1.0F);

        setSize(
                0.2F,
                0.2F);

        lifetime = random.nextInt(30) + 50;

        xd = velocityX * 0.05 + (random.nextFloat() - 0.5) * 0.012;

        yd = 0.012F + random.nextFloat() * 0.008F;

        zd = velocityZ * 0.05 + (random.nextFloat() - 0.5) * 0.012;

        gravity = 0.0F;
    }

    @Override
    public void tick() {
        xo = x;

        yo = y;

        zo = z;

        if (age++ >= lifetime || alpha <= 0.0F) {
            remove();

            return;
        }

        xd *= 0.97;

        zd *= 0.97;

        move(
                xd,
                yd,
                zd);

        if (age >= lifetime - 20 && alpha > 0.01F) {
            alpha -= 0.05F;
        }
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public static ParticleProvider<ParticleGroupType> factory(
            SpriteSet sprites,
            SpellEngineParticles.Entry entry) {
        return (type, level, x, y, z, velocityX, velocityY, velocityZ, random) -> {
            StarParticle particle = new StarParticle(
                    level,
                    x,
                    y,
                    z,
                    velocityX,
                    velocityY,
                    velocityZ,
                    sprites.get(random));

            var appearance = SpellParticle.Factory.resolve(
                    entry,
                    type.payload());

            if (appearance.color >= 0) {
                Color color = Color.fromRGBA(appearance.color);

                particle.setColor(
                        color.red(),
                        color.green(),
                        color.blue());

                particle.alpha *= color.alpha();
            }

            particle.alpha *= appearance.opacity;

            particle.quadSize *= appearance.scale;

            return particle;
        };
    }
}
