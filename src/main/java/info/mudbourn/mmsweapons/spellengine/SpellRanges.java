package info.mudbourn.mmsweapons.spellengine;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.spell_engine.api.spell.Spell;

import java.util.Map;

public final class SpellRanges {

    private static final ResourceKey<Registry<Object>> SPELLS =
        ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("spell"));

    private static final Map<String, Float> RANGES = Map.ofEntries(
        Map.entry("wizards:fire_storm", 6.0F),
        Map.entry("paladins:immolation", 4.0F),
        Map.entry("elemental_wizards_rpg:terra_stone_throw", 48.0F),
        Map.entry("elemental_wizards_rpg:terra_stone_spear", 64.0F),
        Map.entry("elemental_wizards_rpg:aqua_waterball", 48.0F),
        Map.entry("elemental_wizards_rpg:wind_air_cutter", 32.0F),
        Map.entry("bards_rpg:canticle_of_the_tides", 8.0F),
        Map.entry("bards_rpg:discordant_note", 8.0F),
        Map.entry("bards_rpg:hymn_of_the_golden_light", 8.0F),
        Map.entry("bards_rpg:natures_minne", 8.0F),
        Map.entry("bards_rpg:secret_sonata", 8.0F),
        Map.entry("bards_rpg:song_of_celerity", 8.0F),
        Map.entry("bards_rpg:song_of_the_turning_sky", 8.0F),
        Map.entry("bards_rpg:tale_of_the_dragonslayer", 8.0F),
        Map.entry("bards_rpg:troubadours_minuet", 8.0F),
        Map.entry("bards_rpg:wanderers_minuet", 8.0F),
        Map.entry("bards_rpg:encore", 6.0F),
        Map.entry("bards_rpg:wardens_paean", 16.0F),
        Map.entry("bards_rpg:magical_ballad", 32.0F)
    );

    private SpellRanges() {
    }

    public static void apply(ResourceKey<?> key, Object value) {
        if (!key.isFor(SPELLS) || !(value instanceof Spell spell)) {
            return;
        }
        Float range = RANGES.get(key.identifier().toString());
        if (range != null) {
            spell.range = range;
        }
    }
}
