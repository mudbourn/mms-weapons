package info.mudbourn.mmsweapons;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.Map;
import java.util.Set;

public final class WeaponTuning {

    private static final double BASE_ATTACK_SPEED = 4.0;

    private static final double HEAVY_SWING_ATTACK_SPEED = -3.45;

    private static final double ANCHOR_ATTACK_SPEED = -3.5745;

    private static final double TUNA_KNOCKBACK_BONUS = 0.5;

    private static final double ANCHOR_KNOCKBACK_BONUS = 1.5;

    private static final double BASE_ATTACK_DAMAGE = 1.0;

    private static final Identifier ANCHOR = Identifier.fromNamespaceAndPath("bountiful-fish", "anchor");
    private static final Identifier LARGE_TUNA = Identifier.fromNamespaceAndPath("bountiful-fish", "large_tuna");

    private static final Map<Identifier, Double> ATTACK_DAMAGE = Map.of(
            ANCHOR, 16.0,
            LARGE_TUNA, 10.0);

    private static final double HATCHET_ATTACK_SPEED = 1.5;

    private static final Set<String> COMPAT_WEAPON_MODS = Set.of(
        "mms_weapons",
        "weaponsexpanded"
    );

    private static final double ENDERSOUL_HAND_ATTACK_SPEED = -1.5;

    private static final double LONGBOW_RANGED_DAMAGE = 12.0;

    private static final int SLINGSHOT_DURABILITY = 384;

    private static final Identifier ENDERSOUL_HAND =
            Identifier.fromNamespaceAndPath("mutantmonsters", "endersoul_hand");
    private static final Identifier LONGBOW =
            Identifier.fromNamespaceAndPath("expanded_weaponry", "longbow");
    private static final Identifier SLINGSHOT = Identifier.fromNamespaceAndPath(
        "expanded_weaponry",
        "slingshot"
    );

    private static final Identifier RANGED_DAMAGE_ATTRIBUTE =
            Identifier.fromNamespaceAndPath("kielsonsapi", "ranged_damage");

    private static final Identifier SWING_COOLDOWN_ID =
            Identifier.fromNamespaceAndPath("mms_weapons", "heavy_swing_cooldown");
    private static final Identifier KNOCKBACK_ID =
            Identifier.fromNamespaceAndPath("mms_weapons", "tuna_knockback");
    private static final Identifier DAMAGE_ID =
            Identifier.fromNamespaceAndPath("mms_weapons", "weapon_damage");

    private WeaponTuning() {}

    public static void register() {
        DefaultItemComponentEvents.MODIFY.register(context -> {
            context.modify(WeaponTuning::isHeavySwinger, (builder, item) -> {
                ItemAttributeModifiers.Builder rebuilt = ItemAttributeModifiers.builder();

                Double damage = ATTACK_DAMAGE.get(BuiltInRegistries.ITEM.getKey(item));

                for (ItemAttributeModifiers.Entry entry : currentModifiers(item).modifiers()) {
                    boolean replaced = entry.attribute().equals(Attributes.ATTACK_SPEED)
                            || (damage != null && entry.attribute().equals(Attributes.ATTACK_DAMAGE));
                    if (!replaced) {
                        rebuilt.add(entry.attribute(), entry.modifier(), entry.slot());
                    }
                }

                if (damage != null) {
                    rebuilt.add(Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(DAMAGE_ID, damage - BASE_ATTACK_DAMAGE,
                                    AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND);
                }

                rebuilt.add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(SWING_COOLDOWN_ID,
                                is(item, ANCHOR) ? ANCHOR_ATTACK_SPEED : HEAVY_SWING_ATTACK_SPEED,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND);

                if (is(item, LARGE_TUNA) || is(item, ANCHOR)) {
                    rebuilt.add(Attributes.ATTACK_KNOCKBACK,
                            new AttributeModifier(KNOCKBACK_ID,
                                    is(item, ANCHOR) ? ANCHOR_KNOCKBACK_BONUS : TUNA_KNOCKBACK_BONUS,
                                    AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND);
                }

                builder.set(DataComponents.ATTRIBUTE_MODIFIERS, rebuilt.build());
            });

            context.modify(item -> is(item, ENDERSOUL_HAND), (builder, item) ->
                    builder.set(DataComponents.ATTRIBUTE_MODIFIERS,
                            replacing(item, Attributes.ATTACK_SPEED,
                                    new AttributeModifier(SWING_COOLDOWN_ID, ENDERSOUL_HAND_ATTACK_SPEED,
                                            AttributeModifier.Operation.ADD_VALUE),
                                    EquipmentSlotGroup.MAINHAND)));

            context.modify(
                WeaponTuning::isHatchet,
                (builder, item) -> builder.set(
                    DataComponents.ATTRIBUTE_MODIFIERS,
                    replacing(
                        item,
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(
                            Item.BASE_ATTACK_SPEED_ID,
                            HATCHET_ATTACK_SPEED - BASE_ATTACK_SPEED,
                            AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                    )
                )
            );

            BuiltInRegistries.ATTRIBUTE.get(RANGED_DAMAGE_ATTRIBUTE).ifPresent(rangedDamage ->
                    context.modify(item -> is(item, LONGBOW), (builder, item) ->
                            builder.set(DataComponents.ATTRIBUTE_MODIFIERS,
                                    replacing(item, rangedDamage,
                                            new AttributeModifier(DAMAGE_ID, LONGBOW_RANGED_DAMAGE,
                                                    AttributeModifier.Operation.ADD_VALUE),
                                            EquipmentSlotGroup.HAND))));

            context.modify(
                item -> is(item, SLINGSHOT),
                (builder, item) -> builder.set(
                    DataComponents.MAX_DAMAGE,
                    SLINGSHOT_DURABILITY
                )
            );

            BlocksAttacks shieldBlocking = Items.SHIELD.components().get(DataComponents.BLOCKS_ATTACKS);
            if (shieldBlocking != null) {
                context.modify(WeaponTuning::blocksAttacks,
                        (builder, item) -> builder.set(DataComponents.BLOCKS_ATTACKS,
                                info.mudbourn.mmsweapons.shieldbash.ShieldWeapons.weaponGuard(item, shieldBlocking)));
            }
        });
    }

    private static ItemAttributeModifiers replacing(Item item,
                                                    Holder<Attribute> attribute,
                                                    AttributeModifier replacement,
                                                    EquipmentSlotGroup slot) {
        ItemAttributeModifiers.Builder rebuilt = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry entry : currentModifiers(item).modifiers()) {
            if (!entry.attribute().equals(attribute)) {
                rebuilt.add(entry.attribute(), entry.modifier(), entry.slot());
            }
        }
        rebuilt.add(attribute, replacement, slot);
        return rebuilt.build();
    }

    private static ItemAttributeModifiers currentModifiers(Item item) {
        ItemAttributeModifiers current = item.components().get(DataComponents.ATTRIBUTE_MODIFIERS);
        return current == null ? ItemAttributeModifiers.EMPTY : current;
    }

    public static boolean blocksAttacks(Item item) {
        return isGlaive(item) || isBlockingSword(item) || is(item, LARGE_TUNA);
    }

    public static boolean isHatchet(Item item) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);

        return COMPAT_WEAPON_MODS.contains(id.getNamespace()) && id.getPath().endsWith("_hatchet");
    }

    private static boolean isBlockingSword(Item item) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        String path = id.getPath();
        return switch (id.getNamespace()) {
            case "weaponsexpanded" -> path.endsWith("_katana") || path.endsWith("_longsword");
            case "expanded_weaponry" -> path.endsWith("_greatsword");
            default -> false;
        };
    }

    private static boolean isHeavySwinger(Item item) {
        return is(item, ANCHOR) || is(item, LARGE_TUNA);
    }

    private static boolean isGlaive(Item item) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        return "basicweapons".equals(id.getNamespace()) && id.getPath().endsWith("_glaive");
    }

    private static boolean is(Item item, Identifier id) {
        return id.equals(BuiltInRegistries.ITEM.getKey(item));
    }
}
