package info.mudbourn.mmsweapons.mixin.jousting;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import info.mudbourn.mmsweapons.jousting.Jousting;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.KineticWeapon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KineticWeapon.class)
public abstract class JoustReachMixin {

    @WrapOperation(
        method = "damageEntities",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getAttackRangeWith(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/component/AttackRange;"
        )
    )
    private AttackRange mmsWeapons$spearReach(
        LivingEntity attacker,
        ItemStack stack,
        Operation<AttackRange> original
    ) {
        if (Jousting.jousts(stack.getItem())) {
            return Jousting.reach(stack.getItem());
        }

        return original.call(
            attacker,
            stack
        );
    }
}
