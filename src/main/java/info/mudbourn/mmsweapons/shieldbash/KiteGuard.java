package info.mudbourn.mmsweapons.shieldbash;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class KiteGuard {

    private static final Identifier GUARD_SLOW_ID = Identifier.fromNamespaceAndPath("mms_weapons", "kite_guard_slow");
    private static final double GUARD_SLOW = -0.25;

    private static final int TAUNT_INTERVAL = 10;
    private static final double TAUNT_RANGE = 16.0;
    private static final double TAUNT_CONE = 0.7;
    private static final int OTHER_PLAYER_HIT_TICKS = 100;

    private KiteGuard() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(KiteGuard::tick);
    }

    private static void tick(MinecraftServer server) {
        boolean taunt = server.getTickCount() % TAUNT_INTERVAL == 0;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean guarding = guarding(player);

            slow(player, guarding);

            if (guarding && taunt) {
                taunt(player);
            }
        }
    }

    private static boolean guarding(Player player) {
        if (!player.isBlocking()) {
            return false;
        }

        ItemStack used = player.getUseItem();

        return !used.isEmpty() && ShieldWeapons.isKiteShield(used.getItem());
    }

    private static void slow(Player player, boolean guarding) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);

        if (speed == null) {
            return;
        }

        boolean slowed = speed.hasModifier(GUARD_SLOW_ID);

        if (guarding && !slowed) {
            speed.addTransientModifier(new AttributeModifier(
                GUARD_SLOW_ID,
                GUARD_SLOW,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            ));
        } else if (!guarding && slowed) {
            speed.removeModifier(GUARD_SLOW_ID);
        }
    }

    private static void taunt(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();

        Vec3 look = player.getLookAngle();

        AABB area = player.getBoundingBox().inflate(TAUNT_RANGE);

        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, area, mob -> mob instanceof Enemy && mob.isAlive())) {
            Vec3 toMob = mob.getEyePosition().subtract(eye);

            if (toMob.lengthSqr() > TAUNT_RANGE * TAUNT_RANGE || toMob.normalize().dot(look) < TAUNT_CONE) {
                continue;
            }

            if (hitByOtherPlayer(mob, player) || mob.getTarget() == player) {
                continue;
            }

            mob.setTarget(player);
        }
    }

    private static boolean hitByOtherPlayer(Mob mob, Player guard) {
        LivingEntity attacker = mob.getLastHurtByMob();

        return attacker instanceof Player other
            && other != guard
            && mob.tickCount - mob.getLastHurtByMobTimestamp() < OTHER_PLAYER_HIT_TICKS;
    }
}
