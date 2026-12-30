package info.mudbourn.mmsweapons.mixin.plate;

import info.mudbourn.mmsweapons.client.plate.PlateIcon;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemModelResolver.class)
public abstract class ItemModelResolverMixin {

    @Inject(
        method = "appendItemLayers",
        at = @At("HEAD"),
        cancellable = true)
    private void mms$appendPlateIcon(ItemStackRenderState output, ItemStack stack, ItemDisplayContext context,
                                     @Nullable Level level, @Nullable ItemOwner owner, int seed, CallbackInfo ci) {
        if (context == ItemDisplayContext.GUI && PlateIcon.append(
            output,
            stack)) ci.cancel();
    }
}
