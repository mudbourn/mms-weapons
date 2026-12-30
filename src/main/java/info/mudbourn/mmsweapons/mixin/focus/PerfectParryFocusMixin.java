package info.mudbourn.mmsweapons.mixin.focus;

import info.mudbourn.mmsweapons.focus.Focus;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "info.mudbourn.mmscompat.ca.ParryStreak", remap = false)
public abstract class PerfectParryFocusMixin {

    @Inject(
        method = "extend",
        at = @At("HEAD")
    )
    private static void mmsWeapons$chargeShield(
        ServerPlayer player,
        CallbackInfo ci
    ) {
        Focus.onPerfectParry(player);
    }
}
