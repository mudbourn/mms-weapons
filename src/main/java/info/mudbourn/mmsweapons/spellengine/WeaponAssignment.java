package info.mudbourn.mmsweapons.spellengine;

import info.mudbourn.mmsweapons.WeaponTuning;
import info.mudbourn.mmsweapons.aerial.AerialGear;
import info.mudbourn.mmsweapons.chainlink.Chainlink;
import info.mudbourn.mmsweapons.focus.Focus;
import info.mudbourn.mmsweapons.focus.Whirlwind;
import info.mudbourn.mmsweapons.magic.MagicSpells;
import info.mudbourn.mmsweapons.shieldbash.ShieldWeapons;
import info.mudbourn.mmsweapons.throwable.Hammers;
import info.mudbourn.mmsweapons.throwable.MmsThrowables;
import info.mudbourn.mmsweapons.throwable.SeaKingsOmen;
import info.mudbourn.mmsweapons.throwable.sickle.SickleThrowing;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.SpellDataComponents;
import net.spell_engine.api.spell.container.SpellContainer;
import net.spell_engine.api.spell.container.SpellContainers;
import net.spell_engine.internals.container.SpellAssignments;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class WeaponAssignment {
    private static final Logger LOG = LoggerFactory.getLogger("mms_weapons");

    private static final int OWN_SKILL_SLOT = 2;

    private static final int REGULAR_SKILLS = 2;

    private static final String CLEAVE = "rpg_series:cleave";

    private static final String FAN_OF_KNIVES = "rpg_series:fan_of_knives";

    private static final String FLURRY = "rpg_series:flurry";

    private static final String GROUND_SLAM = "rpg_series:ground_slam";

    private static final String IMPALE = "rpg_series:impale";

    private static final String SMASH = "rpg_series:smash";

    private static final String SWIFT_STRIKES = "rpg_series:swift_strikes";

    private static final String SWIPE = "rpg_series:swipe";

    private static final String THRUST = "rpg_series:thrust";

    private static final Map<String, List<String>> STANDARD_SKILLS = Map.ofEntries(
        Map.entry("sword", List.of(SWIFT_STRIKES, CLEAVE)),
        Map.entry("twin_blade", List.of(SWIFT_STRIKES, CLEAVE)),
        Map.entry("rapier", List.of(SWIFT_STRIKES, THRUST)),
        Map.entry("katana", List.of(SWIFT_STRIKES, SWIPE)),
        Map.entry("claymore", List.of(FLURRY, CLEAVE)),
        Map.entry("axe", List.of(CLEAVE, SMASH)),
        Map.entry("double_axe", List.of(CLEAVE, SMASH)),
        Map.entry("claw", List.of(CLEAVE, SWIFT_STRIKES)),
        Map.entry("dagger", List.of(FAN_OF_KNIVES, SWIFT_STRIKES)),
        Map.entry("halberd", List.of(THRUST, CLEAVE)),
        Map.entry("glaive", List.of(THRUST, CLEAVE)),
        Map.entry("spear", List.of(THRUST, IMPALE)),
        Map.entry("lance", List.of(THRUST, IMPALE)),
        Map.entry("trident", List.of(THRUST, SWIPE)),
        Map.entry("battlestaff", List.of(THRUST, SMASH)),
        Map.entry("scythe", List.of(SWIPE, CLEAVE)),
        Map.entry("sickle", List.of(SWIPE, CLEAVE)),
        Map.entry("mace", List.of(SMASH, GROUND_SLAM)),
        Map.entry("hammer", List.of(GROUND_SLAM, SMASH)),
        Map.entry("anchor", List.of(SMASH, GROUND_SLAM))
    );

    private static final List<String> BELOW_IRON = List.of(
        "wooden_",
        "stone_",
        "copper_",
        "golden_",
        "flint_",
        "driftwood_",
        "limestone_",
        "sky_wood_",
        "magmatic_gel_",
        "stellar_stone_",
        "azurite_"
    );

    private static final TagKey<Item> RAPIERS = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath("bards_rpg", "rapiers")
    );

    private WeaponAssignment() {
    }

    public static void assign() {
        int barrages = 0;
        int skills = 0;
        int filled = 0;
        for (Identifier id : BuiltInRegistries.ITEM.keySet()) {
            Item item = BuiltInRegistries.ITEM.getValue(id);
            ItemStack stack = new ItemStack(item);
            if (stack.isEmpty()) {
                continue;
            }
            SpellContainer builtIn = stack.get(SpellDataComponents.SPELL_CONTAINER);
            if (Focus.spellFocus(stack) || builtIn != null && !needsSkills(stack, builtIn)) {
                continue;
            }
            SpellContainer container = builtIn != null ? builtIn : SpellAssignments.containers.get(id);
            List<String> spells = new ArrayList<>(container == null ? List.of() : container.spell_ids());
            boolean changed = false;
            if (stack.is(RAPIERS)) {
                spells.remove(SWIFT_STRIKES);
                spells.addFirst(SWIFT_STRIKES);
                changed = true;
            }
            boolean shield = ShieldWeapons.isShield(item);
            String focusSkill = shield || AerialGear.isHeavy(item) ? SpellEngineBarrage.SHOCKWAVE_ID : SpellEngineBarrage.SPELL_ID;
            if (Whirlwind.guardWeapon(stack)) {
                focusSkill = SpellEngineBarrage.WHIRLWIND_ID;
            }
            if (!spells.contains(focusSkill) && (shield || Focus.eligible(stack) || Whirlwind.guardWeapon(stack))) {
                spells.add(focusSkill);
                barrages++;
                changed = true;
            }
            Identifier own = shield ? WeaponSkills.SHIELD_RAM : ownSkill(stack);
            if (own != null) {
                place(spells, own);
                skills++;
                changed = true;
            }
            if (Hammers.slamFall(item) > 0.0F) {
                String slam = WeaponSkills.HAMMER_SLAM.toString();
                spells.remove(slam);
                while (spells.size() < OWN_SKILL_SLOT) {
                    spells.add(WeaponSkills.EMPTY.toString());
                }
                int at = own == null ? OWN_SKILL_SLOT : Math.min(OWN_SKILL_SLOT + 1, spells.size());
                spells.add(at, slam);
                if (WeaponSkills.isHulkHammer(stack)) {
                    String smash = WeaponSkills.HULK_SMASH.toString();
                    spells.remove(smash);
                    spells.add(Math.min(at + 1, spells.size()), smash);
                }
                changed = true;
            }

            if (SeaKingsOmen.isTrident(item)) {
                String omen = WeaponSkills.SEA_KINGS_OMEN.toString();
                spells.remove(omen);

                spells.add(
                    Math.min(
                        OWN_SKILL_SLOT + 1,
                        spells.size()
                    ),
                    omen
                );

                changed = true;
            }

            if (!shield && fill(stack, spells, focusSkill)) {
                filled++;
                changed = true;
            }

            if (changed) {
                SpellAssignments.containers.put(id, build(container, spells, shield));
            }
        }
        LOG.info("Added the barrage skill to {}, an own skill to {} and standard skills to {} Spell Engine items.", barrages, skills, filled);
    }

    public static SpellContainer resolve(ItemStack stack, SpellContainer container) {
        if (container == null || container != stack.getItem().components().get(SpellDataComponents.SPELL_CONTAINER)) {
            return container;
        }

        SpellContainer assigned = SpellAssignments.containerForItem(BuiltInRegistries.ITEM.getKey(stack.getItem()));

        return assigned != null && assigned.spell_ids().containsAll(container.spell_ids()) ? assigned : container;
    }

    private static boolean needsSkills(ItemStack stack, SpellContainer builtIn) {
        return builtIn.spell_ids().size() < REGULAR_SKILLS && WeaponRegistry.getAttributes(stack) != null;
    }

    private static boolean fill(ItemStack stack, List<String> spells, String focusSkill) {
        WeaponAttributes attributes = WeaponRegistry.getAttributes(stack);
        if (attributes == null || attributes.category() == null || stack.has(DataComponents.CONSUMABLE) || belowIron(stack)) {
            return false;
        }

        String empty = WeaponSkills.EMPTY.toString();
        boolean filled = false;
        for (String skill : STANDARD_SKILLS.getOrDefault(attributes.category(), List.of())) {
            if (spells.stream().filter(spell -> !spell.equals(empty)).count() >= REGULAR_SKILLS) {
                break;
            }
            if (spells.contains(skill)) {
                continue;
            }

            int gap = spells.indexOf(empty);
            if (gap >= 0) {
                spells.set(gap, skill);
            } else if (spells.size() == 1 && spells.contains(focusSkill)) {
                spells.addFirst(skill);
            } else {
                spells.add(skill);
            }
            filled = true;
        }

        return filled;
    }

    private static boolean belowIron(ItemStack stack) {
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();

        return BELOW_IRON.stream().anyMatch(path::startsWith);
    }

    private static Identifier ownSkill(ItemStack stack) {
        if (stack.is(MmsThrowables.THROWABLE_WEAPONS)) {
            return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().endsWith("dagger")
                ? WeaponSkills.DAGGER_THROW : WeaponSkills.WEAPON_THROW;
        }
        if (SickleThrowing.isSickle(stack)) {
            return WeaponSkills.SICKLE_THROW;
        }
        if (Chainlink.throwable(stack)) {
            return WeaponSkills.CHAIN_THROW;
        }

        if (WeaponTuning.isHatchet(stack.getItem())) {
            return WeaponSkills.TOMAHAWK_THROW;
        }

        if (stack.is(RAPIERS)) {
            return MagicSpells.puncture.id();
        }

        return null;
    }

    private static void place(List<String> spells, Identifier skill) {
        String id = skill.toString();
        spells.remove(id);
        if (skill.equals(WeaponSkills.SHIELD_RAM)) {
            spells.addFirst(id);
            return;
        }
        while (spells.size() < OWN_SKILL_SLOT) {
            spells.add(WeaponSkills.EMPTY.toString());
        }
        spells.add(OWN_SKILL_SLOT, id);
    }

    private static SpellContainer build(SpellContainer existing, List<String> spells, boolean shield) {
        if (shield) {
            return SpellContainers.forWeapon(SpellContainer.ContentType.MAGIC, spells.stream().map(Identifier::parse).toList());
        }
        SpellContainer base = existing != null ? existing : SpellContainers.forMeleeWeapon();
        return base.copyWith(spells);
    }
}
