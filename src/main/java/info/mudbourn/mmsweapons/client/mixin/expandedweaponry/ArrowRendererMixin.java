package info.mudbourn.mmsweapons.client.mixin.expandedweaponry;

import com.mojang.blaze3d.vertex.PoseStack;
import info.mudbourn.mmsweapons.client.slingshot.SlingshotShotRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArrowRenderer.class)
public abstract class ArrowRendererMixin {

    @Unique
    private ItemModelResolver mmsWeapons$itemModelResolver;

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    private void mmsWeapons$keepResolver(EntityRendererProvider.Context context, CallbackInfo ci) {
        mmsWeapons$itemModelResolver = context.getItemModelResolver();
    }

    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;Lnet/minecraft/client/renderer/entity/state/ArrowRenderState;F)V",
        at = @At("TAIL")
    )
    private void mmsWeapons$extractAmmo(AbstractArrow arrow, ArrowRenderState state, float partialTick, CallbackInfo ci) {
        SlingshotShotRenderer.extract(
            mmsWeapons$itemModelResolver,
            arrow,
            state
        );
    }

    @Inject(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ArrowRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsWeapons$submitAmmo(
        ArrowRenderState state,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        CameraRenderState camera,
        CallbackInfo ci
    ) {
        if (SlingshotShotRenderer.submit(state, poseStack, collector, camera)) {
            ci.cancel();
        }
    }
}
