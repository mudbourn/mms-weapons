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

public final class MusicNoteParticle extends SingleQuadParticle {

    private MusicNoteParticle(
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

        scale(1.25F);

        setSize(
                0.25F,
                0.25F);

        lifetime = random.nextInt(20) + 40;

        xd = velocityX * 0.1 + (random.nextFloat() - 0.5) * 0.02;

        yd = 0.06F + random.nextFloat() * 0.02F;

        zd = velocityZ * 0.1 + (random.nextFloat() - 0.5) * 0.02;

        gravity = 0.002F;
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

        yd -= gravity;

        xd += (random.nextFloat() - 0.5) * 0.001;

        zd += (random.nextFloat() - 0.5) * 0.001;

        xd *= 0.98;

        zd *= 0.98;

        move(
                xd,
                yd,
                zd);

        if (age >= lifetime - 15 && alpha > 0.01F) {
            alpha -= 0.06F;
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
            MusicNoteParticle particle = new MusicNoteParticle(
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
