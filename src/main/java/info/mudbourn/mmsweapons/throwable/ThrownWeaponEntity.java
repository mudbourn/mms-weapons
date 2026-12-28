package info.mudbourn.mmsweapons.throwable;

import info.mudbourn.mmsweapons.MmsSounds;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class ThrownWeaponEntity extends AbstractArrow {

    private static final EntityDataAccessor<Byte> ID_LOYALTY =
            SynchedEntityData.defineId(ThrownWeaponEntity.class, EntityDataSerializers.BYTE);

    /**
     * The weapon itself, synched purely so the client can render it. Arrows keep
     * their pickup stack in save data only, which is fine when the renderer draws
     * one fixed model — ours has to draw whichever pike was thrown.
     */
    private static final EntityDataAccessor<ItemStack> ID_WEAPON =
            SynchedEntityData.defineId(ThrownWeaponEntity.class, EntityDataSerializers.ITEM_STACK);

    private static final float WATER_INERTIA = 0.99F;
    private static final double BOUNCE_DAMPING = 0.6;
    private static final double SMASH_SPEED = 0.3;
    private static final double SMASH_RADIUS = 3.5;
    private static final double SMASH_KNOCKBACK = 0.7;
    private static final double SMASH_LIFT = 0.7;
    private static final float SMASH_EDGE_DAMAGE = 0.25F;

    private boolean dealtDamage;
    public int clientSideReturnTickCount;

    private float chargeScale = 1.0F;

    private float damageBonus = 1.0F;

    public ThrownWeaponEntity(EntityType<? extends ThrownWeaponEntity> entityType, Level level) {
        super(entityType, level);
    }

    /** Matches {@code Projectile.ProjectileFactory}, which is how the throw spawns it. */
    public ThrownWeaponEntity(ServerLevel level, LivingEntity owner, ItemStack stack) {
        super(MmsThrowables.THROWN_WEAPON, owner, level, stack, null);
        this.entityData.set(ID_LOYALTY, this.getLoyaltyFromItem(stack));
        this.entityData.set(ID_WEAPON, stack.copy());
        this.setSoundEvent(this.getDefaultHitGroundSoundEvent());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ID_LOYALTY, (byte) 0);
        builder.define(ID_WEAPON, ItemStack.EMPTY);
    }

    public void setChargeScale(float chargeScale) {
        this.chargeScale = chargeScale;
    }

    public void setDamageBonus(float damageBonus) {
        this.damageBonus = damageBonus;
    }

    /** The stack the client should draw. Server-side callers want {@link #getWeaponItem()}. */
    public ItemStack getRenderedWeapon() {
        return this.entityData.get(ID_WEAPON);
    }

    @Override
    public void tick() {
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }

        Entity owner = this.getOwner();
        int loyalty = this.entityData.get(ID_LOYALTY);
        if (loyalty > 0 && (this.dealtDamage || this.isNoPhysics()) && owner != null) {
            if (!this.isAcceptibleReturnOwner()) {
                if (this.level() instanceof ServerLevel serverLevel && this.pickup == Pickup.ALLOWED) {
                    this.spawnAtLocation(serverLevel, this.getPickupItem(), 0.1F);
                }

                this.discard();
            } else {
                if (!(owner instanceof Player) && this.position().distanceTo(owner.getEyePosition()) < owner.getBbWidth() + 1.0) {
                    this.discard();
                    return;
                }

                this.setNoPhysics(true);
                Vec3 toOwner = owner.getEyePosition().subtract(this.position());
                this.setPosRaw(this.getX(), this.getY() + toOwner.y * 0.015 * loyalty, this.getZ());
                double pull = 0.05 * loyalty;
                this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(toOwner.normalize().scale(pull)));
                if (this.clientSideReturnTickCount == 0) {
                    this.playSound(
                        MmsSounds.WEAPON_RETURN,
                        10.0F,
                        1.0F
                    );
                }

                this.clientSideReturnTickCount++;
            }
        }

        super.tick();
    }

    private boolean isAcceptibleReturnOwner() {
        Entity owner = this.getOwner();
        if (owner == null || !owner.isAlive()) {
            return false;
        }
        return !(owner instanceof ServerPlayer) || !owner.isSpectator();
    }

    @Override
    protected @Nullable EntityHitResult findHitEntity(Vec3 from, Vec3 to) {
        return this.dealtDamage ? null : super.findHitEntity(from, to);
    }

    @Override
    protected Collection<EntityHitResult> findHitEntities(Vec3 from, Vec3 to) {
        EntityHitResult hit = this.findHitEntity(from, to);
        return hit != null ? List.of(hit) : List.of();
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        Entity target = hitResult.getEntity();
        float damage = this.damageBonus * MmsThrowables.throwDamage(
            this.getWeaponItem(),
            this.chargeScale
        );

        Entity owner = this.getOwner();
        DamageSource source = this.damageSources().trident(this, owner == null ? this : owner);
        if (this.level() instanceof ServerLevel serverLevel) {
            damage = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), target, source, damage);
        }

        this.dealtDamage = true;
        boolean hurt = target.hurtOrSimulate(source, damage);
        if (this.isHeavy() && this.level() instanceof ServerLevel serverLevel) {
            this.smash(serverLevel, this.position(), target);
        }
        if (hurt) {
            if (target.getType() == EntityTypes.ENDERMAN) {
                return;
            }

            if (this.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffectsWithItemSourceOnBreak(
                        serverLevel, target, source, this.getWeaponItem(), item -> this.kill(serverLevel));

                this.callLightning(
                    serverLevel,
                    target.blockPosition()
                );
            }

            if (target instanceof LivingEntity living) {
                this.doKnockback(living, source);
                this.doPostHurtEffects(living);
            }
        }

        this.deflect(ProjectileDeflection.REVERSE, target, this.owner, false, new Vec3(0.02, 0.2, 0.02));

        this.playSound(
            this.isHeavy() ? MmsSounds.HAMMER_SMASH_AIR : MmsSounds.WEAPON_HIT,
            1.0F,
            1.0F
        );
    }

    /** Whether the weapon is stuck in a block, synched so the renderer can see it. */
    public boolean stuckInGround() {
        return this.isInGround();
    }

    /** Whether the weapon in flight is heavy, read from the synched stack so both sides agree. */
    public boolean isHeavy() {
        return MmsThrowables.isHeavy(this.getRenderedWeapon());
    }

    @Override
    protected double getDefaultGravity() {
        return MmsThrowables.gravity(this.getRenderedWeapon());
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        if (!this.isHeavy()) {
            super.onHitBlock(hitResult);
            return;
        }
        if (hitResult.getDirection() != Direction.UP) {
            this.bounce(hitResult);
            return;
        }
        if (this.level() instanceof ServerLevel serverLevel && this.getDeltaMovement().y < -SMASH_SPEED) {
            this.smash(serverLevel, this.position(), null);
        } else {
            this.playSound(
                MmsSounds.HAMMER_SMASH_HEAVY,
                1.0F,
                0.9F + this.random.nextFloat() * 0.1F
            );
        }
        this.setSoundEvent(SoundEvents.EMPTY);
        super.onHitBlock(hitResult);
    }

    private void bounce(BlockHitResult hitResult) {
        if (this.level() instanceof ServerLevel serverLevel) {
            this.hitBlockEnchantmentEffects(serverLevel, hitResult, this.getWeaponItem());
        }
        Vec3 normal = hitResult.getDirection().getUnitVec3();
        Vec3 motion = this.getDeltaMovement();
        Vec3 reflected = motion.subtract(normal.scale(2.0 * motion.dot(normal))).scale(BOUNCE_DAMPING);
        this.setPos(this.position().add(normal.scale(0.05)));
        this.setDeltaMovement(reflected);

        this.playSound(
            MmsSounds.HAMMER_SMASH_AIR,
            1.0F,
            0.85F + this.random.nextFloat() * 0.3F
        );
    }

    private void smash(ServerLevel level, Vec3 impact, Entity alreadyHit) {
        float weight = MmsThrowables.weight(this.getRenderedWeapon());
        double radius = SMASH_RADIUS * weight;
        level.levelEvent(LevelEvent.PARTICLES_SMASH_ATTACK, BlockPos.containing(impact).below(), 750);
        Entity owner = this.getOwner();
        DamageSource source = this.damageSources().trident(this, owner == null ? this : owner);
        float fullDamage = MmsThrowables.throwDamage(this.getWeaponItem(), this.chargeScale);
        AABB area = new AABB(impact, impact).inflate(radius);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != owner && entity.isAlive()
                && !entity.isSpectator() && !(owner != null && owner.isAlliedTo(entity)))) {
            Vec3 away = living.position().subtract(impact);
            double distance = away.length();
            if (distance > radius) {
                continue;
            }
            double closeness = 1.0 - distance / radius;
            if (living == alreadyHit) {
                continue;
            }
            float damage = fullDamage * (SMASH_EDGE_DAMAGE + (1.0F - SMASH_EDGE_DAMAGE) * (float) closeness);
            Vec3 motion = living.getDeltaMovement();
            living.hurtServer(level, source, EnchantmentHelper.modifyDamage(level, this.getWeaponItem(), living, source, damage));
            living.setDeltaMovement(motion);
            double strength = closeness * radius * SMASH_KNOCKBACK * weight;
            Vec3 push = away.horizontalDistanceSqr() > 1.0E-4 ? away.multiply(1.0, 0.0, 1.0).normalize().scale(strength) : Vec3.ZERO;
            living.push(push.x, SMASH_LIFT * weight, push.z);
            living.needsSync = true;
        }

        this.playSound(
            MmsSounds.HAMMER_SMASH_HEAVY,
            2.0F * weight,
            0.9F + this.random.nextFloat() * 0.1F
        );
    }

    @Override
    protected void hitBlockEnchantmentEffects(ServerLevel serverLevel, BlockHitResult hitResult, ItemStack stack) {
        Vec3 impact = hitResult.getBlockPos().clampLocationWithin(hitResult.getLocation());
        EnchantmentHelper.onHitBlock(
                serverLevel,
                stack,
                this.getOwner() instanceof LivingEntity living ? living : null,
                this,
                null,
                impact,
                serverLevel.getBlockState(hitResult.getBlockPos()),
                item -> this.kill(serverLevel));

        if (serverLevel.getBlockState(hitResult.getBlockPos()).is(BlockTags.LIGHTNING_RODS)) {
            this.callLightning(
                serverLevel,
                BlockPos.containing(impact)
            );
        }
    }

    private void callLightning(
        ServerLevel level,
        BlockPos pos
    ) {
        if (!level.isThundering() || !level.canSeeSky(pos) || !this.hasChanneling(level)) return;

        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.spawn(
            level,
            pos,
            EntitySpawnReason.TRIGGERED
        );

        if (bolt == null) return;

        if (this.getOwner() instanceof ServerPlayer player) {
            bolt.setCause(player);
        }

        this.playSound(
            MmsSounds.WEAPON_THUNDER,
            5.0F,
            1.0F
        );
    }

    private boolean hasChanneling(ServerLevel level) {
        Holder<Enchantment> channeling = level.registryAccess()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(Enchantments.CHANNELING);

        return EnchantmentHelper.getItemEnchantmentLevel(
            channeling,
            this.getWeaponItem()
        ) > 0;
    }

    @Override
    public ItemStack getWeaponItem() {
        return this.getPickupItemStackOrigin();
    }

    @Override
    protected boolean tryPickup(Player player) {
        return super.tryPickup(player)
                || this.isNoPhysics() && this.ownedBy(player) && player.getInventory().add(this.getPickupItem());
    }

    /**
     * Only ever reached by a save file that lost its item — a thrown weapon
     * always carries the stack it was thrown with. Empty is the honest answer;
     * inventing a replacement weapon would be worse than dropping nothing.
     */
    @Override
    protected ItemStack getDefaultPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return this.isHeavy() ? MmsSounds.HAMMER_SMASH_HEAVY : MmsSounds.WEAPON_LAND;
    }

    @Override
    public void playerTouch(Player player) {
        if (this.ownedBy(player) || this.getOwner() == null) {
            super.playerTouch(player);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.dealtDamage = input.getBooleanOr("DealtDamage", false);

        this.chargeScale = input.getFloatOr(
            "ChargeScale",
            1.0F
        );

        this.damageBonus = input.getFloatOr(
            "DamageBonus",
            1.0F
        );

        this.entityData.set(ID_LOYALTY, this.getLoyaltyFromItem(this.getPickupItemStackOrigin()));
        this.entityData.set(ID_WEAPON, this.getPickupItemStackOrigin().copy());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("DealtDamage", this.dealtDamage);

        output.putFloat(
            "ChargeScale",
            this.chargeScale
        );

        output.putFloat(
            "DamageBonus",
            this.damageBonus
        );
    }

    private byte getLoyaltyFromItem(ItemStack stack) {
        return this.level() instanceof ServerLevel serverLevel
                ? (byte) Mth.clamp(EnchantmentHelper.getTridentReturnToOwnerAcceleration(serverLevel, stack, this), 0, 127)
                : 0;
    }

    /** A Loyalty weapon is on its way home; despawning it would eat the weapon. */
    @Override
    public void tickDespawn() {
        if (this.pickup != Pickup.ALLOWED || this.entityData.get(ID_LOYALTY) <= 0) {
            super.tickDespawn();
        }
    }

    @Override
    protected float getWaterInertia() {
        return WATER_INERTIA;
    }

    @Override
    public boolean shouldRender(double x, double y, double z) {
        return true;
    }
}
