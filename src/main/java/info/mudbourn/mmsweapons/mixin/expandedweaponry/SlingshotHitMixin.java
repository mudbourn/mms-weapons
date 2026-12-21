package info.mudbourn.mmsweapons.mixin.expandedweaponry;

import info.mudbourn.mmsweapons.slingshot.SlingshotShots;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class SlingshotHitMixin {

    @Inject(
        method = "onHitBlock",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsWeapons$hitBlock(BlockHitResult hit, CallbackInfo ci) {
        if (SlingshotShots.hitBlock((AbstractArrow) (Object) this, hit)) {
            ci.cancel();
        }
    }

    @Inject(
        method = "onHitEntity",
        at = @At("HEAD")
    )
    private void mmsWeapons$hitEntity(EntityHitResult hit, CallbackInfo ci) {
        SlingshotShots.hitEntity(
            (AbstractArrow) (Object) this,
            hit.getEntity()
        );
    }
}
