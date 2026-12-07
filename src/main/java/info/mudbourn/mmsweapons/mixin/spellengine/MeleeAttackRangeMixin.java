package info.mudbourn.mmsweapons.mixin.spellengine;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import info.mudbourn.mmsweapons.WeaponReach;
import net.minecraft.server.level.ServerPlayer;
import net.spell_engine.internals.delivery.melee.Melee;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Spell Engine's melee skill hitboxes reach as far as the held weapon's Better Combat range when it is longer. */
@Mixin(value = Melee.class, remap = false)
public abstract class MeleeAttackRangeMixin {

    @WrapOperation(
        method = "createMeleeAttacks",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;entityInteractionRange()D")
    )
    private static double mms$weaponReach(ServerPlayer player, Operation<Double> original) {
        return Math.max(original.call(player), WeaponReach.of(player.getMainHandItem()));
    }
}
