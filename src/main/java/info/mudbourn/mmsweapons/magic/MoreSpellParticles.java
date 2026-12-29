package info.mudbourn.mmsweapons.magic;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

import net.spell_engine.api.spell.fx.ParticleGroup;
import net.spell_engine.api.spell.fx.ParticleGroup.Facing;
import net.spell_engine.api.spell.fx.ParticleGroup.Motion;
import net.spell_engine.api.spell.fx.ParticleGroup.Render;
import net.spell_engine.client.util.Color;
import net.spell_engine.fx.SpellEngineParticles.Entry;
import net.spell_engine.fx.SpellEngineParticles.Texture;

public final class MoreSpellParticles {

    private static final List<Entry> ENTRIES = new ArrayList<>();

    public static final SimpleParticleType RAINBOW_MUSIC_NOTE = FabricParticleTypes.simple();

    public static final Entry BIG_SPLASH = add(
            "big_splash",
            4,
            p -> p
                    .render(Render.LIT)
                    .scale(
                            0.15F,
                            0.33F)
                    .drag(0.96F)
                    .collides(true)
                    .playbackSpeed(0.33F));

    public static final Entry BUBBLE = add(
            "bubble",
            6,
            p -> p
                    .render(Render.LIT)
                    .scale(
                            0.15F,
                            0.33F)
                    .drag(0.96F)
                    .collides(true)
                    .playbackSpeed(0.3F));

    public static final Entry BUBBLE_POP = add(
            "bubble_pop",
            5,
            p -> p
                    .render(Render.LIT)
                    .scale(
                            0.15F,
                            0.33F)
                    .drag(0.96F)
                    .collides(true)
                    .playbackSpeed(0.42F));

    public static final Entry SPLASH = add(
            "splash",
            4,
            p -> p
                    .render(Render.LIT)
                    .scale(
                            0.15F,
                            0.33F)
                    .drag(0.96F)
                    .collides(true)
                    .playbackSpeed(0.33F));

    public static final Entry WATER_MIST = add(
            "water_mist",
            10,
            p -> p
                    .glow(false)
                    .scale(
                            0.3F,
                            0.33F)
                    .opacity(0.8F)
                    .drag(0.8F)
                    .collides(true)
                    .playbackSpeed(0.5F));

    public static final Entry WATER_SPLASH = add(
            "water_splash",
            9,
            p -> p
                    .scale(0.8F)
                    .drag(0F)
                    .playbackSpeed(0.75F));

    public static final Entry WATER_HEAL = add(
            "water_heal",
            1,
            20,
            p -> p
                    .render(Render.LIT)
                    .color(Color.from(0x7affff).toRGBA())
                    .colorVariance(0.65F)
                    .scale(
                            0.15F,
                            0.33F)
                    .drag(0.96F)
                    .collides(true));

    public static final Entry WATER_WHIP = add(
            "water_whip",
            7,
            p -> p
                    .facing(Facing.UPRIGHT)
                    .scale(0.7F)
                    .playbackSpeed(1.4F));

    public static final Entry WATER_CIRCLE = add(
            "water_circle",
            7,
            p -> p
                    .facing(Facing.GROUND)
                    .glow(false)
                    .drag(0F)
                    .scale(
                            0.87F,
                            0.39F)
                    .playbackSpeed(0.46F)
                    .lifetimeVariance(0.76F));

    public static final Entry STONE_EXPLOSION = add(
            "stone_explosion",
            5,
            p -> p
                    .scale(0.8F)
                    .drag(0F)
                    .playbackSpeed(0.42F));

    public static final Entry STONE_PARTICLE = add(
            "stone_particle",
            3,
            p -> p
                    .render(Render.LIT)
                    .color(Color.HOLY.toRGBA())
                    .colorVariance(0.65F)
                    .scale(
                            0.15F,
                            0.33F)
                    .drag(0.96F)
                    .collides(true)
                    .playbackSpeed(0.15F));

    public static final Entry WIND_VACUUM = add(
            "wind_vacuum",
            8,
            p -> p
                    .scale(0.8F)
                    .drag(0F)
                    .playbackSpeed(0.67F));

    public static final Entry SMALL_GUST = add(
            "small_gust",
            7,
            p -> p
                    .render(Render.LIT)
                    .scale(
                            0.15F,
                            0.33F)
                    .drag(0.96F)
                    .collides(true)
                    .playbackSpeed(0.58F));

    public static final Entry RAGE_PAR = add(
            "rage_particle",
            1,
            14,
            p -> p
                    .motion(Motion.BURST)
                    .render(Render.OPAQUE)
                    .glow(false)
                    .scale(
                            0.1125F,
                            0.33F)
                    .color(Color.from(0xE6E6E6).toRGBA())
                    .colorVariance(0.33F)
                    .lifetimeVariance(0.43F));

    public static final Entry MUSIC_NOTE = add(
            "music_note",
            8,
            p -> {
            });

    public static final Entry STAR = add(
            "star",
            1,
            65,
            p -> {
            });

    public static final Entry FREEZING_SNOWFLAKE = add(
            "freezing_snowflake",
            1,
            20,
            p -> p
                    .motion(Motion.DRIFT)
                    .scale(
                            0.15F,
                            0.33F)
                    .color(Color.from(0xccffff).toRGBA())
                    .opacity(0.75F)
                    .collides(true)
                    .gravity(0.2475F));

    public static final Entry GUST = add(
            "gust",
            12,
            p -> p
                    .render(Render.LIT)
                    .scale(
                            0.4F,
                            0.33F)
                    .drag(0.96F)
                    .collides(true)
                    .playbackSpeed(0.6F));

    public static final Entry DRAGON_CLAW = add(
            "dragon_claw",
            7,
            p -> p
                    .render(Render.LIT)
                    .scale(1.3F)
                    .drag(0F)
                    .playbackSpeed(0.44F));

    private MoreSpellParticles() {
    }

    public static List<Entry> entries() {
        return ENTRIES;
    }

    public static void register() {
        Registry.register(
                BuiltInRegistries.PARTICLE_TYPE,
                Magic.id("rainbow_music_note"),
                RAINBOW_MUSIC_NOTE);

        for (Entry entry : ENTRIES) {
            Registry.register(
                    BuiltInRegistries.PARTICLE_TYPE,
                    entry.id(),
                    entry.type());
        }
    }

    private static Entry add(
            String name,
            int frames,
            Consumer<ParticleGroup.Appearance> defaults) {
        Entry entry = new Entry(
                Magic.id(name),
                new Texture(
                        Magic.id(name),
                        frames))
                .defaults(defaults);

        ENTRIES.add(entry);

        return entry;
    }

    private static Entry add(
            String name,
            int frames,
            int lifetime,
            Consumer<ParticleGroup.Appearance> defaults) {
        Entry entry = add(
                name,
                frames,
                defaults);

        entry.lifetime(lifetime);

        return entry;
    }
}
