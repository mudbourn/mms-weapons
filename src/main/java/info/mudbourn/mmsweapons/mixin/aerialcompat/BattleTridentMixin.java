package info.mudbourn.mmsweapons.mixin.aerialcompat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fr.factionbedrock.aerialhell.Item.Ability.AbilitySelector;
import fr.factionbedrock.aerialhell.Item.AerialHellItem;
import info.mudbourn.mmsweapons.throwable.SeaKingsOmen;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AerialHellItem.class)
public abstract class BattleTridentMixin {

    @ModifyExpressionValue(
        method = {
            "use",
            "appendAbilityDescriptionHoverText"
        },
        at = @At(
            value = "FIELD",
            target = "Lfr/factionbedrock/aerialhell/Item/AerialHellItem;abilitySelector:Lfr/factionbedrock/aerialhell/Item/Ability/AbilitySelector;"
        )
    )
    private AbilitySelector mmsWeapons$skillInstead(AbilitySelector selector) {
        return SeaKingsOmen.isTrident((Item) (Object) this) ? null : selector;
    }
}
