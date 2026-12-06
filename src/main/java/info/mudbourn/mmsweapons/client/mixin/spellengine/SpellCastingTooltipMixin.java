package info.mudbourn.mmsweapons.client.mixin.spellengine;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsweapons.focus.Focus;
import info.mudbourn.mmsweapons.spellengine.TomeCasters;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.spell_engine.api.spell.container.SpellContainer;
import net.spell_engine.client.gui.SpellTooltip;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SpellTooltip.class, remap = false)
public abstract class SpellCastingTooltipMixin {

    @WrapOperation(
        method = "addSpellLines",
        at = @At(
            value = "INVOKE",
            target = "Lnet/spell_engine/api/spell/container/SpellContainer;isResolver()Z"
        )
    )
    private static boolean mms$onlyCastersAllowCasting(
        SpellContainer container,
        Operation<Boolean> original,
        @Local(argsOnly = true) ItemStack stack
    ) {
        return original.call(container) && casts(stack);
    }

    private static boolean casts(ItemStack stack) {
        if (Focus.spellFocus(stack) || TomeCasters.isCaster(stack)) {
            return true;
        }

        ItemAttributeModifiers modifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);

        return modifiers.modifiers().stream().anyMatch(entry -> entry.attribute().unwrapKey()
            .map(key -> key.identifier().getNamespace().equals("spell_power"))
            .orElse(false));
    }
}
