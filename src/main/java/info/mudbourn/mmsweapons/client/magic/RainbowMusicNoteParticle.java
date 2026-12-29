package info.mudbourn.mmsweapons.client.magic;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

public final class RainbowMusicNoteParticle extends SingleQuadParticle {

    private static final float[][] COLOR_GRADIENT = {
            {
                    0.0F,
                    1.0F,
                    0.357F,
                    0.357F},
            {
                    0.13F,
                    1.0F,
                    0.859F,
                    0.0F},
            {
                    0.31F,
                    0.514F,
                    1.0F,
                    0.0F},
            {
                    0.5F,
                    0.0F,
                    0.976F,
                    1.0F},
            {
                    0.7F,
                    0.0F,
                    0.62F,
                    1.0F},
            {
                    0.84F,
                    0.69F,
                    0.247F,
                    1.0F},
            {
                    1.0F,
                    1.0F,
                    0.357F,
                    0.357F}};

    private static final float[] SIZE_NODES = {
            0.14F,
            0.21F,
            0.13F,
            0.08F,
            0.05F,
            0.04F};

    private RainbowMusicNoteParticle(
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
                velocityX,
                velocityY,
                velocityZ,
                sprite);

        lifetime = 20;

        quadSize = SIZE_NODES[0];

        xd = velocityX;

        yd = velocityY;

        zd = velocityZ;

        friction = 1.0F;

        gravity = 0.0F;

        setColor(
                COLOR_GRADIENT[0][1],
                COLOR_GRADIENT[0][2],
                COLOR_GRADIENT[0][3]);
    }

    @Override
    public void tick() {
        super.tick();

        float progress = Math.min(
                (float) age / lifetime,
                1.0F);

        updateColor(progress);

        updateSize(progress);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    protected int getLightCoords(float tint) {
        return 15728880;
    }

    public static ParticleProvider<SimpleParticleType> factory(SpriteSet sprites) {
        return (type, level, x, y, z, velocityX, velocityY, velocityZ, random) -> new RainbowMusicNoteParticle(
                level,
                x,
                y,
                z,
                velocityX,
                velocityY,
                velocityZ,
                sprites.get(random));
    }

    private void updateColor(float progress) {
        int upper = 1;

        while (upper < COLOR_GRADIENT.length - 1 && progress > COLOR_GRADIENT[upper][0]) {
            upper++;
        }

        float[] from = COLOR_GRADIENT[upper - 1];

        float[] to = COLOR_GRADIENT[upper];

        float local = (progress - from[0]) / (to[0] - from[0]);

        setColor(
                Mth.lerp(
                        local,
                        from[1],
                        to[1]),
                Mth.lerp(
                        local,
                        from[2],
                        to[2]),
                Mth.lerp(
                        local,
                        from[3],
                        to[3]));
    }

    private void updateSize(float progress) {
        float position = progress * (SIZE_NODES.length - 1);

        int lower = Math.min(
                (int) position,
                SIZE_NODES.length - 2);

        quadSize = Mth.lerp(
                position - lower,
                SIZE_NODES[lower],
                SIZE_NODES[lower + 1]);
    }
}
