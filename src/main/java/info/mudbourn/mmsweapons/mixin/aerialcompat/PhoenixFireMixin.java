package info.mudbourn.mmsweapons.mixin.aerialcompat;

import info.mudbourn.mmsweapons.aerial.PhoenixArmor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class PhoenixFireMixin {

    @ModifyVariable(
        method = "hurtServer",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private float mmsWeapons$phoenixFire(
        float amount,
        ServerLevel level,
        DamageSource source
    ) {
        return amount * PhoenixArmor.fireMultiplier(
            (LivingEntity) (Object) this,
            source
        );
    }
}
