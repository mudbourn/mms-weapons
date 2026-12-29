package info.mudbourn.mmsweapons.bard;

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class BardRecipes {

    private BardRecipes() {
    }

    public static void register() {
        FabricLoader.getInstance().getModContainer("mms_weapons").ifPresent(mod -> ResourceLoader.registerBuiltinPack(
            Identifier.fromNamespaceAndPath("mms_weapons", "bard_recipes"),
            mod,
            Component.literal("MMS Bard Recipes"),
            PackActivationType.ALWAYS_ENABLED
        ));
    }
}
