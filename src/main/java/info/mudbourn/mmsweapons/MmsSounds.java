package info.mudbourn.mmsweapons;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class MmsSounds {

    // Tuna //
        public static final SoundEvent STONE_IMPACT = sound("stone_impact");

        public static final SoundEvent SWING_LEFT = sound("swing_left");

        public static final SoundEvent SWING_RIGHT = sound("swing_right");

        public static final SoundEvent SLAM = sound("slam");
    // END Tuna //

    // Focus //
        public static final SoundEvent BARRAGE_SWING = sound("barrage_swing");

        public static final SoundEvent WHIRLWIND_SWING = sound("whirlwind_swing");

        public static final SoundEvent FOCUS_CHARGE = sound("focus_charge");

        public static final SoundEvent FOCUS_EMPOWER = sound("focus_empower");

        public static final SoundEvent FOCUS_STUN = sound("focus_stun");
    // END Focus //

    // Void //
        public static final SoundEvent VOID_CHARGE = sound("void_charge");

        public static final SoundEvent VOID_OPEN = sound("void_open");

        public static final SoundEvent VOID_SNATCH = sound("void_snatch");
    // END Void //

    // Thrown Weapons //
        public static final SoundEvent WEAPON_THROW = sound("weapon_throw");

        public static final SoundEvent WEAPON_HIT = sound("weapon_hit");

        public static final SoundEvent WEAPON_LAND = sound("weapon_land");

        public static final SoundEvent WEAPON_RETURN = sound("weapon_return");

        public static final SoundEvent WEAPON_THUNDER = sound("weapon_thunder");

        public static final SoundEvent WEAPON_RIPTIDE_1 = sound("weapon_riptide_1");

        public static final SoundEvent WEAPON_RIPTIDE_2 = sound("weapon_riptide_2");

        public static final SoundEvent WEAPON_RIPTIDE_3 = sound("weapon_riptide_3");

        public static final SoundEvent TOMAHAWK_THROW = sound("tomahawk_throw");

        public static final SoundEvent TOMAHAWK_HIT = sound("tomahawk_hit");

        public static final SoundEvent SEA_KINGS_OMEN = sound("sea_kings_omen");
    // END Thrown Weapons //

    // Sickles //
        public static final SoundEvent SICKLE_THROW = sound("sickle_throw");

        public static final SoundEvent SICKLE_HIT = sound("sickle_hit");

        public static final SoundEvent SICKLE_LAND = sound("sickle_land");

        public static final SoundEvent SICKLE_RETURN = sound("sickle_return");
    // END Sickles //

    // Hammers //
        public static final SoundEvent HAMMER_SMASH = sound("hammer_smash");

        public static final SoundEvent HAMMER_SMASH_HEAVY = sound("hammer_smash_heavy");

        public static final SoundEvent HAMMER_SMASH_AIR = sound("hammer_smash_air");
    // END Hammers //

    // Chainlink //
        public static final SoundEvent CHAIN_THROW = sound("chain_throw");

        public static final SoundEvent CHAIN_HIT = sound("chain_hit");

        public static final SoundEvent CHAIN_LAND = sound("chain_land");

        public static final SoundEvent CHAIN_SLAM = sound("chain_slam");

        public static final SoundEvent CHAIN_REEL = sound("chain_reel");

        public static final SoundEvent CHAIN_RETURN = sound("chain_return");
    // END Chainlink //

    // Shields //
        public static final SoundEvent SHIELD_SWING = sound("shield_swing");

        public static final SoundEvent SHIELD_RAM = sound("shield_ram");

        public static final SoundEvent SHIELD_RAM_KNOCKBACK = sound("shield_ram_knockback");

        public static final SoundEvent SHIELD_RAM_BLOCK = sound("shield_ram_block");
    // END Shields //

    // Slingshots //
        public static final SoundEvent SHARD_BOUNCE = sound("shard_bounce");
    // END Slingshots //

    private MmsSounds() {}

    public static void register() {}

    private static SoundEvent sound(String path) {
        Identifier id = Identifier.fromNamespaceAndPath(
            "mms_weapons",
            path
        );

        return Registry.register(
            BuiltInRegistries.SOUND_EVENT,
            id,
            SoundEvent.createVariableRangeEvent(id)
        );
    }
}
