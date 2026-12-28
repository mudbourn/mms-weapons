package info.mudbourn.mmsweapons.throwable;

import info.mudbourn.mmsweapons.MmsSounds;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class SeaKingsOmen {

    public static final Identifier TRIDENT = Identifier.fromNamespaceAndPath(
        "aerialhell",
        "forgotten_battle_trident"
    );

    private static final int OMEN_TICKS = 300;
    private static final float THROW_BONUS = 1.2F;

    private static final Map<UUID, Long> OMEN_UNTIL = new ConcurrentHashMap<>();

    private SeaKingsOmen() {}

    public static boolean isTrident(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).equals(TRIDENT);
    }

    public static boolean isTrident(ItemStack stack) {
        return isTrident(stack.getItem());
    }

    public static void start(ServerPlayer player) {
        ServerLevel level = player.level();

        player.addEffect(new MobEffectInstance(
            MobEffects.WATER_BREATHING,
            OMEN_TICKS
        ));

        player.addEffect(new MobEffectInstance(
            MobEffects.SATURATION,
            OMEN_TICKS
        ));

        player.addEffect(new MobEffectInstance(
            MobEffects.SPEED,
            OMEN_TICKS
        ));

        player.addEffect(new MobEffectInstance(
            MobEffects.STRENGTH,
            OMEN_TICKS
        ));

        OMEN_UNTIL.put(
            player.getUUID(),
            level.getGameTime() + OMEN_TICKS
        );

        level.playSound(
            null,
            player,
            MmsSounds.SEA_KINGS_OMEN,
            SoundSource.PLAYERS,
            1.0F,
            1.0F
        );

        level.sendParticles(
            ParticleTypes.SPLASH,
            player.getX(),
            player.getY(0.6),
            player.getZ(),
            40,
            0.5,
            0.7,
            0.5,
            0.2
        );
    }

    public static float throwBonus(
        Entity thrower,
        ItemStack stack
    ) {
        Long until = OMEN_UNTIL.get(thrower.getUUID());

        if (until == null || !isTrident(stack)) return 1.0F;

        if (thrower.level().getGameTime() < until) return THROW_BONUS;

        OMEN_UNTIL.remove(thrower.getUUID());
        return 1.0F;
    }
}
