package info.mudbourn.mmsweapons.magic;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.spell_engine.internals.target.EntityRelation;
import net.spell_engine.internals.target.EntityRelations;

public final class MagicLightningEntity extends Entity {

    private static final double RADIUS = 3.0;
    private static final float BASE_DAMAGE = 4.0F;
    private static final float OWNER_SHARE = 0.6F;

    private int ambientTick = 2;
    private int remainingActions = 2;
    private LivingEntity owner;
    public long seed;

    public MagicLightningEntity(
            EntityType<? extends MagicLightningEntity> type,
            Level level) {
        super(
                type,
                level);

        this.seed = random.nextLong();
    }

    public static void spawn(
            ServerLevel level,
            Vec3 position,
            LivingEntity owner) {
        MagicLightningEntity lightning = new MagicLightningEntity(
                MagicEntities.FRIENDLY_LIGHTNING,
                level);

        lightning.owner = owner;

        lightning.snapTo(
                position.x,
                position.y,
                position.z,
                0.0F,
                0.0F);

        level.addFreshEntity(lightning);
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.WEATHER;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();

        if (ambientTick == 2) {
            if (level().isClientSide()) {
                playStrikeSounds();
            } else {
                damageEntities();
            }
        }

        --ambientTick;

        if (ambientTick < 0) {
            if (remainingActions == 0) {
                discard();
            } else if (ambientTick < -random.nextInt(10)) {
                --remainingActions;

                ambientTick = 1;

                if (!level().isClientSide()) {
                    damageEntities();
                }
            }
        }

        if (ambientTick >= 0 && level() instanceof ServerLevel serverLevel) {
            serverLevel.setSkyFlashTime(2);
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double renderDistance = 64.0 * getViewScale();

        return distance < renderDistance * renderDistance;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean hurtServer(
            ServerLevel level,
            DamageSource source,
            float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }

    private void playStrikeSounds() {
        level().playLocalSound(
                getX(),
                getY(),
                getZ(),
                MagicSounds.LIGHTNING_THUNDER.soundEvent(),
                SoundSource.WEATHER,
                10000.0F,
                0.8F + random.nextFloat() * 0.2F,
                false);

        level().playLocalSound(
                getX(),
                getY(),
                getZ(),
                MagicSounds.LIGHTNING_STRIKE.soundEvent(),
                SoundSource.WEATHER,
                2.0F,
                0.5F + random.nextFloat() * 0.2F,
                false);
    }

    private void damageEntities() {
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }

        float bonus = owner != null ? (float) CustomMethods.getHighestDamageAttribute(owner) : 0.0F;

        float damage = BASE_DAMAGE + bonus * OWNER_SHARE;

        AABB area = new AABB(
                getX() - RADIUS,
                getY() - RADIUS,
                getZ() - RADIUS,
                getX() + RADIUS,
                getY() + 6.0 + RADIUS,
                getZ() + RADIUS);

        for (Entity entity : level().getEntities(
                this,
                area)) {
            if (!(entity instanceof LivingEntity living) || isSpared(living)) {
                continue;
            }

            living.hurtServer(
                    serverLevel,
                    damageSources().lightningBolt(),
                    damage);
        }
    }

    private boolean isSpared(LivingEntity target) {
        if (owner == null) {
            return false;
        }

        return target == owner || EntityRelations.getRelation(
                owner,
                target) == EntityRelation.ALLY;
    }
}
