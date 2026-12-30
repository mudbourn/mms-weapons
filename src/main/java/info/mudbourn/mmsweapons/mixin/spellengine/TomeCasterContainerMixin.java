package info.mudbourn.mmsweapons.mixin.spellengine;

import info.mudbourn.mmsweapons.spellengine.TomeCasters;
import info.mudbourn.mmsweapons.spellengine.WeaponAssignment;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.container.SpellContainer;
import net.spell_engine.api.spell.container.SpellContainerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SpellContainerHelper.class, remap = false)
public abstract class TomeCasterContainerMixin {

    @Inject(method = "containerFromItemStack", at = @At("RETURN"), cancellable = true)
    private static void mmsWeapons$castsMagic(ItemStack stack, CallbackInfoReturnable<SpellContainer> cir) {
        SpellContainer original = cir.getReturnValue();
        SpellContainer container = WeaponAssignment.resolve(stack, original);
        if (container != original) {
            cir.setReturnValue(container);
        }

        if (container != null && container.access() != SpellContainer.ContentType.MAGIC && TomeCasters.isCaster(stack)) {
            boolean ranged = container.access() == SpellContainer.ContentType.ARCHERY;

            cir.setReturnValue(container.withContentType(ranged ? SpellContainer.ContentType.ANY : SpellContainer.ContentType.MAGIC));
        }
    }
}
