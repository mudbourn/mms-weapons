package info.mudbourn.mmsweapons.magic;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.event.SpellHandlers;
import net.spell_engine.internals.SpellExecution;

import net.spell_power.api.SpellPower;

public final class TremblingImpact implements SpellHandlers.CustomImpact {

    private static final double RANGE = 1.0;
    private static final double LIFT = 0.2;

    @Override
    public SpellHandlers.ImpactResult onSpellImpact(
            Holder<Spell> spell,
            SpellPower.Result powerResult,
            LivingEntity caster,
            Entity target,
            SpellExecution.ImpactContext context) {
        if (target instanceof LivingEntity living && living.onGround()) {
            double offsetX = (living.getRandom().nextDouble() * 2.0 - 1.0) * RANGE;

            double offsetZ = (living.getRandom().nextDouble() * 2.0 - 1.0) * RANGE;

            living.setDeltaMovement(living.getDeltaMovement().add(
                    offsetX,
                    LIFT,
                    offsetZ));

            living.needsSync = true;
        }

        return new SpellHandlers.ImpactResult(
                true,
                false);
    }
}
