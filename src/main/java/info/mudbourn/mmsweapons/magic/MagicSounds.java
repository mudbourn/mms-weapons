package info.mudbourn.mmsweapons.magic;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class MagicSounds {

    public record Entry(
            Identifier id,
            SoundEvent soundEvent) {
    }

    public static final Entry AIR_MAGIC_CAST_1 = register("air_magic_cast1");

    public static final Entry AIR_MAGIC_IMPACT_1 = register("air_magic_impact1");

    public static final Entry AIR_MAGIC_IMPACT_2 = register("air_magic_impact2");

    public static final Entry AIR_MAGIC_IMPACT_3 = register("air_magic_impact3");

    public static final Entry EARTH_MAGIC_CAST_1 = register("earth_magic_cast1");

    public static final Entry EARTH_MAGIC_IMPACT_1 = register("earth_magic_impact1");

    public static final Entry EARTH_MAGIC_IMPACT_2 = register("earth_magic_impact2");

    public static final Entry WATER_MAGIC_IMPACT_1 = register("water_magic_impact1");

    public static final Entry WATER_RELEASE_1 = register("water_release_1");

    public static final Entry LIGHTNING_THUNDER = register("lightning_thunder");

    public static final Entry LIGHTNING_STRIKE = register("lightning_strike");

    private MagicSounds() {
    }

    public static void register() {
    }

    private static Entry register(String name) {
        Identifier id = Magic.id(name);

        SoundEvent event = SoundEvent.createVariableRangeEvent(id);

        Registry.register(
                BuiltInRegistries.SOUND_EVENT,
                id,
                event);

        return new Entry(
                id,
                event);
    }
}
