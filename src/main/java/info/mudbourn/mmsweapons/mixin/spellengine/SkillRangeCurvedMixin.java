package info.mudbourn.mmsweapons.mixin.spellengine;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import info.mudbourn.mmsweapons.WeaponReach;
import net.minecraft.world.entity.player.Player;
import net.spell_engine.internals.SpellParameters;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Spell Engine sizes melee-range skills from the player's interaction range, about 3 blocks. They use the held
 * weapon's Better Combat range instead when it is longer.
 */
@Mixin(value = SpellParameters.class, remap = false)
public abstract class SkillRangeCurvedMixin {

    @WrapOperation(
        method = "getRangeCurved",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;entityInteractionRange()D")
    )
    private static double mms$weaponReach(Player player, Operation<Double> original) {
        return Math.max(original.call(player), WeaponReach.of(player.getMainHandItem()));
    }
}
