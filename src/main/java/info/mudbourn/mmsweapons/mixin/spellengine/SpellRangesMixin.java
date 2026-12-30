package info.mudbourn.mmsweapons.mixin.spellengine;

import info.mudbourn.mmsweapons.spellengine.SpellRanges;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MappedRegistry.class)
public abstract class SpellRangesMixin<T> {

    @Inject(method = "register", at = @At("HEAD"))
    private void mmsWeapons$setSpellRange(
        ResourceKey<T> key,
        T value,
        RegistrationInfo info,
        CallbackInfoReturnable<Holder.Reference<T>> cir
    ) {
        SpellRanges.apply(key, value);
    }
}
