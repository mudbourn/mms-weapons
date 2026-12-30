package info.mudbourn.mmsweapons.client.focus;

import info.mudbourn.mmsweapons.focus.Focus;
import info.mudbourn.mmsweapons.shieldbash.ShieldWeapons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Supplier;

public final class FocusSmokeClient {

    private static final DustParticleOptions PARTICLE = new DustParticleOptions(0x101010, 0.6F);
    private static final DustParticleOptions OUTLINE_PARTICLE = new DustParticleOptions(0x101010, 0.4F);
    private static final double SPACING = 0.2;
    private static final int INTERVAL_TICKS = 2;
    private static final float FLAT_DEPTH = 0.07F;
    private static final float EDGE = 0.001F;
    private static final float OUTLINE_PARTICLES_PER_BLOCK = 2.0F;
    private static final float OUTLINE_FAN = 2.0F;
    private static final float OUTLINE_GAP = 0.03F;
    private static final float OUTLINE_SPREAD = 0.1F;
    private static final int SHIELD_PARTICLES = 4;
    private static final float SHIELD_SPREAD = 0.15F;
    private static final ThreadLocal<ItemStack> DRAWING = new ThreadLocal<>();
    private static final Map<ItemStack, Long> LAST_SPAWN = new WeakHashMap<>();
    private static final Set<Item> FLAT = new HashSet<>();

    private FocusSmokeClient() {
    }

    public static void beginHand(ItemStack stack) {
        DRAWING.set(Focus.showsSmoke(stack) ? stack : null);
    }

    public static void endHand() {
        DRAWING.remove();
    }

    public static boolean flat(ItemStack stack) {
        return FLAT.contains(stack.getItem());
    }

    public static void atModel(Matrix4f pose, Supplier<Vector3fc[]> extents) {
        ItemStack stack = DRAWING.get();
        Minecraft client = Minecraft.getInstance();
        ClientLevel level = client.level;
        if (stack == null || level == null || client.isPaused()) {
            return;
        }
        long now = level.getGameTime();
        Long last = LAST_SPAWN.get(stack);
        if (last != null && now - last < INTERVAL_TICKS) {
            return;
        }
        LAST_SPAWN.put(stack, now);
        Vec3 camera = client.gameRenderer.mainCamera().position();
        if (ShieldWeapons.isShield(stack.getItem())) {
            spawnOnShield(
                level,
                pose,
                camera,
                extents.get()
            );

            return;
        }

        List<Vector3fc> outline = outline(extents.get());
        if (!outline.isEmpty()) {
            FLAT.add(stack.getItem());
            spawnAround(level, pose, camera, outline);
            return;
        }
        FLAT.remove(stack.getItem());
        if (Focus.spellFocus(stack)) {
            return;
        }
        Vec3 previous = null;
        for (Vec3 point : Focus.blade(stack).points()) {
            Vec3 at = inWorld(pose, camera, new Vector3f((float) point.x, (float) point.y, (float) point.z));
            if (previous != null) {
                spawnAlong(level, previous, at);
            }
            previous = at;
        }
    }

    private static void spawnOnShield(ClientLevel level, Matrix4f pose, Vec3 camera, Vector3fc[] corners) {
        if (corners.length == 0) {
            return;
        }

        RandomSource random = level.getRandom();

        for (int i = 0; i < SHIELD_PARTICLES; i++) {
            Vector3f point = new Vector3f(corners[random.nextInt(corners.length)]);

            point.lerp(
                corners[random.nextInt(corners.length)],
                random.nextFloat()
            );

            point.add(
                (random.nextFloat() - 0.5F) * SHIELD_SPREAD,
                (random.nextFloat() - 0.5F) * SHIELD_SPREAD,
                (random.nextFloat() - 0.5F) * SHIELD_SPREAD
            );

            Vec3 at = inWorld(
                pose,
                camera,
                point
            );

            level.addParticle(
                PARTICLE,
                at.x,
                at.y,
                at.z,
                0.0,
                0.01,
                0.0
            );
        }
    }

    private static List<Vector3fc> outline(Vector3fc[] extents) {
        float front = Float.NEGATIVE_INFINITY;
        float back = Float.POSITIVE_INFINITY;
        for (Vector3fc point : extents) {
            front = Math.max(front, point.z());
            back = Math.min(back, point.z());
        }
        if (front - back > FLAT_DEPTH) {
            return List.of();
        }
        return Arrays.stream(extents).filter(point -> !spriteCorner(point)).toList();
    }

    private static boolean spriteCorner(Vector3fc point) {
        return atEdge(point.x()) && atEdge(point.y());
    }

    private static boolean atEdge(float value) {
        return value < EDGE || value > 1.0F - EDGE;
    }

    private static void spawnAround(ClientLevel level, Matrix4f pose, Vec3 camera, List<Vector3fc> outline) {
        RandomSource random = level.getRandom();
        int particles = Math.max(1, Math.round(length(pose, outline) * OUTLINE_PARTICLES_PER_BLOCK));
        for (int i = 0; i < particles; i++) {
            Vector3f point = new Vector3f(outline.get(random.nextInt(outline.size())));
            float away = (float) Math.PI * (point.y() > point.x() ? 0.75F : -0.25F);
            float angle = away + (random.nextFloat() - 0.5F) * OUTLINE_FAN;
            float reach = OUTLINE_GAP + random.nextFloat() * OUTLINE_SPREAD;
            point.add(
                (float) Math.cos(angle) * reach,
                (float) Math.sin(angle) * reach,
                (random.nextFloat() - 0.5F) * OUTLINE_SPREAD
            );
            Vec3 at = inWorld(pose, camera, point);
            level.addParticle(OUTLINE_PARTICLE, at.x, at.y, at.z, 0.0, 0.01, 0.0);
        }
    }

    private static float length(Matrix4f pose, List<Vector3fc> outline) {
        Vector3f low = new Vector3f(Float.POSITIVE_INFINITY);
        Vector3f high = new Vector3f(Float.NEGATIVE_INFINITY);
        for (Vector3fc point : outline) {
            low.min(point);
            high.max(point);
        }

        return pose.transformDirection(high.sub(low)).length();
    }

    private static Vec3 inWorld(Matrix4f pose, Vec3 camera, Vector3f point) {
        pose.transformPosition(point);

        return camera.add(point.x, point.y, point.z);
    }

    private static void spawnAlong(ClientLevel level, Vec3 from, Vec3 to) {
        int samples = Math.max(1, (int) Math.ceil(from.distanceTo(to) / SPACING));
        for (int i = 0; i <= samples; i++) {
            Vec3 at = from.lerp(to, i / (double) samples);
            level.addParticle(PARTICLE,
                    at.x + (level.getRandom().nextDouble() - 0.5) * 0.06,
                    at.y + (level.getRandom().nextDouble() - 0.5) * 0.06,
                    at.z + (level.getRandom().nextDouble() - 0.5) * 0.06,
                    0.0, 0.01, 0.0);
        }
    }
}
