package info.mudbourn.mmsweapons.mixin.throwable;

import info.mudbourn.mmsweapons.jousting.Jousting;
import net.bettercombat.logic.PlayerAttackHelper;
import net.bettercombat.logic.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemUseAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerAttackHelper.class, remap = false)
public abstract class ThrowChargePoseMixin {

    private static final Pose THROW_CHARGE = new Pose(
        "mms_weapons:pose_throw_charge",
        ""
    );

    private static final Pose JOUST = new Pose(
        "",
        ""
    );

    @Inject(
        method = "poseForPlayer",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void mmsWeapons$throwChargePose(
        Player player,
        CallbackInfoReturnable<Pose> cir
    ) {
        if (!player.isUsingItem()) {
            return;
        }

        if (Jousting.jousts(player.getUseItem().getItem())) {
            cir.setReturnValue(JOUST);
            return;
        }

        ItemUseAnimation animation = player.getUseItem().getUseAnimation();

        if (animation == ItemUseAnimation.TRIDENT || animation == ItemUseAnimation.SPEAR) {
            cir.setReturnValue(THROW_CHARGE);
        }
    }
}
