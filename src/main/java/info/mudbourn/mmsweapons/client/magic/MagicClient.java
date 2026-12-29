package info.mudbourn.mmsweapons.client.magic;

import info.mudbourn.mmsweapons.magic.MagicEntities;
import info.mudbourn.mmsweapons.magic.MoreSpellParticles;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

import net.spell_engine.client.particle.SpellParticle;
import net.spell_engine.fx.SpellEngineParticles;

public final class MagicClient {

    private MagicClient() {
    }

    public static void register() {
        EntityRendererRegistry.register(
                MagicEntities.FRIENDLY_LIGHTNING,
                MagicLightningRenderer::new);

        ParticleProviderRegistry.getInstance().register(
                MoreSpellParticles.RAINBOW_MUSIC_NOTE,
                RainbowMusicNoteParticle::factory);

        for (SpellEngineParticles.Entry entry : MoreSpellParticles.entries()) {
            registerParticle(entry);
        }
    }

    private static void registerParticle(SpellEngineParticles.Entry entry) {
        if (entry == MoreSpellParticles.MUSIC_NOTE) {
            ParticleProviderRegistry.getInstance().register(
                    entry.type(),
                    sprites -> MusicNoteParticle.factory(
                            sprites,
                            entry));
        } else if (entry == MoreSpellParticles.STAR) {
            ParticleProviderRegistry.getInstance().register(
                    entry.type(),
                    sprites -> StarParticle.factory(
                            sprites,
                            entry));
        } else {
            ParticleProviderRegistry.getInstance().register(
                    entry.type(),
                    sprites -> new SpellParticle.Factory(
                            sprites,
                            entry));
        }
    }
}
