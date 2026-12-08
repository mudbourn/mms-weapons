package info.mudbourn.mmsweapons.mixin.enchant;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.commands.EnchantCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantCommand.class)
public abstract class EnchantCommandMixin {

    @ModifyExpressionValue(
        method = "enchant",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/Enchantment;getMaxLevel()I"
        )
    )
    private static int mmsWeapons$noLevelCap(int maxLevel) {
        return Integer.MAX_VALUE;
    }

    @ModifyExpressionValue(
        method = "enchant",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/Enchantment;canEnchant(Lnet/minecraft/world/item/ItemStack;)Z"
        )
    )
    private static boolean mmsWeapons$anyItem(boolean canEnchant) {
        return true;
    }

    @ModifyExpressionValue(
        method = "enchant",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;isEnchantmentCompatible(Ljava/util/Collection;Lnet/minecraft/core/Holder;)Z"
        )
    )
    private static boolean mmsWeapons$anyCombination(boolean compatible) {
        return true;
    }
}
