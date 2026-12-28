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

import java.util.List;

public final class PhoenixArmor {

    private static final float FIRE_CUT_PER_PIECE = 0.15F;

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
            PhoenixArmor::matches,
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

        long pieces = SLOTS.stream()
            .filter(slot -> matches(wearer.getItemBySlot(slot).getItem()))
            .count();

        return 1.0F - FIRE_CUT_PER_PIECE * pieces;
    }

    private static boolean matches(Item item) {
        if (!item.components().has(DataComponents.EQUIPPABLE)) {
            return false;
        }

        Identifier id = BuiltInRegistries.ITEM.getKey(item);

        return switch (id.getNamespace()) {
            case "aerialhell" -> id.getPath().startsWith("arsonist_");
            case "mms_weapons" -> id.getPath().startsWith("heavy_phoenix_");
            default -> false;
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
