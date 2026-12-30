package info.mudbourn.mmsweapons.magic;

import java.util.Set;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Repairable;

public final class RobeRepair {

    private static final Set<String> WOOL_SETS = Set.of(
        "bards_rpg:troubadour_garb",
        "elemental_wizards_rpg:elemental",
        "elemental_wizards_rpg:kelp",
        "elemental_wizards_rpg:dripstone",
        "elemental_wizards_rpg:wind"
    );
    private static final Set<String> NETHERITE_SETS = Set.of(
        "bards_rpg:netherite_troubadour_garb",
        "bards_rpg:storyteller_garb",
        "elemental_wizards_rpg:netherite_kelp",
        "elemental_wizards_rpg:netherite_dripstone",
        "elemental_wizards_rpg:netherite_wind",
        "elemental_wizards_rpg:hurricane_robe",
        "elemental_wizards_rpg:mountain_robe",
        "elemental_wizards_rpg:ocean_robe"
    );

    private RobeRepair() {
    }

    public static void register() {
        DefaultItemComponentEvents.MODIFY.register(context -> {
            context.modify(item -> WOOL_SETS.contains(armorSet(item)), (builder, registries, item) ->
                builder.set(DataComponents.REPAIRABLE, new Repairable(registries.lookupOrThrow(Registries.ITEM).getOrThrow(ItemTags.WOOL))));
            context.modify(item -> NETHERITE_SETS.contains(armorSet(item)), (builder, registries, item) ->
                builder.set(DataComponents.REPAIRABLE, new Repairable(HolderSet.direct(Items.NETHERITE_INGOT.builtInRegistryHolder()))));
        });
    }

    private static String armorSet(Item item) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        String set = id.toString().replaceFirst("_(head|chest|legs|feet)$", "");
        return set.equals(id.toString()) ? "" : set;
    }
}
