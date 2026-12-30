package info.mudbourn.mmsweapons.client.mixin.focus;

import com.mojang.blaze3d.vertex.PoseStack;
import info.mudbourn.mmsweapons.client.focus.FocusSmokeClient;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

@Mixin(targets = "net.minecraft.client.renderer.item.ItemStackRenderState$LayerRenderState")
public abstract class ItemLayerSmokeMixin {

    @Shadow
    private Supplier<Vector3fc[]> extents;

    @Inject(method = "submit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;applyTransform(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;)V",
            shift = At.Shift.AFTER))
    private void mmsWeapons$smokeAtModel(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, int outline, CallbackInfo ci) {
        FocusSmokeClient.atModel(poseStack.last().pose(), this.extents);
    }
}
