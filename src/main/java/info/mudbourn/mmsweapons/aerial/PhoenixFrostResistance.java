package info.mudbourn.mmsweapons.aerial;

import com.github.thedeathlycow.frostiful.item.attribute.FrostResistanceComponent;
import com.github.thedeathlycow.frostiful.registry.FDataComponentTypes;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.Equippable;

final class PhoenixFrostResistance {

    private PhoenixFrostResistance() {
    }

    static void register() {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
            PhoenixFrostResistance::matches,
            (builder, item) -> builder.set(
                FDataComponentTypes.FROST_RESISTANCE,
                FrostResistanceComponent.PROTECTIVE
            )
        ));
    }

    private static boolean matches(Item item) {
        Equippable equippable = item.components().get(DataComponents.EQUIPPABLE);

        if (equippable == null || equippable.slot().getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
            return false;
        }

        Identifier id = BuiltInRegistries.ITEM.getKey(item);

        return switch (id.getNamespace()) {
            case "aerialhell" -> id.getPath().startsWith("arsonist_");
            case "mms_weapons" -> id.getPath().contains("phoenix_");
            default -> false;
        };
    }
}
