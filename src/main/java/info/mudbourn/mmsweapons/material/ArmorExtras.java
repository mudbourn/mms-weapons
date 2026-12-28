package info.mudbourn.mmsweapons.material;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class ArmorExtras {

    private ArmorExtras() {
    }

    public static ItemAttributeModifiers add(ItemAttributeModifiers own, ItemAttributeModifiers original) {
        ItemAttributeModifiers.Builder rebuilt = ItemAttributeModifiers.builder();

        own.modifiers().forEach(entry -> add(rebuilt, entry));

        original.modifiers()
            .stream()
            .filter(entry -> !isBase(entry) && !has(own, entry))
            .forEach(entry -> add(rebuilt, entry));

        return rebuilt.build();
    }

    private static void add(ItemAttributeModifiers.Builder builder, ItemAttributeModifiers.Entry entry) {
        builder.add(
            entry.attribute(),
            entry.modifier(),
            entry.slot()
        );
    }

    private static boolean isBase(ItemAttributeModifiers.Entry entry) {
        return entry.attribute().equals(Attributes.ARMOR)
            || entry.attribute().equals(Attributes.ARMOR_TOUGHNESS)
            || entry.attribute().equals(Attributes.KNOCKBACK_RESISTANCE);
    }

    private static boolean has(ItemAttributeModifiers own, ItemAttributeModifiers.Entry entry) {
        return own.modifiers()
            .stream()
            .anyMatch(mine -> mine.attribute().equals(entry.attribute()));
    }
}
