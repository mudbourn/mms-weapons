package info.mudbourn.mmsweapons.magic;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

import net.spell_engine.internals.target.EntityRelations;
import net.spell_engine.internals.target.SpellTarget;

public final class AllyHelper {

    private static final int MAX_OWNER_DEPTH = 4;

    private AllyHelper() {
    }

    public static boolean canHurt(
            Entity attacker,
            Entity target) {
        if (target == null
                || target.isSpectator()
                || target instanceof Player player && player.isCreative()) {
            return false;
        }

        Entity source = resolveOwner(attacker);

        Entity victim = resolveOwner(target);

        if (source == null) {
            return true;
        }

        if (source == victim
                || source == target
                || isTeammate(
                        source,
                        target)
                || isTeammate(
                        source,
                        victim)) {
            return false;
        }

        if (source instanceof Mob mob && (mob.getTarget() == target || mob.getTarget() == victim)) {
            return true;
        }

        if (source instanceof Mob && victim instanceof Mob) {
            return isHostile(source) != isHostile(victim);
        }

        Boolean allowed = askSpellEngine(
                source,
                target,
                SpellTarget.Intent.HARMFUL);

        return allowed == null || allowed;
    }

    public static boolean canHelp(
            Entity caster,
            Entity target) {
        if (target == null) {
            return false;
        }

        Entity source = resolveOwner(caster);

        Entity beneficiary = resolveOwner(target);

        if (source == null) {
            return false;
        }

        if (source == beneficiary
                || source == target
                || isTeammate(
                        source,
                        target)
                || isTeammate(
                        source,
                        beneficiary)) {
            return true;
        }

        Boolean allowed = askSpellEngine(
                source,
                target,
                SpellTarget.Intent.HELPFUL);

        if (allowed != null) {
            return allowed;
        }

        return source instanceof Mob && beneficiary instanceof Mob && isHostile(source) == isHostile(beneficiary)
                || source instanceof Player && beneficiary instanceof Player;
    }

    private static Entity resolveOwner(Entity entity) {
        Entity current = entity;

        for (int depth = 0; current != null && depth < MAX_OWNER_DEPTH; depth++) {
            Entity next = directOwner(current);

            if (next == null || next == current) {
                break;
            }

            current = next;
        }

        return current;
    }

    private static Entity directOwner(Entity entity) {
        if (entity instanceof TraceableEntity traceable) {
            return traceable.getOwner();
        }

        if (entity instanceof OwnableEntity ownable) {
            return ownable.getOwner();
        }

        return null;
    }

    private static boolean isHostile(Entity entity) {
        return entity instanceof Enemy;
    }

    private static boolean isTeammate(
            Entity first,
            Entity second) {
        return first != null && second != null && first.isAlliedTo(second);
    }

    private static Boolean askSpellEngine(
            Entity source,
            Entity target,
            SpellTarget.Intent intent) {
        if (!(source instanceof LivingEntity livingSource)) {
            return null;
        }

        return EntityRelations.actionAllowed(
                SpellTarget.FocusMode.DIRECT,
                intent,
                livingSource,
                target);
    }
}
