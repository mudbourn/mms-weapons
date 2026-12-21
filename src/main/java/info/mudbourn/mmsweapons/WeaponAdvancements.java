package info.mudbourn.mmsweapons;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;

public enum WeaponAdvancements {
    FOCUS_1,
    FOCUS_50,
    FOCUS_500,
    BARRAGE,
    WHIRLWIND,
    SHOCKWAVE,
    LAST_STAND,
    SHIELD_RAM,
    THROW_SICKLE,
    CHAINLINK,
    MACE_SMASH,
    GUARD_BREAK,
    THROW_SPEAR,
    HEADSHOT,
    CRAWL_SHOT,
    SPELL_SCHOOLS,
    TOME_CASTER,
    HEALED_UP,
    REVIVE_TEAMMATE;

    private final Identifier id = Identifier.fromNamespaceAndPath(
        "mms_gameplay",
        "combat/" + name().toLowerCase(Locale.ROOT)
    );

    public void grant(ServerPlayer player) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(this.id);

        if (advancement == null) return;

        PlayerAdvancements advancements = player.getAdvancements();

        for (String criterion : advancements.getOrStartProgress(advancement).getRemainingCriteria()) {
            advancements.award(
                advancement,
                criterion
            );
        }
    }

    public void grant(
        ServerPlayer player,
        String criterion
    ) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(this.id);

        if (advancement == null) return;

        player.getAdvancements().award(
            advancement,
            criterion
        );
    }
}
