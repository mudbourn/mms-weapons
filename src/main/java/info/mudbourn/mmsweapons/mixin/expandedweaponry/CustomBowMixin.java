package info.mudbourn.mmsweapons.mixin.expandedweaponry;

import com.kielson.item.CustomBow;
import com.kielson.item.ExpandedWeaponryItems;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import info.mudbourn.mmsweapons.slingshot.SlingshotShots;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CustomBow.class)
public abstract class CustomBowMixin {

    @Unique
    private static final double MMS_LONGBOW_VELOCITY = 4.5;

    @Unique
    private static final double MMS_SLINGSHOT_VELOCITY = 3.0;

    @ModifyExpressionValue(
        method = "releaseUsing(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)Z",
        at = @At(
            value = "INVOKE",
            target = "Lcom/kielson/util/RangedWeaponStats;velocity()D"
        )
    )
    private double mmsWeapons$velocity(double original) {
        Item bow = (Item) (Object) this;

        if (bow == ExpandedWeaponryItems.LONGBOW) {
            return MMS_LONGBOW_VELOCITY;
        }

        return bow == ExpandedWeaponryItems.SLINGSHOT ? MMS_SLINGSHOT_VELOCITY : original;
    }

    @Inject(
        method = "shootProjectile",
        at = @At("TAIL")
    )
    private void mmsWeapons$launch(
        LivingEntity shooter,
        Projectile projectile,
        int index,
        float velocity,
        float divergence,
        float yaw,
        LivingEntity target,
        CallbackInfo ci
    ) {
        if ((Item) (Object) this == ExpandedWeaponryItems.SLINGSHOT) {
            SlingshotShots.launch(projectile);
        }
    }
}
