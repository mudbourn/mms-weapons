package info.mudbourn.mmsweapons.slingshot;

import com.kielson.item.ExpandedWeaponryItems;
import info.mudbourn.mmsweapons.mixin.expandedweaponry.AbstractArrowAccessor;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class SlingshotShots {

    private static final TagKey<Item> AMMO_ITEMS = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(
            "expanded_weaponry",
            "slingshot_projectiles"
        )
    );

    private static final ResourceKey<Enchantment> SHATTER = ResourceKey.create(
        Registries.ENCHANTMENT,
        Identifier.fromNamespaceAndPath(
            "nekomasfixed",
            "shatter"
        )
    );

    private static final AttachmentType<ItemStack> AMMO = AttachmentRegistry.create(
        id("slingshot_ammo"),
        builder -> builder.syncWith(
            ItemStack.STREAM_CODEC,
            AttachmentSyncPredicate.all()
        )
    );

    private static final AttachmentType<Unit> SHATTERS = AttachmentRegistry.create(id("slingshot_shatters"));

    private static final AttachmentType<Unit> FRAGMENT = AttachmentRegistry.create(id("slingshot_fragment"));

    private static final AttachmentType<Unit> SPLASHED = AttachmentRegistry.create(id("slingshot_splashed"));

    private static final int FRAGMENTS = 5;

    private static final double FRAGMENT_SPEED = 0.8;

    private static final double FRAGMENT_LIFT = 0.25;

    private static final double BOUNCE_SPEED = 0.9;

    private static final double REST_SPEED = -0.06;

    private static final double FACE_GAP = 0.05;

    private static final int HIT_PARTICLES = 8;

    private static final float CLOUD_RADIUS = 3.0F;

    private static final int CLOUD_TICKS = 60;

    private static final int SLOWNESS_AMPLIFIER = 4;

    private SlingshotShots() {
    }

    public static void register() {
        EnchantmentEvents.ALLOW_ENCHANTING.register((enchantment, target, context) ->
            target.is(ExpandedWeaponryItems.SLINGSHOT) && isBowEnchantment(enchantment) ? TriState.TRUE : TriState.DEFAULT
        );
    }

    public static ItemStack ammo(AbstractArrow arrow) {
        return arrow.getAttachedOrElse(
            AMMO,
            ItemStack.EMPTY
        );
    }

    public static void launch(Projectile projectile) {
        if (!(projectile instanceof AbstractArrow arrow) || !arrow.getPickupItemStackOrigin().is(AMMO_ITEMS)) {
            return;
        }

        arrow.setAttached(
            AMMO,
            arrow.getPickupItemStackOrigin().copyWithCount(1)
        );

        ItemStack weapon = arrow.getWeaponItem();

        if (weapon != null && weapon.getEnchantments().keySet().stream().anyMatch(enchantment -> enchantment.is(SHATTER))) {
            arrow.setAttached(
                SHATTERS,
                Unit.INSTANCE
            );
        }
    }

    public static boolean hitBlock(AbstractArrow arrow, BlockHitResult hit) {
        ItemStack ammo = ammo(arrow);

        if (ammo.isEmpty()) {
            return false;
        }

        Vec3 reflected = reflect(
            arrow.getDeltaMovement(),
            hit.getDirection()
        );
        Vec3 origin = hit.getLocation().add(hit.getDirection().getUnitVec3().scale(FACE_GAP));

        if (arrow.level() instanceof ServerLevel level) {
            shatter(
                level,
                arrow,
                origin,
                reflected,
                null
            );
        }

        if (ammo.is(Items.AMETHYST_SHARD) && bounces(arrow, hit)) {
            arrow.setPos(origin);
            arrow.setDeltaMovement(reflected);
            arrow.needsSync = true;

            arrow.playSound(
                SoundEvents.AMETHYST_BLOCK_FALL,
                1.0F,
                1.0F
            );

            return true;
        }

        if (arrow.level() instanceof ServerLevel level) {
            burst(
                level,
                arrow,
                ammo
            );

            if (arrow.hasAttached(FRAGMENT)) {
                arrow.discard();

                return true;
            }
        }

        return false;
    }

    public static void hitEntity(AbstractArrow arrow, Entity target) {
        ItemStack ammo = ammo(arrow);

        if (ammo.isEmpty() || !(arrow.level() instanceof ServerLevel level)) {
            return;
        }

        shatter(
            level,
            arrow,
            new Vec3(
                target.getX(),
                arrow.getY(),
                target.getZ()
            ),
            arrow.getDeltaMovement(),
            target
        );

        burst(
            level,
            arrow,
            ammo
        );
    }

    private static void shatter(ServerLevel level, AbstractArrow arrow, Vec3 origin, Vec3 velocity, Entity struck) {
        if (arrow.removeAttached(SHATTERS) == null) {
            return;
        }

        RandomSource random = level.getRandom();

        for (int i = 0; i < FRAGMENTS; i++) {
            Arrow fragment = new Arrow(
                level,
                origin.x,
                origin.y,
                origin.z,
                new ItemStack(Items.ARROW),
                arrow.getWeaponItem()
            );
            Vec3 spread = new Vec3(
                random.triangle(0.0, 1.0),
                FRAGMENT_LIFT,
                random.triangle(0.0, 1.0)
            );

            fragment.setOwner(arrow.getOwner());
            fragment.pickup = AbstractArrow.Pickup.DISALLOWED;
            fragment.setBaseDamage(((AbstractArrowAccessor) arrow).mmsWeapons$baseDamage());
            fragment.setDeltaMovement(velocity.scale(FRAGMENT_SPEED).add(spread));

            fragment.setAttached(
                AMMO,
                ammo(arrow).copy()
            );
            fragment.setAttached(
                FRAGMENT,
                Unit.INSTANCE
            );

            if (struck != null) {
                ((AbstractArrowAccessor) fragment).mmsWeapons$ignoreEntities(IntOpenHashSet.of(struck.getId()));
            }

            level.addFreshEntity(fragment);
        }
    }

    private static void burst(ServerLevel level, AbstractArrow arrow, ItemStack ammo) {
        level.sendParticles(
            new ItemParticleOption(
                ParticleTypes.ITEM,
                ammo.getItem()
            ),
            arrow.getX(),
            arrow.getY(),
            arrow.getZ(),
            HIT_PARTICLES,
            0.0,
            0.0,
            0.0,
            0.1
        );

        if (ammo.is(Items.RESIN_CLUMP) && !arrow.hasAttached(SPLASHED)) {
            arrow.setAttached(
                SPLASHED,
                Unit.INSTANCE
            );

            splash(
                level,
                arrow
            );
        }
    }

    private static void splash(ServerLevel level, AbstractArrow arrow) {
        AreaEffectCloud cloud = new AreaEffectCloud(
            level,
            arrow.getX(),
            arrow.getY(),
            arrow.getZ()
        );

        if (arrow.getOwner() instanceof LivingEntity owner) {
            cloud.setOwner(owner);
        }

        cloud.setRadius(CLOUD_RADIUS);
        cloud.setRadiusOnUse(-0.5F);
        cloud.setDuration(CLOUD_TICKS);
        cloud.setWaitTime(0);
        cloud.setRadiusPerTick(-CLOUD_RADIUS / CLOUD_TICKS);
        cloud.addEffect(
            new MobEffectInstance(
                MobEffects.SLOWNESS,
                CLOUD_TICKS,
                SLOWNESS_AMPLIFIER
            )
        );

        level.addFreshEntity(cloud);
    }

    private static boolean bounces(AbstractArrow arrow, BlockHitResult hit) {
        Vec3 velocity = arrow.getDeltaMovement();

        return velocity.dot(hit.getDirection().getUnitVec3()) < 0.0
            && (hit.getDirection() != Direction.UP || velocity.y < REST_SPEED);
    }

    private static Vec3 reflect(Vec3 velocity, Direction face) {
        Direction.Axis axis = face.getAxis();

        return velocity
            .with(
                axis,
                -velocity.get(axis)
            )
            .scale(BOUNCE_SPEED);
    }

    private static boolean isBowEnchantment(Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.POWER)
            || enchantment.is(Enchantments.PUNCH)
            || enchantment.is(Enchantments.MULTISHOT);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(
            "mms_weapons",
            path
        );
    }
}
