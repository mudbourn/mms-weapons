package info.mudbourn.mmsweapons.magic;

import java.util.List;

import net.minecraft.resources.Identifier;

import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.weakness.ScopedWeakness;

public final class SchoolWeaknesses {

    private SchoolWeaknesses() {
    }

    public static List<ScopedWeakness> of(Identifier school) {
        if (MoreSpellSchools.WATER.id.equals(school)) {
            return List.of(
                    critical(
                            "weak_to_water",
                            1.0F),
                    resisted(
                            "resistant_to_water",
                            -0.3F));
        }

        if (MoreSpellSchools.EARTH.id.equals(school)) {
            return List.of(critical(
                    "weak_to_earth",
                    0.3F));
        }

        return List.of();
    }

    private static ScopedWeakness critical(
            String tag,
            float bonus) {
        Spell.Impact.TargetModifier modifier = modifier(tag);

        modifier.modifier.critical_chance_bonus = bonus;

        return new ScopedWeakness(
                Spell.Impact.Action.Type.DAMAGE,
                modifier);
    }

    private static ScopedWeakness resisted(
            String tag,
            float multiplier) {
        Spell.Impact.TargetModifier modifier = modifier(tag);

        modifier.modifier.power_multiplier = multiplier;

        return new ScopedWeakness(
                Spell.Impact.Action.Type.DAMAGE,
                modifier);
    }

    private static Spell.Impact.TargetModifier modifier(String tag) {
        Spell.TargetCondition condition = new Spell.TargetCondition();

        condition.entity_type = "#" + Magic.id(tag);

        Spell.Impact.TargetModifier modifier = new Spell.Impact.TargetModifier();

        modifier.conditions = List.of(condition);

        modifier.modifier = new Spell.Impact.Modifier();

        return modifier;
    }
}
