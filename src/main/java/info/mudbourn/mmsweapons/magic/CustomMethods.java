package info.mudbourn.mmsweapons.magic;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.spell_power.api.SpellSchool;
import net.spell_power.api.SpellSchools;

public final class CustomMethods {

    private CustomMethods() {
    }

    public static double getHighestDamageAttribute(LivingEntity entity) {
        double highest = Math.max(
                entity.getAttributeValue(Attributes.ATTACK_DAMAGE),
                rangedDamage(entity));

        for (SpellSchool school : List.of(
                SpellSchools.ARCANE,
                SpellSchools.FIRE,
                SpellSchools.FROST,
                SpellSchools.HEALING,
                SpellSchools.LIGHTNING,
                SpellSchools.SOUL,
                MoreSpellSchools.EARTH,
                MoreSpellSchools.WATER,
                MoreSpellSchools.AIR,
                MoreSpellSchools.NATURE)) {
            if (entity.getAttribute(school.attributeEntry) != null) {
                highest = Math.max(
                        highest,
                        entity.getAttributeValue(school.attributeEntry));
            }
        }

        return highest;
    }

    private static double rangedDamage(LivingEntity entity) {
        return BuiltInRegistries.ATTRIBUTE.get(Identifier.fromNamespaceAndPath(
                        "ranged_weapon",
                        "damage"))
                .filter(attribute -> entity.getAttribute(attribute) != null)
                .map(entity::getAttributeValue)
                .orElse(0.0);
    }
}
