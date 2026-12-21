package info.mudbourn.mmsweapons.client.slingshot;

import com.mojang.blaze3d.vertex.PoseStack;
import info.mudbourn.mmsweapons.slingshot.SlingshotShots;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class SlingshotShotRenderer {

    private static final RenderStateDataKey<ItemStackRenderState> AMMO = RenderStateDataKey.create(() -> "mms_weapons:slingshot_ammo");

    private SlingshotShotRenderer() {
    }

    public static void extract(ItemModelResolver resolver, AbstractArrow arrow, ArrowRenderState state) {
        ItemStack ammo = SlingshotShots.ammo(arrow);

        if (ammo.isEmpty()) {
            state.setData(
                AMMO,
                null
            );

            return;
        }

        ItemStackRenderState item = new ItemStackRenderState();

        resolver.updateForNonLiving(
            item,
            ammo,
            ItemDisplayContext.GROUND,
            arrow
        );

        state.setData(
            AMMO,
            item
        );
    }

    public static boolean submit(ArrowRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        ItemStackRenderState item = state.getData(AMMO);

        if (item == null) {
            return false;
        }

        poseStack.pushPose();
        poseStack.rotate(camera.orientation);

        item.submit(
            poseStack,
            collector,
            state.lightCoords,
            OverlayTexture.NO_OVERLAY,
            state.outlineColor
        );

        poseStack.popPose();

        return true;
    }
}
