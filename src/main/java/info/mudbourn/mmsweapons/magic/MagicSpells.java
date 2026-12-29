package info.mudbourn.mmsweapons.magic;

import net.minecraft.resources.Identifier;

public final class MagicSpells {

    public record Entry(Identifier id) {
    }

    public static final Entry avalanche_melee = entry("avalanche_melee");

    public static final Entry dragonclaw_melee = entry("dragonclaw_melee");

    public static final Entry dragonslayers_fury = entry("dragonslayers_fury");

    public static final Entry duelists_focus = entry("duelists_focus");

    public static final Entry lightning_strike_ranged = entry("lightning_strike_ranged");

    public static final Entry puncture = entry("puncture");

    public static final Entry reef_arrows = entry("reef_arrows");

    public static final Entry sirens_tears = entry("sirens_tears");

    public static final Entry waterbomb_melee = entry("waterbomb_melee");

    public static final Entry wither_pulse_melee = entry("wither_pulse_melee");

    private MagicSpells() {
    }

    private static Entry entry(String name) {
        return new Entry(Magic.id(name));
    }
}
