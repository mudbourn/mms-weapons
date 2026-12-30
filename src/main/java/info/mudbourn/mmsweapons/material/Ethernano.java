package info.mudbourn.mmsweapons.material;

import fr.factionbedrock.aerialhell.Registry.Misc.AerialHellRarities;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.List;
import java.util.Map;

final class Ethernano {

    private static final ResourceKey<CreativeModeTab> TAB = CreativeModeTabs.INGREDIENTS;
    private static final List<String> MAGIC = List.of(
        "arcane",
        "fire",
        "frost",
        "holy",
        "aqua",
        "terra",
        "wind"
    );

    private record Drop(int min, int max, int misses) {
    }

    private static final Map<ResourceKey<LootTable>, Drop> DROPS = Map.of(
        table("entities/lunatic_priest"), new Drop(4, 6, 0),
        table("chests/lunatic_treasure"), new Drop(1, 3, 0),
        table("chests/lunatic_chest"), new Drop(1, 2, 3)
    );

    private Ethernano() {
    }

    static void register() {
        Item[] shard = new Item[1];
        CompatWeapons.add(TAB, "prismatic_shard", p -> shard[0] = new Item(p.rarity(Rarity.RARE)));
        MAGIC.forEach(magic -> CompatWeapons.add(TAB, magic + "_prismatic_shard", p -> new Item(p.rarity(Rarity.RARE))));
        MAGIC.forEach(magic -> CompatWeapons.add(TAB, magic + "_ethernano", p -> new Item(p.rarity(AerialHellRarities.MYTHICAL).fireResistant())));

        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            Drop drop = DROPS.get(key);
            if (drop == null || !source.isBuiltin()) {
                return;
            }
            LootPool.Builder pool = LootPool.lootPool()
                .add(LootItem.lootTableItem(shard[0]).apply(SetItemCountFunction.setCount(ContextIntProviders.between(drop.min(), drop.max()))));
            if (drop.misses() > 0) {
                pool.add(EmptyLootItem.emptyItem().setWeight(drop.misses()));
            }
            table.withPool(pool);
        });
    }

    private static ResourceKey<LootTable> table(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("aerialhell", path));
    }
}
