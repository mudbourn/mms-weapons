package info.mudbourn.mmsweapons.magic;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class MagicItems {

    public static final Item AQUA_STONE = register(
            "aqua_stone",
            Item::new,
            new Item.Properties());

    public static final Item TERRA_STONE = register(
            "terra_stone",
            Item::new,
            new Item.Properties());

    public static final Item STORM_STONE = register(
            "storm_stone",
            Item::new,
            new Item.Properties());

    public static final Item WARDEN_UPGRADE_CRYSTAL = crystal("warden_upgrade_crystal");

    public static final Item VIRTUOSO_UPGRADE_CRYSTAL = crystal("virtuoso_upgrade_crystal");

    private MagicItems() {
    }

    public static void register() {
    }

    private static Item crystal(String name) {
        return register(
                name,
                properties -> new UpgradeCrystalItem(
                        properties,
                        "item.mrpg_lib.upgrade_crystal." + name.replace(
                                "_upgrade_crystal",
                                "") + ".applies_to"),
                new Item.Properties()
                        .rarity(Rarity.EPIC)
                        .fireResistant());
    }

    private static Item register(
            String name,
            Function<Item.Properties, Item> factory,
            Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM,
                Magic.id(name));

        return Registry.register(
                BuiltInRegistries.ITEM,
                key,
                factory.apply(properties.setId(key)));
    }
}
