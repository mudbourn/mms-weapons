package info.mudbourn.mmsweapons.magic;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.spell_engine.api.spell.ExternalSpellSchools;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.event.SpellHandlers;
import net.spell_engine.fx.ParticleHelper;
import net.spell_engine.fx.ReleaseFx;
import net.spell_engine.internals.SpellExecution;
import net.spell_engine.internals.container.SpellContainerSource;
import net.spell_engine.internals.delivery.CloudPlacer;
import net.spell_engine.internals.delivery.ProjectileLauncher;
import net.spell_engine.internals.impact.SpellImpacts;
import net.spell_engine.internals.target.SpellIntents;
import net.spell_engine.internals.target.SpellTarget;
import net.spell_engine.utils.SoundHelper;
import net.spell_engine.utils.TargetHelper;
import net.spell_engine.utils.WorldScheduler;

import net.spell_power.api.SpellPower;
import net.spell_power.api.SpellSchool;
import net.spell_power.api.SpellSchools;

public final class SpellthiefImpact implements SpellHandlers.CustomImpact {

    private static final Set<UUID> STEALING = new HashSet<>();

    private enum Delivery {
        PROJECTILE,
        CLOUD,
        METEOR,
        AREA,
        DIRECT,
        BEAM
    }

    @Override
    public SpellHandlers.ImpactResult onSpellImpact(
            Holder<Spell> spell,
            SpellPower.Result powerResult,
            LivingEntity caster,
            Entity target,
            SpellExecution.ImpactContext context) {
        if (!(target instanceof LivingEntity victim) || target == caster || STEALING.contains(caster.getUUID())) {
            return new SpellHandlers.ImpactResult(
                    false,
                    false);
        }

        if (caster.level().isClientSide()) {
            return new SpellHandlers.ImpactResult(
                    true,
                    false);
        }

        stealEffects(
                caster,
                victim);

        stealSpell(
                caster,
                victim);

        return new SpellHandlers.ImpactResult(
                true,
                false);
    }

    private static void stealEffects(
            LivingEntity caster,
            LivingEntity victim) {
        List<MobEffectInstance> beneficial = victim.getActiveEffects().stream()
                .filter(effect -> effect.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL)
                .toList();

        for (MobEffectInstance effect : beneficial) {
            caster.addEffect(new MobEffectInstance(effect));

            victim.removeEffect(effect.getEffect());

            if (caster instanceof ServerPlayer player) {
                player.sendOverlayMessage(Component.translatable(
                        "message.mrpg_lib.spellthief.effect_stolen",
                        Component.translatable(effect.getEffect().value().getDescriptionId()),
                        victim.getDisplayName()));
            }
        }
    }

    private static void stealSpell(
            LivingEntity caster,
            LivingEntity victim) {
        if (!(victim instanceof Player victimPlayer)) {
            return;
        }

        List<Holder<Spell>> spells = SpellContainerSource.activeSpellsOf(victimPlayer);

        if (spells.isEmpty()) {
            return;
        }

        Holder<Spell> stolen = spells.get(caster.getRandom().nextInt(spells.size()));

        STEALING.add(caster.getUUID());

        ((WorldScheduler) caster.level()).schedule(
                1,
                () -> STEALING.remove(caster.getUUID()));

        cast(
                caster,
                victim,
                stolen);

        if (caster instanceof ServerPlayer player) {
            Identifier id = stolen.unwrapKey().orElseThrow().identifier();

            int color = stolen.value().school != null ? stolen.value().school.color : 0xFFFFFF;

            Component name = Component.translatable("spell." + id.getNamespace() + "." + id.getPath() + ".name")
                    .withStyle(style -> style
                            .withBold(true)
                            .withColor(color));

            player.sendOverlayMessage(Component.translatable(
                    "message.mrpg_lib.spellthief.spell_stolen",
                    name,
                    victim.getDisplayName()));
        }
    }

    private static void cast(
            LivingEntity caster,
            LivingEntity victim,
            Holder<Spell> entry) {
        Spell spell = entry.value();

        SpellPower.Result power = highestPower(caster);

        if (spell.release != null) {
            ReleaseFx.send(
                    caster.level(),
                    caster,
                    entry,
                    1.0F);
        }

        boolean casts = spell.active != null && spell.active.cast != null;

        int channelCount = casts ? spell.active.cast.channelTicks() : 0;

        int releases = Math.max(
                channelCount,
                1);

        int interval = channelCount > 0 && spell.active.cast.duration > 0
                ? Math.max(
                        1,
                        (int) (spell.active.cast.duration * 20 / channelCount))
                : 0;

        WorldScheduler scheduler = (WorldScheduler) caster.level();

        for (int index = 0; index < releases; index++) {
            int delay = index * interval;

            Runnable release = () -> release(
                    caster,
                    victim,
                    entry,
                    power);

            if (delay <= 0) {
                release.run();
            } else {
                scheduler.schedule(
                        delay,
                        release);
            }
        }
    }

    private static void release(
            LivingEntity caster,
            LivingEntity victim,
            Holder<Spell> entry,
            SpellPower.Result power) {
        if (!caster.isAlive()) {
            return;
        }

        Spell spell = entry.value();

        if (spell.active != null && spell.active.cast != null && !spell.active.cast.particles.isEmpty()) {
            ParticleHelper.sendBatches(
                    caster,
                    spell.active.cast.particles);
        }

        boolean helpful = isHelpful(spell);

        switch (delivery(spell)) {
            case PROJECTILE -> releaseProjectile(
                    caster,
                    victim,
                    entry,
                    power,
                    helpful);

            case CLOUD -> releaseCloud(
                    caster,
                    aimedTarget(
                            caster,
                            victim,
                            spell,
                            helpful),
                    entry,
                    power);

            case METEOR -> releaseMeteor(
                    caster,
                    aimedTarget(
                            caster,
                            victim,
                            spell,
                            helpful),
                    entry,
                    power);

            case AREA -> releaseArea(
                    caster,
                    entry,
                    power,
                    helpful);

            case BEAM -> releaseBeam(
                    caster,
                    victim,
                    entry,
                    power);

            case DIRECT -> releaseDirect(
                    caster,
                    victim,
                    entry,
                    power,
                    helpful);
        }

        if (spell.impacts != null) {
            for (Spell.Impact impact : spell.impacts) {
                if (impact.sound != null) {
                    SoundHelper.playSound(
                            caster.level(),
                            caster,
                            impact.sound);
                }
            }
        }
    }

    private static void releaseProjectile(
            LivingEntity caster,
            LivingEntity victim,
            Holder<Spell> entry,
            SpellPower.Result power,
            boolean helpful) {
        SpellExecution.ImpactContext context = context(
                power,
                caster.getEyePosition(),
                SpellIntents.focusMode(entry.value()));

        if (helpful) {
            impact(
                    caster,
                    caster,
                    entry,
                    context,
                    null);
        } else {
            ProjectileLauncher.shootProjectile(
                    caster.level(),
                    caster,
                    victim,
                    entry,
                    context,
                    0);
        }
    }

    private static void releaseCloud(
            LivingEntity caster,
            LivingEntity aimed,
            Holder<Spell> entry,
            SpellPower.Result power) {
        CloudPlacer.placeCloud(
                caster.level(),
                caster,
                aimed,
                aimed.position(),
                entry,
                context(
                        power,
                        caster.getEyePosition(),
                        SpellTarget.FocusMode.AREA));
    }

    private static void releaseMeteor(
            LivingEntity caster,
            LivingEntity aimed,
            Holder<Spell> entry,
            SpellPower.Result power) {
        SpellExecution.ImpactContext context = context(
                power,
                aimed.position(),
                SpellTarget.FocusMode.AREA);

        try {
            ProjectileLauncher.fallProjectile(
                    caster.level(),
                    caster,
                    aimed,
                    aimed.position(),
                    entry,
                    context);
        } catch (RuntimeException exception) {
            SpellImpacts.performImpacts(
                    caster.level(),
                    caster,
                    aimed,
                    caster,
                    entry,
                    entry.value().impacts,
                    context,
                    false,
                    null);
        }
    }

    private static void releaseArea(
            LivingEntity caster,
            Holder<Spell> entry,
            SpellPower.Result power,
            boolean helpful) {
        Spell spell = entry.value();

        SpellExecution.ImpactContext context = context(
                power,
                caster.position(),
                SpellTarget.FocusMode.AREA);

        spawnImpacts(
                caster,
                entry,
                power,
                caster.position());

        if (helpful) {
            impact(
                    caster,
                    caster,
                    entry,
                    context,
                    null);
        }

        Spell.Target.Area area = spell.target != null ? spell.target.area : null;

        for (Entity target : TargetHelper.targetsFromArea(
                caster,
                spell.range,
                area,
                candidate -> candidate != caster)) {
            impact(
                    caster,
                    target,
                    entry,
                    context,
                    null);
        }
    }

    private static void releaseBeam(
            LivingEntity caster,
            LivingEntity victim,
            Holder<Spell> entry,
            SpellPower.Result power) {
        if (!victim.isAlive()) {
            return;
        }

        SpellExecution.ImpactContext context = context(
                power,
                caster.getEyePosition(),
                SpellTarget.FocusMode.AREA);

        spawnImpacts(
                caster,
                entry,
                power,
                victim.position());

        impact(
                caster,
                victim,
                entry,
                context,
                null);

        double range = entry.value().range > 0 ? entry.value().range : 32.0;

        Vec3 from = caster.getEyePosition();

        Vec3 direction = victim.getEyePosition().subtract(from).normalize();

        for (Entity candidate : caster.level().getEntities(
                caster,
                caster.getBoundingBox().inflate(range),
                other -> other instanceof LivingEntity && other.isAlive() && other != victim)) {
            Vec3 offset = candidate.getBoundingBox().getCenter().subtract(from);

            double along = offset.dot(direction);

            if (along < 0 || along > range || offset.subtract(direction.scale(along)).lengthSqr() > 4.0) {
                continue;
            }

            impact(
                    caster,
                    candidate,
                    entry,
                    context,
                    null);
        }
    }

    private static void releaseDirect(
            LivingEntity caster,
            LivingEntity victim,
            Holder<Spell> entry,
            SpellPower.Result power,
            boolean helpful) {
        boolean atVictim = !helpful && hasHarmfulCustomImpact(entry.value());

        spawnImpacts(
                caster,
                entry,
                power,
                atVictim ? victim.position() : caster.position());

        impact(
                caster,
                helpful ? caster : victim,
                entry,
                context(
                        power,
                        atVictim ? victim.position() : caster.getEyePosition(),
                        SpellIntents.focusMode(entry.value())),
                null);
    }

    private static void spawnImpacts(
            LivingEntity caster,
            Holder<Spell> entry,
            SpellPower.Result power,
            Vec3 position) {
        List<Spell.Impact> impacts = entry.value().impacts;

        if (impacts == null || impacts.stream().noneMatch(candidate -> candidate.action != null
                && candidate.action.type == Spell.Impact.Action.Type.SPAWN)) {
            return;
        }

        impact(
                caster,
                caster,
                entry,
                context(
                        power,
                        position,
                        SpellTarget.FocusMode.DIRECT),
                Spell.Impact.Action.Type.SPAWN);
    }

    private static void impact(
            LivingEntity caster,
            Entity target,
            Holder<Spell> entry,
            SpellExecution.ImpactContext context,
            Spell.Impact.Action.Type only) {
        SpellImpacts.performImpacts(
                caster.level(),
                caster,
                target,
                caster,
                entry,
                entry.value().impacts,
                context,
                false,
                only);
    }

    private static SpellExecution.ImpactContext context(
            SpellPower.Result power,
            Vec3 position,
            SpellTarget.FocusMode focus) {
        return new SpellExecution.ImpactContext()
                .power(power)
                .position(position)
                .target(focus);
    }

    private static LivingEntity aimedTarget(
            LivingEntity caster,
            LivingEntity victim,
            Spell spell,
            boolean helpful) {
        boolean aimed = spell.target != null && spell.target.aim != null && spell.target.aim.required;

        return !helpful && aimed ? victim : caster;
    }

    private static SpellPower.Result highestPower(LivingEntity caster) {
        SpellPower.Result best = SpellPower.getSpellPower(
                SpellSchools.ARCANE,
                caster);

        for (SpellSchool school : List.of(
                SpellSchools.FIRE,
                SpellSchools.FROST,
                SpellSchools.HEALING,
                SpellSchools.LIGHTNING,
                SpellSchools.SOUL,
                ExternalSpellSchools.PHYSICAL_MELEE,
                ExternalSpellSchools.PHYSICAL_RANGED,
                ExternalSpellSchools.DEFENSE,
                ExternalSpellSchools.HEALTH,
                MoreSpellSchools.EARTH,
                MoreSpellSchools.WATER,
                MoreSpellSchools.AIR,
                MoreSpellSchools.NATURE)) {
            SpellPower.Result result = SpellPower.getSpellPower(
                    school,
                    caster);

            if (result.baseValue() > best.baseValue()) {
                best = result;
            }
        }

        return best;
    }

    private static boolean isHelpful(Spell spell) {
        var intents = SpellIntents.impactIntents(spell);

        return intents.contains(SpellTarget.Intent.HELPFUL) && !intents.contains(SpellTarget.Intent.HARMFUL);
    }

    private static Delivery delivery(Spell spell) {
        if (spell.target != null) {
            if (spell.target.type == Spell.Target.Type.AREA) {
                return Delivery.AREA;
            }

            if (spell.target.type == Spell.Target.Type.BEAM) {
                return Delivery.BEAM;
            }
        }

        if (spell.deliver == null) {
            return Delivery.DIRECT;
        }

        return switch (spell.deliver.type) {
            case PROJECTILE, SHOOT_ARROW -> Delivery.PROJECTILE;
            case METEOR -> Delivery.METEOR;
            case CLOUD -> Delivery.CLOUD;
            default -> Delivery.DIRECT;
        };
    }

    private static boolean hasHarmfulCustomImpact(Spell spell) {
        return spell.impacts != null && spell.impacts.stream().anyMatch(candidate -> candidate.action != null
                && candidate.action.type == Spell.Impact.Action.Type.CUSTOM
                && candidate.action.custom != null
                && candidate.action.custom.intent == SpellTarget.Intent.HARMFUL);
    }
}
