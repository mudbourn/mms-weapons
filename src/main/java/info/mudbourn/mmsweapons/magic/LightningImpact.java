package info.mudbourn.mmsweapons.magic;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.event.SpellHandlers;
import net.spell_engine.internals.SpellExecution;

import net.spell_power.api.SpellPower;

public final class LightningImpact implements SpellHandlers.CustomImpact {

    @Override
    public SpellHandlers.ImpactResult onSpellImpact(
            Holder<Spell> spell,
            SpellPower.Result powerResult,
            LivingEntity caster,
            Entity target,
            SpellExecution.ImpactContext context) {
        if (target instanceof LivingEntity living && living.level() instanceof ServerLevel level) {
            MagicLightningEntity.spawn(
                    level,
                    Vec3.atBottomCenterOf(living.blockPosition()),
                    caster);
        }

        return new SpellHandlers.ImpactResult(
                true,
                false);
    }
}
