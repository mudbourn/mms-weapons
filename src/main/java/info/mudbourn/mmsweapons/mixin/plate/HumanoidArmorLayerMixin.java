package info.mudbourn.mmsweapons.mixin.plate;

import com.mojang.blaze3d.vertex.PoseStack;
import info.mudbourn.mmsweapons.client.plate.PlateArmor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HumanoidArmorLayer.class, priority = 900)
public abstract class HumanoidArmorLayerMixin {

    @SuppressWarnings("unchecked")
    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    private void mms$renderPlateArmor(PoseStack matrices, SubmitNodeCollector queue, ItemStack stack, EquipmentSlot slot,
                                      int light, HumanoidRenderState state, CallbackInfo ci) {
        if (((RenderLayer<?, ?>) (Object) this).getParentModel() instanceof HumanoidModel<?> parent
                && PlateArmor.render(
                    matrices,
                    queue,
                    stack,
                    slot,
                    light,
                    state,
                    (HumanoidModel<HumanoidRenderState>) parent,
                    false)) {
            ci.cancel();
        }
    }
}
