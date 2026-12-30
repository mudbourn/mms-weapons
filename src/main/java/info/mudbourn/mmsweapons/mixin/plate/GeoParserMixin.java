package info.mudbourn.mmsweapons.mixin.plate;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.rpg_foundation.armor_api.client.geo.GeoModel;
import net.rpg_foundation.armor_api.client.geo.GeoParser;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Arrays;

@Mixin(value = GeoParser.class, remap = false)
public abstract class GeoParserMixin {

    @Unique private static final float[] LIMB = {4.0F, 12.0F, 4.0F};
    @Unique private static final float SKIN_CLEARANCE = 0.3F;

    @ModifyReturnValue(
        method = "parseCube",
        at = @At("RETURN"))
    private static GeoModel.GeoCube mms$clearSkinLayer(GeoModel.GeoCube cube, JsonObject json, String bone, String file) {
        if (cube.inflate() != 0.0F || !Arrays.equals(
            cube.size(),
            LIMB)) return cube;

        return new GeoModel.GeoCube(
            cube.origin(),
            cube.size(),
            cube.uv(),
            SKIN_CLEARANCE,
            cube.mirror(),
            cube.pivot(),
            cube.rotation());
    }
}
