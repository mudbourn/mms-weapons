package info.mudbourn.mmsweapons.magic;

import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.spell_power.api.SpellSchool;
import net.spell_power.api.SpellSchools;

public final class MoreSpellSchools {

    private static boolean registered;

    public static final SpellSchool EARTH = SpellSchools.createMagic(
            "earth",
            0xbd8b00);

    public static final SpellSchool WATER = SpellSchools.createMagic(
            "water",
            0x4dd9ff);

    public static final SpellSchool AIR = SpellSchools.createMagic(
            "air",
            0xd4e3fe);

    public static final SpellSchool NATURE = SpellSchools.createMagic(
            "nature",
            0x43bf4b);

    public static final SpellSchool RAGE_MELEE = new SpellSchool(
            SpellSchool.Archetype.MELEE,
            Identifier.fromNamespaceAndPath(
                    "spell_power",
                    "rage_melee"),
            0xb3b3b3,
            DamageTypes.PLAYER_ATTACK,
            Attributes.ATTACK_DAMAGE);

    static {
        register();
    }

    private MoreSpellSchools() {
    }

    // [OPEN] Registration, safe from either class initialization order.
        public static void register() {
            if (registered || RAGE_MELEE == null) {
                return;
            }

            registered = true;

            RAGE_MELEE.addSource(
                    SpellSchool.Trait.POWER,
                    SpellSchool.Apply.ADD,
                    query -> query.entity().getAttributeValue(Attributes.ATTACK_DAMAGE));

            SpellSchools.configureSpellHaste(RAGE_MELEE);

            SpellSchools.register(WATER);

            SpellSchools.register(AIR);

            SpellSchools.register(EARTH);

            SpellSchools.register(NATURE);

            SpellSchools.register(RAGE_MELEE);
        }
    // [CLOSE] Registration, safe from either class initialization order.
}
