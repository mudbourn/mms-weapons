package info.mudbourn.mmsweapons;

import info.mudbourn.mmsweapons.focus.FocusUses;
import info.mudbourn.mmsweapons.chainlink.Chainlink;
import info.mudbourn.mmsweapons.focus.Barrage;
import info.mudbourn.mmsweapons.focus.Focus;
import info.mudbourn.mmsweapons.jousting.Jousting;
import info.mudbourn.mmsweapons.material.CompatWeapons;
import info.mudbourn.mmsweapons.material.HeavyArmors;
import info.mudbourn.mmsweapons.material.MaterialpackTab;
import info.mudbourn.mmsweapons.shieldbash.ShieldRam;
import info.mudbourn.mmsweapons.shieldbash.ShieldWeapons;
import info.mudbourn.mmsweapons.slingshot.SlingshotShots;
import info.mudbourn.mmsweapons.throwable.MmsThrowables;
import info.mudbourn.mmsweapons.spellengine.SpellEngineBarrage;
import info.mudbourn.mmsweapons.spellengine.WeaponSkills;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MmsWeapons implements ModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("mms_weapons");

    @Override
    public void onInitialize() {
        MmsSounds.register();
        info.mudbourn.mmsweapons.downed.Downed.register();

        WeaponTuning.register();

        Jousting.register();

        info.mudbourn.mmsweapons.aerial.AerialGear.register();
        info.mudbourn.mmsweapons.throwable.Hammers.register();

        MmsThrowables.register();

        Chainlink.register();

        SlingshotShots.register();

        Focus.register();
        FocusUses.register();
        Barrage.register();
        info.mudbourn.mmsweapons.focus.DashStep.register();

        ShieldWeapons.register();
        ShieldRam.register();
        info.mudbourn.mmsweapons.shieldbash.KiteGuard.register();

        HeavyArmors.register();

        CompatWeapons.register();
        info.mudbourn.mmsweapons.material.VoidCharge.register();
        MaterialpackTab.register();
        info.mudbourn.mmsweapons.material.Morningstars.register();

        if (FabricLoader.getInstance().isModLoaded("spell_engine")) {
            SpellEngineBarrage.register();
            info.mudbourn.mmsweapons.spellengine.WizardFocus.register();
            info.mudbourn.mmsweapons.spellengine.DownedCasting.register();
            info.mudbourn.mmsweapons.spellengine.SpellRevive.register();
            WeaponSkills.register();
            info.mudbourn.mmsweapons.spellengine.TomeCasters.register();
        }

        if (info.mudbourn.mmsweapons.magic.Magic.active()) {
            info.mudbourn.mmsweapons.magic.Magic.register();
            info.mudbourn.mmsweapons.magic.RobeRepair.register();
        }

        if (FabricLoader.getInstance().isModLoaded("paladins")) {
            info.mudbourn.mmsweapons.paladins.PaladinsTrades.register();
        }

        if (FabricLoader.getInstance().isModLoaded("bards_rpg")) {
            info.mudbourn.mmsweapons.bard.BardRecipes.register();
        }

        LOG.info("MMS Weapons loaded: weapon tuning, throwable melee, anchor chain throw, focus barrage, mace smash, longbow tuning.");
    }
}
