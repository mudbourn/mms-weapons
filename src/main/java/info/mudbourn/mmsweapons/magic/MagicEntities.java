package info.mudbourn.mmsweapons.magic;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class MagicEntities {

    public static final EntityType<MagicLightningEntity> FRIENDLY_LIGHTNING = register(
            "friendly_lightning",
            EntityType.Builder.<MagicLightningEntity>of(
                    MagicLightningEntity::new,
                    MobCategory.MISC)
                    .sized(
                            0.0F,
                            0.0F)
                    .clientTrackingRange(16)
                    .updateInterval(Integer.MAX_VALUE));

    private MagicEntities() {
    }

    public static void register() {
    }

    private static <T extends Entity> EntityType<T> register(
            String name,
            EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(
                Registries.ENTITY_TYPE,
                Magic.id(name));

        return Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                key,
                builder.build(key));
    }
}
