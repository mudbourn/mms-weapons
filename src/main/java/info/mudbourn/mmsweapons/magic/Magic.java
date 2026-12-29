package info.mudbourn.mmsweapons.magic;

import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.resources.Identifier;

public final class Magic {

    public static final String NAMESPACE = "mrpg_lib";

    private Magic() {
    }

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(
                NAMESPACE,
                name);
    }

    public static boolean active() {
        return FabricLoader.getInstance().isModLoaded("spell_engine")
                && FabricLoader.getInstance().isModLoaded("spell_power");
    }

    public static void register() {
        MoreSpellParticles.register();

        MagicSounds.register();

        MagicItems.register();

        MagicItemGroups.register();

        MagicEntities.register();

        MagicImpacts.register();
    }
}
