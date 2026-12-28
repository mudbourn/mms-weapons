package info.mudbourn.mmsweapons.throwable;

import info.mudbourn.mmsweapons.MmsSounds;
import info.mudbourn.mmsweapons.WeaponAdvancements;
import info.mudbourn.mmsweapons.material.VoidCharge;
import info.mudbourn.mmsweapons.throwable.sickle.ThrownSickleEntity;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

public final class MmsThrowables {

    private MmsThrowables() {
    }

    public static final TagKey<Item> THROWABLE_WEAPONS =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mms_weapons", "throwable_weapons"));

    public static final TagKey<Item> MACE_SMASH_WEAPONS =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mms_weapons", "mace_smash_weapons"));

    private static final Identifier THROWN_WEAPON_ID =
            Identifier.fromNamespaceAndPath("mms_weapons", "thrown_weapon");

    public static final ResourceKey<EntityType<?>> THROWN_WEAPON_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, THROWN_WEAPON_ID);

    public static final EntityType<ThrownWeaponEntity> THROWN_WEAPON =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    THROWN_WEAPON_KEY,
                    EntityType.Builder.<ThrownWeaponEntity>of(ThrownWeaponEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .eyeHeight(0.13F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build(THROWN_WEAPON_KEY));

    private static final ResourceKey<EntityType<?>> THROWN_SICKLE_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("mms_weapons", "thrown_sickle"));

    public static final EntityType<ThrownSickleEntity> THROWN_SICKLE =
            Registry.register(
                    BuiltInRegistries.ENTITY_TYPE,
                    THROWN_SICKLE_KEY,
                    EntityType.Builder.<ThrownSickleEntity>of(ThrownSickleEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build(THROWN_SICKLE_KEY));

    public static final int THROW_THRESHOLD_TIME = 10;

    public static final int FULL_CHARGE_TIME = 20;

    public static final float PROJECTILE_SHOOT_POWER = 2.3F;

    private static final float MACE_SHOOT_POWER = 0.95F;

    private static final int WEIGHT_THRESHOLD_TICKS = 6;

    private static final int WEIGHT_CHARGE_TICKS = 10;

    private static final int WEIGHT_DURABILITY_COST = 2;

    private static final double BASE_GRAVITY = 0.05;

    private static final double WEIGHT_GRAVITY = 0.03;

    public static void register() {
    }

    public static boolean isThrowable(ItemStack stack) {
        return stack.is(THROWABLE_WEAPONS);
    }

    public static boolean canThrow(Player player, ItemStack stack) {
        if (!isThrowable(stack) || stack.nextDamageWillBreak()) {
            return false;
        }
        return EnchantmentHelper.getTridentSpinAttackStrength(stack, player) <= 0.0F || player.isInWaterOrRain();
    }

    public static void throwWeapon(ServerPlayer player, ItemStack stack) {
        ServerLevel level = player.level();
        float riptide = EnchantmentHelper.getTridentSpinAttackStrength(stack, player);
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        stack.hurtWithoutBreaking(throwDurabilityCost(stack), player);

        if (riptide == 0.0F) {
            WeaponAdvancements.THROW_SPEAR.grant(player);

            VoidCharge.activate(
                player,
                stack,
                80
            );
            ItemStack thrown = stack.consumeAndReturn(1, player);
            ThrownWeaponEntity weapon = Projectile.spawnProjectileFromRotation(
                    ThrownWeaponEntity::new, level, thrown, player,
                    0.0F, shootPower(thrown), 1.0F);
            weapon.setChargeScale(1.0F);

            weapon.setDamageBonus(SeaKingsOmen.throwBonus(
                player,
                thrown
            ));

            if (player.hasInfiniteMaterials()) {
                weapon.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }

            level.playSound(
                null,
                weapon,
                MmsSounds.WEAPON_THROW,
                SoundSource.PLAYERS,
                1.0F,
                throwPitch(thrown)
            );

            return;
        }

        float yaw = player.getYRot();
        float pitch = player.getXRot();
        float x = -Mth.sin(yaw * (float) (Math.PI / 180.0)) * Mth.cos(pitch * (float) (Math.PI / 180.0));
        float y = -Mth.sin(pitch * (float) (Math.PI / 180.0));
        float z = Mth.cos(yaw * (float) (Math.PI / 180.0)) * Mth.cos(pitch * (float) (Math.PI / 180.0));
        float length = Mth.sqrt(x * x + y * y + z * z);
        player.push(x * riptide / length, y * riptide / length, z * riptide / length);
        player.startAutoSpinAttack(20, 8.0F, stack);
        if (player.onGround()) {
            player.move(MoverType.SELF, new Vec3(0.0, 1.1999999F, 0.0));
        }
        player.syncVelocity = true;

        level.playSound(
            null,
            player,
            riptideSound(stack),
            SoundSource.PLAYERS,
            1.0F,
            1.0F
        );
    }

    private static SoundEvent riptideSound(ItemStack stack) {
        Holder<SoundEvent> sound = EnchantmentHelper
            .pickHighestLevel(
                stack,
                EnchantmentEffectComponents.TRIDENT_SOUND
            )
            .orElse(SoundEvents.TRIDENT_RIPTIDE_1);

        if (sound.value() == SoundEvents.TRIDENT_RIPTIDE_3.value()) {
            return MmsSounds.WEAPON_RIPTIDE_3;
        }

        if (sound.value() == SoundEvents.TRIDENT_RIPTIDE_2.value()) {
            return MmsSounds.WEAPON_RIPTIDE_2;
        }

        return MmsSounds.WEAPON_RIPTIDE_1;
    }

    public static float throwDamage(ItemStack stack) {
        float[] damage = {0.0F};
        stack.forEachModifier(EquipmentSlot.MAINHAND, (Holder<Attribute> attribute, AttributeModifier modifier) -> {
            if (attribute.is(Attributes.ATTACK_DAMAGE) && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                damage[0] += (float) modifier.amount();
            }
        });
        return Math.max(damage[0], 1.0F);
    }

    public static float throwDamage(ItemStack stack, float chargeScale) {
        float base = throwDamage(stack);
        float fullDraw = (base + 1.0F) * 1.25F;
        float t = Math.max(0.0F, Math.min(1.0F, chargeScale));
        return base + (fullDraw - base) * t;
    }

    public static boolean isHeavy(ItemStack stack) {
        return stack.is(MACE_SMASH_WEAPONS);
    }

    public static float weight(ItemStack stack) {
        if (!isHeavy(stack)) {
            return 0.0F;
        }
        return Hammers.handling(stack.getItem());
    }

    public static int throwThreshold(ItemStack stack) {
        return THROW_THRESHOLD_TIME + Math.round(weight(stack) * WEIGHT_THRESHOLD_TICKS);
    }

    public static float shootPower(ItemStack stack) {
        return Mth.lerp(weight(stack), PROJECTILE_SHOOT_POWER, MACE_SHOOT_POWER);
    }

    public static int throwDurabilityCost(ItemStack stack) {
        return 1 + Math.round(weight(stack) * WEIGHT_DURABILITY_COST);
    }

    public static double gravity(ItemStack stack) {
        return BASE_GRAVITY + weight(stack) * WEIGHT_GRAVITY;
    }

    public static float throwPitch(ItemStack stack) {
        return 1.0F - weight(stack) * 0.4F;
    }

    public static float chargeScale(ItemStack stack, int charge) {
        int threshold = throwThreshold(stack);
        int full = FULL_CHARGE_TIME + Math.round(weight(stack) * WEIGHT_CHARGE_TICKS);
        float t = (charge - threshold) / (float) (full - threshold);
        return Math.max(0.0F, Math.min(1.0F, t));
    }
}
