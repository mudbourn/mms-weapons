package info.mudbourn.mmsweapons.aerial;

import com.github.thedeathlycow.frostiful.item.attribute.FrostResistanceComponent;
import com.github.thedeathlycow.frostiful.registry.FDataComponentTypes;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.world.item.Item;

final class PhoenixFrostResistance {

    private PhoenixFrostResistance() {
    }

    static void register() {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
            item -> PhoenixArmor.potency(item) > 0.0F,
            (builder, item) -> builder.set(
                FDataComponentTypes.FROST_RESISTANCE,
                resistance(item)
            )
        ));
    }

    private static FrostResistanceComponent resistance(Item item) {
        FrostResistanceComponent full = FrostResistanceComponent.PROTECTIVE;
        float potency = PhoenixArmor.potency(item);

        return new FrostResistanceComponent(
            full.frostResistanceMultiplier() * potency,
            full.environmentFrostResistanceMultiplier() * potency
        );
    }
}
