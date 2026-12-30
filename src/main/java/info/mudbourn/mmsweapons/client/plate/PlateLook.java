package info.mudbourn.mmsweapons.client.plate;

import net.minecraft.resources.Identifier;
import net.rpg_foundation.armor_api.client.GeoArmorRenderer;
import org.jspecify.annotations.Nullable;

public record PlateLook(Identifier trimMap, @Nullable Identifier ownMaterial, @Nullable Identifier ownPalette, GeoArmorRenderer renderer,
                        GeoArmorRenderer icon, @Nullable Identifier overlay) {
}
