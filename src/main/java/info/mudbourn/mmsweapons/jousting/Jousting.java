package info.mudbourn.mmsweapons.jousting;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.AttackRange;

import java.util.Map;
import java.util.Set;

public final class Jousting {
    private static final Set<String> NAMESPACES = Set.of(
        "weaponsexpanded",
        "mms_weapons"
    );

    private static final String HALBERD = "_halberd";

    private static final String RAPIER = "_rapier";

    private static final Map<String, Item> SPEARS = Map.ofEntries(
        Map.entry(
            "wooden",
            Items.WOODEN_SPEAR
        ),
        Map.entry(
            "stone",
            Items.STONE_SPEAR
        ),
        Map.entry(
            "copper",
            Items.COPPER_SPEAR
        ),
        Map.entry(
            "golden",
            Items.GOLDEN_SPEAR
        ),
        Map.entry(
            "diamond",
            Items.DIAMOND_SPEAR
        ),
        Map.entry(
            "netherite",
            Items.NETHERITE_SPEAR
        ),
        Map.entry(
            "sky_wood",
            Items.WOODEN_SPEAR
        ),
        Map.entry(
            "stellar_stone",
            Items.STONE_SPEAR
        ),
        Map.entry(
            "azurite",
            Items.GOLDEN_SPEAR
        ),
        Map.entry(
            "magmatic_gel",
            Items.GOLDEN_SPEAR
        ),
        Map.entry(
            "obsidian",
            Items.DIAMOND_SPEAR
        ),
        Map.entry(
            "shadow",
            Items.DIAMOND_SPEAR
        ),
        Map.entry(
            "lunatic",
            Items.NETHERITE_SPEAR
        ),
        Map.entry(
            "volucite",
            Items.NETHERITE_SPEAR
        ),
        Map.entry(
            "phoenix",
            Items.NETHERITE_SPEAR
        ),
        Map.entry(
            "heavy",
            Items.NETHERITE_SPEAR
        )
    );

    private Jousting() {
    }

    public static void register() {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
            Jousting::jousts,
            (builder, item) -> {
                Item spear = spear(item);

                builder.set(
                    DataComponents.KINETIC_WEAPON,
                    spear.components().get(DataComponents.KINETIC_WEAPON)
                );

                builder.set(
                    DataComponents.USE_EFFECTS,
                    spear.components().get(DataComponents.USE_EFFECTS)
                );
            }
        ));
    }

    public static boolean jousts(Item item) {
        return isHalberd(item) || isRapier(item);
    }

    public static boolean isHalberd(Item item) {
        return named(
            item,
            HALBERD
        );
    }

    public static boolean isRapier(Item item) {
        return named(
            item,
            RAPIER
        );
    }

    public static AttackRange reach(Item item) {
        return spear(item).components().get(DataComponents.ATTACK_RANGE);
    }

    private static boolean named(
        Item item,
        String suffix
    ) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);

        return NAMESPACES.contains(id.getNamespace()) && id.getPath().endsWith(suffix);
    }

    private static Item spear(Item item) {
        String path = BuiltInRegistries.ITEM.getKey(item).getPath();

        String material = path.substring(
            0,
            path.lastIndexOf('_')
        );

        return SPEARS.getOrDefault(
            material,
            Items.IRON_SPEAR
        );
    }
}
