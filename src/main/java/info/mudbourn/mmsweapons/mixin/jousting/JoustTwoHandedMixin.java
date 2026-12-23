package info.mudbourn.mmsweapons.mixin.jousting;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import info.mudbourn.mmsweapons.jousting.Jousting;
import net.angelic.weaponsexpanded.item.custom.HalberdItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
    value = LivingEntity.class,
    priority = 1500
)
public abstract class JoustTwoHandedMixin {

    @ModifyReturnValue(
        method = "weaponsexpanded$isEffectivelyTwoHanded",
        at = @At("RETURN")
    )
    private static boolean mmsWeapons$keepJousting(
        boolean original,
        ItemStack stack
    ) {
        return original && !Jousting.jousts(stack.getItem());
    }

    @Inject(
        method = "startUsingItem",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsWeapons$keepOffhandDown(
        InteractionHand hand,
        CallbackInfo ci
    ) {
        if (hand != InteractionHand.OFF_HAND || !((Object) this instanceof Player player)) {
            return;
        }

        ItemStack held = player.getMainHandItem();

        if (held.getItem() instanceof HalberdItem halberd && !halberd.isPiercing(held)) {
            ci.cancel();
        }
    }
}
