package info.mudbourn.mmsweapons.mixin.spellengine;

import net.bettercombat.BetterCombatMod;
import net.minecraft.server.MinecraftServer;
import net.spell_engine.internals.container.SpellAssignments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpellAssignments.class)
public abstract class SpellAssignmentsMixin {

    @Inject(method = "load", at = @At("HEAD"))
    private static void mmsWeapons$loadWeaponAttributes(MinecraftServer server, CallbackInfo ci) {
        BetterCombatMod.loadWeaponAttributes(server);
    }
}
