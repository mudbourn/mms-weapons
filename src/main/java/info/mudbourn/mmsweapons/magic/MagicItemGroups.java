package info.mudbourn.mmsweapons.magic;

import java.util.List;

import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class MagicItemGroups {

    public static final ResourceKey<CreativeModeTab> ARMORY_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Magic.id("armory"));

    public static final ResourceKey<CreativeModeTab> ARSENAL_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Magic.id("arsenal"));

    private MagicItemGroups() {
    }

    public static void register() {
        if (!FabricLoader.getInstance().isModLoaded("bards_rpg")
                && !FabricLoader.getInstance().isModLoaded("elemental_wizards_rpg")) {
            return;
        }

        register(
                ARMORY_KEY,
                "itemGroup.mrpg_lib.armory",
                List.of(
                        "bards_rpg:storyteller_garb_head",
                        "elemental_wizards_rpg:ocean_robe_head"),
                Items.NETHERITE_CHESTPLATE);

        register(
                ARSENAL_KEY,
                "itemGroup.mrpg_lib.arsenal",
                List.of(
                        "bards_rpg:unique_rapier_0",
                        "elemental_wizards_rpg:unique_staff_1"),
                Items.NETHERITE_SWORD);
    }

    private static void register(
            ResourceKey<CreativeModeTab> key,
            String title,
            List<String> icons,
            Item fallback) {
        CreativeModeTab tab = new CreativeModeTab.Builder(
                CreativeModeTab.Row.TOP,
                -1)
                .icon(() -> icon(
                        icons,
                        fallback))
                .title(Component.translatable(title))
                .build();

        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                key,
                tab);
    }

    private static ItemStack icon(
            List<String> ids,
            Item fallback) {
        for (String id : ids) {
            Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(id));

            if (item != Items.AIR) {
                return new ItemStack(item);
            }
        }

        return new ItemStack(fallback);
    }
}
