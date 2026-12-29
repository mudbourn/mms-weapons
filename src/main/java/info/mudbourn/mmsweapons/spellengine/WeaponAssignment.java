package info.mudbourn.mmsweapons.spellengine;

import info.mudbourn.mmsweapons.WeaponTuning;
import info.mudbourn.mmsweapons.chainlink.Chainlink;
import info.mudbourn.mmsweapons.focus.Focus;
import info.mudbourn.mmsweapons.magic.MagicSpells;
import info.mudbourn.mmsweapons.shieldbash.ShieldWeapons;
import info.mudbourn.mmsweapons.throwable.Hammers;
import info.mudbourn.mmsweapons.throwable.MmsThrowables;
import info.mudbourn.mmsweapons.throwable.SeaKingsOmen;
import info.mudbourn.mmsweapons.throwable.sickle.SickleThrowing;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.container.SpellContainer;
import net.spell_engine.api.spell.container.SpellContainers;
import net.spell_engine.internals.container.SpellAssignments;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public final class WeaponAssignment {
    private static final Logger LOG = LoggerFactory.getLogger("mms_weapons");

    private static final int OWN_SKILL_SLOT = 2;

    private static final String SWIFT_STRIKES = "rpg_series:swift_strikes";

    private static final TagKey<Item> RAPIERS = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath("mms_weapons", "rapiers")
    );

    private WeaponAssignment() {
    }

    public static void assign() {
        int barrages = 0;
        int skills = 0;
        for (Identifier id : BuiltInRegistries.ITEM.keySet()) {
            Item item = BuiltInRegistries.ITEM.getValue(id);
            ItemStack stack = new ItemStack(item);
            if (stack.isEmpty()) {
                continue;
            }
            SpellContainer container = SpellAssignments.containers.get(id);
            List<String> spells = new ArrayList<>(container == null ? List.of() : container.spell_ids());
            boolean changed = false;
            if (Focus.spellFocus(stack)) {
                continue;
            }
            if (stack.is(RAPIERS)) {
                spells.remove(SWIFT_STRIKES);
                spells.addFirst(SWIFT_STRIKES);
                changed = true;
            }
            String focusSkill = info.mudbourn.mmsweapons.aerial.AerialGear.isHeavy(item) ? SpellEngineBarrage.SHOCKWAVE_ID : SpellEngineBarrage.SPELL_ID;
            if (info.mudbourn.mmsweapons.focus.Whirlwind.guardWeapon(stack)) {
                focusSkill = SpellEngineBarrage.WHIRLWIND_ID;
            }
            if (!spells.contains(focusSkill) && (Focus.eligible(stack) || info.mudbourn.mmsweapons.focus.Whirlwind.guardWeapon(stack))) {
                spells.add(focusSkill);
                barrages++;
                changed = true;
            }
            Identifier own = ShieldWeapons.isShield(item) ? WeaponSkills.SHIELD_RAM : ownSkill(stack);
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

            if (changed) {
                SpellAssignments.containers.put(id, build(container, spells, own == WeaponSkills.SHIELD_RAM));
            }
        }
        LOG.info("Added the barrage skill to {} and an own skill to {} Spell Engine items.", barrages, skills);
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
