package info.mudbourn.mmsweapons.aerial;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;

import java.util.List;

public final class PhoenixArmor {

    private static final float FIRE_CUT_PER_PIECE = 0.15F;
    private static final float PURE_POTENCY = 1.0F;
    private static final float ETHERNANO_POTENCY = 0.5F;

    private static final List<EquipmentSlot> SLOTS = List.of(
        EquipmentSlot.HEAD,
        EquipmentSlot.CHEST,
        EquipmentSlot.LEGS,
        EquipmentSlot.FEET
    );

    private PhoenixArmor() {
    }

    static void register() {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
            item -> potency(item) == PURE_POTENCY,
            (builder, item) -> builder.set(
                DataComponents.ATTRIBUTE_MODIFIERS,
                withoutLongerBurning(item)
            )
        ));
    }

    public static float fireMultiplier(LivingEntity wearer, DamageSource source) {
        if (!source.is(DamageTypeTags.IS_FIRE)) {
            return 1.0F;
        }

        float worn = 0.0F;

        for (EquipmentSlot slot : SLOTS) {
            worn += potency(wearer.getItemBySlot(slot).getItem());
        }

        return 1.0F - FIRE_CUT_PER_PIECE * worn;
    }

    static float potency(Item item) {
        Equippable equippable = item.components().get(DataComponents.EQUIPPABLE);

        if (equippable == null || equippable.slot().getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
            return 0.0F;
        }

        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        String path = id.getPath();

        return switch (id.getNamespace()) {
            case "aerialhell" -> path.startsWith("arsonist_") ? PURE_POTENCY : 0.0F;
            case "mms_weapons" -> {
                if (path.startsWith("heavy_phoenix_")) yield PURE_POTENCY;

                yield path.startsWith("phoenix_") ? ETHERNANO_POTENCY : 0.0F;
            }
            default -> 0.0F;
        };
    }

    private static ItemAttributeModifiers withoutLongerBurning(Item item) {
        ItemAttributeModifiers own = item.components().getOrDefault(
            DataComponents.ATTRIBUTE_MODIFIERS,
            ItemAttributeModifiers.EMPTY
        );

        return new ItemAttributeModifiers(
            own.modifiers()
                .stream()
                .filter(entry -> !entry.attribute().equals(Attributes.BURNING_TIME))
                .toList()
        );
    }
}
