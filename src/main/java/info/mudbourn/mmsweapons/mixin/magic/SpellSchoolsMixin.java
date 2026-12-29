package info.mudbourn.mmsweapons.mixin.magic;

import info.mudbourn.mmsweapons.magic.MoreSpellSchools;

import net.spell_power.api.SpellSchools;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = SpellSchools.class,
        remap = false)
public class SpellSchoolsMixin {

    @Inject(
            method = "<clinit>",
            at = @At("TAIL"))
    private static void mmsWeapons$addSchools(CallbackInfo info) {
        MoreSpellSchools.register();
    }
}
