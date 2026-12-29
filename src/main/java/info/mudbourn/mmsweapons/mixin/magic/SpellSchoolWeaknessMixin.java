package info.mudbourn.mmsweapons.mixin.magic;

import java.util.List;
import java.util.stream.Stream;

import info.mudbourn.mmsweapons.magic.SchoolWeaknesses;

import net.minecraft.resources.Identifier;

import net.spell_engine.api.spell.weakness.ScopedWeakness;
import net.spell_engine.api.spell.weakness.SpellSchoolWeakness;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        value = SpellSchoolWeakness.class,
        remap = false)
public class SpellSchoolWeaknessMixin {

    @Inject(
            method = "getWeaknesses(Lnet/minecraft/resources/Identifier;)Ljava/util/List;",
            at = @At("RETURN"),
            cancellable = true)
    private static void mmsWeapons$addWeaknesses(
            Identifier school,
            CallbackInfoReturnable<List<ScopedWeakness>> info) {
        List<ScopedWeakness> added = SchoolWeaknesses.of(school);

        if (!added.isEmpty()) {
            info.setReturnValue(Stream.concat(
                    info.getReturnValue().stream(),
                    added.stream()).toList());
        }
    }
}
