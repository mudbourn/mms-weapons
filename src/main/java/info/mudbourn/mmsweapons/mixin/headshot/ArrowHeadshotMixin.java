package info.mudbourn.mmsweapons.mixin.headshot;

import info.mudbourn.mmsweapons.WeaponAdvancements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import info.mudbourn.mmsweapons.headshot.HeadshotBoxes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractArrow.class)
public abstract class ArrowHeadshotMixin {

    @Unique
    private static final TagKey<Item> HEADSHOT_BOWS = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath("mms_weapons", "headshot_bows")
    );

    @Unique
    private static final ResourceKey<Item> LONGBOW = ResourceKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(
            "expanded_weaponry",
            "longbow"
        )
    );

    @Unique
    private static final double CRAWL_SHOT_DISTANCE = 30.0;

    @Unique
    private static final float HEADSHOT_MULTIPLIER = 2.0F;
    @Unique
    private static final double HEAD_GROW = 0.15;

    @WrapOperation(
        method = "onHitEntity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
        )
    )
    private boolean mmsWeapons$headshot(
        Entity target,
        DamageSource source,
        float amount,
        Operation<Boolean> original,
        EntityHitResult hit
    ) {
        AbstractArrow self = (AbstractArrow) (Object) this;
        ItemStack weapon = self.getWeaponItem();
        if (weapon != null && weapon.is(HEADSHOT_BOWS) && target instanceof LivingEntity living) {
            Vec3 motion = self.getDeltaMovement();
            Vec3 start = self.position().subtract(motion);
            Vec3 end = self.position().add(motion);
            if (HeadshotBoxes.hitsHead(living, start, end, HEAD_GROW)) {
                float boosted = amount * HEADSHOT_MULTIPLIER;
                boolean hurt = HeadshotBoxes.hurtAsHeadshot(
                    target,
                    () -> original.call(
                        target,
                        source,
                        boosted
                    )
                );

                if (hurt && target != source.getEntity() && source.getEntity() instanceof ServerPlayer shooter) {
                    WeaponAdvancements.HEADSHOT.grant(shooter);

                    mmsWeapons$creditCrawl(
                        shooter,
                        target,
                        weapon
                    );
                }

                return hurt;
            }
        }

        boolean hurt = original.call(
            target,
            source,
            amount
        );

        if (hurt && weapon != null && source.getEntity() instanceof ServerPlayer shooter) {
            mmsWeapons$creditCrawl(
                shooter,
                target,
                weapon
            );
        }

        return hurt;
    }

    @Unique
    private static void mmsWeapons$creditCrawl(
        ServerPlayer shooter,
        Entity target,
        ItemStack weapon
    ) {
        if (!(target instanceof LivingEntity) || shooter.getPose() != Pose.SWIMMING || shooter.isInWater()) return;

        if (shooter.distanceTo(target) <= CRAWL_SHOT_DISTANCE) return;

        if (weapon.typeHolder().is(LONGBOW)) WeaponAdvancements.CRAWL_SHOT.grant(shooter);
    }
}
