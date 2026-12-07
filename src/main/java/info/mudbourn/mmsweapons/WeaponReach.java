package info.mudbourn.mmsweapons;

import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.world.item.ItemStack;

/** A weapon's Better Combat attack range, so skills reach as far as the weapon's own swings. */
public final class WeaponReach {

    /** The range of a weapon with no Better Combat attributes, and of an empty hand. */
    public static final double DEFAULT = 3.0;

    private WeaponReach() {
    }

    public static double of(ItemStack stack) {
        WeaponAttributes attributes = stack.isEmpty() ? null : WeaponRegistry.getAttributes(stack);
        return attributes != null && attributes.attackRange() > 0.0 ? attributes.attackRange() : DEFAULT;
    }

    /** The weapon's range as a share of the default, never below 1. */
    public static double scale(ItemStack stack) {
        return Math.max(1.0, of(stack) / DEFAULT);
    }
}
