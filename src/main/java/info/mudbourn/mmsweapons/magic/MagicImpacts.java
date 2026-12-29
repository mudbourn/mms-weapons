package info.mudbourn.mmsweapons.magic;

import net.spell_engine.api.spell.event.SpellHandlers;

public final class MagicImpacts {

    private MagicImpacts() {
    }

    public static void register() {
        SpellHandlers.registerCustomImpact(
                Magic.id("trembling"),
                new TremblingImpact());

        SpellHandlers.registerCustomImpact(
                Magic.id("lightning"),
                new LightningImpact());

        SpellHandlers.registerCustomImpact(
                Magic.id("spellthief_impact"),
                new SpellthiefImpact());
    }
}
