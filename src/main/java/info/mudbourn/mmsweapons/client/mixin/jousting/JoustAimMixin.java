package info.mudbourn.mmsweapons.client.mixin.jousting;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import info.mudbourn.mmsweapons.jousting.Jousting;
import net.minecraft.client.model.effects.SpearAnimations;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.KineticWeapon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpearAnimations.class)
public abstract class JoustAimMixin {

    @Unique
    private static final float FIRST_PERSON_HALBERD_PITCH = -20.0F;

    @Unique
    private static final float FIRST_PERSON_RAPIER_PITCH = -30.0F;

    @Unique
    private static final float THIRD_PERSON_RAPIER_PITCH = 10.0F;

    @Inject(
        method = "firstPersonUse",
        at = @At("TAIL")
    )
    private static void mmsWeapons$aimFirstPerson(
        float ticksSinceHit,
        PoseStack poseStack,
        float ticksUsing,
        HumanoidArm arm,
        ItemStack stack,
        CallbackInfo ci
    ) {
        if (Jousting.isHalberd(stack.getItem())) {
            mmsWeapons$pitch(
                poseStack,
                ticksUsing,
                stack,
                FIRST_PERSON_HALBERD_PITCH
            );
        }

        if (Jousting.isRapier(stack.getItem())) {
            mmsWeapons$pitch(
                poseStack,
                ticksUsing,
                stack,
                FIRST_PERSON_RAPIER_PITCH
            );
        }
    }

    @Inject(
        method = "thirdPersonUseItem",
        at = @At("TAIL")
    )
    private static void mmsWeapons$aimThirdPerson(
        ArmedEntityRenderState state,
        PoseStack poseStack,
        float ticksUsing,
        HumanoidArm arm,
        ItemStack stack,
        CallbackInfo ci
    ) {
        if (Jousting.isRapier(stack.getItem())) {
            mmsWeapons$pitch(
                poseStack,
                ticksUsing,
                stack,
                THIRD_PERSON_RAPIER_PITCH
            );
        }
    }

    @Unique
    private static void mmsWeapons$pitch(
        PoseStack poseStack,
        float ticksUsing,
        ItemStack stack,
        float degrees
    ) {
        KineticWeapon kinetic = stack.get(DataComponents.KINETIC_WEAPON);

        if (kinetic == null) {
            return;
        }

        float raised = Mth.clamp(
            ticksUsing / Math.max(
                1,
                kinetic.delayTicks()
            ),
            0.0F,
            1.0F
        );

        poseStack.rotateDegrees(
            Axis.XP,
            degrees * raised
        );
    }
}
