package info.mudbourn.mmsweapons.client.plate;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.rpg_foundation.armor_api.client.ArmorOverrides;
import net.rpg_foundation.armor_api.client.ArmorRenderDispatcher;
import net.rpg_foundation.armor_api.client.ArmorRenderers;
import net.rpg_foundation.armor_api.client.GeoArmorRenderer;
import net.rpg_foundation.armor_api.client.GeoModelCache;
import net.rpg_foundation.armor_api.client.model.GeoArmorModel;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

public final class PlateIcon implements SpecialModelRenderer<PlateIcon.Piece> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final PlateIcon RENDERER = new PlateIcon();
    private static final float FILL = 15.0F / 16.0F;
    private static final float WAIST_TOP = 8.5F;
    private static final int VISIBLE_ALPHA = 26;
    private static final Matrix4fc VIEW = new Matrix4f()
        .rotateX(18.0F * Mth.DEG_TO_RAD)
        .rotateY(-28.0F * Mth.DEG_TO_RAD)
        .scale(
            1.0F,
            -1.0F,
            -1.0F);
    private static final Map<EquipmentSlot, Set<String>> BONES = Map.of(
        EquipmentSlot.HEAD, Set.of("armorHead"),
        EquipmentSlot.CHEST, Set.of("armorBody", "armorRightArm", "armorLeftArm"),
        EquipmentSlot.LEGS, Set.of("armorWaist", "armorRightLeg", "armorLeftLeg"),
        EquipmentSlot.FEET, Set.of("armorRightBoot", "armorLeftBoot"));
    private static final HumanoidRenderState STATE = new HumanoidRenderState();
    private static final HumanoidModel<HumanoidRenderState> MANNEQUIN = new HumanoidModel<>(
        LayerDefinition.create(
            HumanoidModel.createMesh(
                CubeDeformation.NONE,
                0.0F),
            64,
            64).bakeRoot()) {

        @Override
        public void setupAnim(HumanoidRenderState state) {
            resetPose();
        }
    };
    private static final Map<GeoArmorModel, Optional<Matrix4fc>> FITS = new IdentityHashMap<>();
    private static int generation;

    private PlateIcon() {
    }

    public static boolean append(ItemStackRenderState output, ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || !BONES.containsKey(equippable.slot())) return false;

        EquipmentSlot slot = equippable.slot();
        Identifier asset = equippable.assetId().map(key -> key.identifier()).orElse(null);
        ArmorOverrides overrides = ArmorOverrides.of(stack);
        Source source = source(
            stack,
            slot,
            asset,
            overrides);
        if (source == null) return false;

        Optional<Matrix4fc> fit = fit(
            source,
            slot);
        if (fit.isEmpty()) return false;

        output.setOversizedInGui(false);
        output.appendModelIdentityElement(new Identity(
            stack.getItem(),
            slot,
            asset,
            stack.get(DataComponents.TRIM),
            stack.get(DataComponents.DYED_COLOR),
            overrides,
            stack.hasFoil(),
            generation));
        if (stack.hasFoil()) output.setAnimated();

        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        layer.setUsesBlockLight(true);
        layer.setLocalTransform(fit.get());
        layer.setupSpecialModel(
            RENDERER,
            new Piece(
                stack,
                slot));
        return true;
    }

    private static @Nullable Source source(ItemStack stack, EquipmentSlot slot, @Nullable Identifier asset,
                                           ArmorOverrides overrides) {
        PlateLook look = PlateArmor.look(asset);
        if (look != null) {
            GeoArmorModel model = look.icon().model(slot);
            if (model == null) return null;

            if (slot == EquipmentSlot.LEGS && !FITS.containsKey(model)) lowerWaist(model);
            return new Source(
                model,
                look.overlay() == null ? List.of(look.icon().config().texture()) : List.of(
                    look.icon().config().texture(),
                    look.overlay()));
        }

        GeoArmorRenderer renderer = ArmorRenderers.get(stack.getItem());
        if (renderer == null && overrides.takesOver()) renderer = ArmorRenderers.takeoverRenderer();
        if (renderer == null) return null;

        GeoArmorModel override = overrides.model() == null ? null : renderer.model(
            overrides.model(),
            slot);
        GeoArmorModel model = override == null ? renderer.model(slot) : override;
        return model == null ? null : new Source(
            model,
            List.of(overrides.textureOr(renderer.config().texture())));
    }

    private static void lowerWaist(GeoArmorModel model) {
        model.resetPose();
        model.root().visit(
            new PoseStack(),
            (pose, path, index, cube) -> {
                if (!Arrays.asList(path.split("/")).contains("armorWaist")) return;

                float top = WAIST_TOP - pose.pose().m31() * ModelPart.Vertex.SCALE_FACTOR;
                Arrays.setAll(
                    cube.polygons,
                    side -> lower(
                        cube.polygons[side],
                        top));
            });
    }

    private static ModelPart.Polygon lower(ModelPart.Polygon polygon, float top) {
        ModelPart.Vertex[] corners = Arrays.stream(polygon.vertices())
            .map(corner -> corner.y() >= top ? corner : new ModelPart.Vertex(
                corner.x(),
                top,
                corner.z(),
                corner.u(),
                lowerV(
                    polygon,
                    corner,
                    top)))
            .toArray(ModelPart.Vertex[]::new);
        return new ModelPart.Polygon(
            corners,
            polygon.normal());
    }

    private static float lowerV(ModelPart.Polygon polygon, ModelPart.Vertex corner, float top) {
        for (ModelPart.Vertex below : polygon.vertices()) {
            if (below.u() == corner.u() && below.y() > top) return Mth.map(
                top,
                corner.y(),
                below.y(),
                corner.v(),
                below.v());
        }
        return corner.v();
    }

    private static Optional<Matrix4fc> fit(Source source, EquipmentSlot slot) {
        int current = GeoModelCache.generation();
        if (generation != current) {
            FITS.clear();
            generation = current;
        }
        return FITS.computeIfAbsent(
            source.model(),
            key -> measure(
                source,
                BONES.get(slot)));
    }

    private static Optional<Matrix4fc> measure(Source source, Set<String> bones) {
        Vector3f min = new Vector3f(Float.POSITIVE_INFINITY);
        Vector3f max = new Vector3f(Float.NEGATIVE_INFINITY);
        for (Identifier texture : source.textures()) {
            try (InputStream stream = Minecraft.getInstance().getResourceManager().open(texture);
                 NativeImage image = NativeImage.read(stream)) {
                measure(
                    source.model(),
                    bones,
                    image,
                    min,
                    max);
            } catch (IOException exception) {
                LOGGER.error(
                    "Could not read armor texture {}",
                    texture,
                    exception);
                return Optional.empty();
            }
        }
        float size = Math.max(
            max.x - min.x,
            max.y - min.y);
        if (!Float.isFinite(size) || size <= 0.0F) return Optional.empty();

        Vector3f centre = min.add(max).mul(0.5F);
        return Optional.of(new Matrix4f()
            .translate(
                0.5F,
                0.5F,
                0.5F)
            .scale(FILL / size)
            .translate(centre.negate())
            .mul(VIEW));
    }

    private static void measure(GeoArmorModel model, Set<String> bones, NativeImage image, Vector3f min, Vector3f max) {
        PoseStack matrices = new PoseStack();
        matrices.mulPose(VIEW);
        model.resetPose();
        model.root().visit(
            matrices,
            (pose, path, index, cube) -> {
                if (Arrays.stream(path.split("/")).noneMatch(bones::contains)) return;

                for (ModelPart.Polygon polygon : cube.polygons) {
                    for (Vector3f corner : drawnCorners(
                        polygon,
                        image)) {
                        pose.pose().transformPosition(corner);
                        min.min(corner);
                        max.max(corner);
                    }
                }
            });
    }

    private static List<Vector3f> drawnCorners(ModelPart.Polygon polygon, NativeImage image) {
        ModelPart.Vertex across = polygon.vertices()[0];
        ModelPart.Vertex origin = polygon.vertices()[1];
        ModelPart.Vertex down = polygon.vertices()[2];
        if (across.u() == origin.u() || down.v() == origin.v()) return List.of();

        int left = Mth.floor(Math.min(
            across.u(),
            origin.u()) * image.getWidth());
        int right = Mth.ceil(Math.max(
            across.u(),
            origin.u()) * image.getWidth());
        int top = Mth.floor(Math.min(
            down.v(),
            origin.v()) * image.getHeight());
        int bottom = Mth.ceil(Math.max(
            down.v(),
            origin.v()) * image.getHeight());
        int drawnLeft = right;
        int drawnRight = left;
        int drawnTop = bottom;
        int drawnBottom = top;
        for (int y = top; y < bottom; y++) {
            for (int x = left; x < right; x++) {
                if (ARGB.alpha(image.getPixel(
                    x,
                    y)) < VISIBLE_ALPHA) continue;

                drawnLeft = Math.min(
                    drawnLeft,
                    x);
                drawnRight = Math.max(
                    drawnRight,
                    x + 1);
                drawnTop = Math.min(
                    drawnTop,
                    y);
                drawnBottom = Math.max(
                    drawnBottom,
                    y + 1);
            }
        }
        if (drawnLeft >= drawnRight) return List.of();

        Vector3f base = position(origin);
        Vector3f width = position(across).sub(base);
        Vector3f height = position(down).sub(base);
        List<Vector3f> corners = new ArrayList<>();
        for (float u : List.of(
            (float) drawnLeft,
            (float) drawnRight)) {
            for (float v : List.of(
                (float) drawnTop,
                (float) drawnBottom)) {
                float alongWidth = (u / image.getWidth() - origin.u()) / (across.u() - origin.u());
                float alongHeight = (v / image.getHeight() - origin.v()) / (down.v() - origin.v());
                corners.add(new Vector3f(base)
                    .fma(
                        alongWidth,
                        width)
                    .fma(
                        alongHeight,
                        height));
            }
        }
        return corners;
    }

    private static Vector3f position(ModelPart.Vertex vertex) {
        return new Vector3f(
            vertex.worldX(),
            vertex.worldY(),
            vertex.worldZ());
    }

    @Override
    public void submit(@Nullable Piece piece, PoseStack matrices, SubmitNodeCollector queue, int light, int overlay,
                       boolean foil, int outline) {
        if (piece == null) return;
        if (PlateArmor.render(
            matrices,
            queue,
            piece.stack(),
            piece.slot(),
            light,
            STATE,
            MANNEQUIN,
            true)) return;

        ArmorRenderDispatcher.render(
            matrices,
            queue,
            piece.stack(),
            STATE,
            piece.slot(),
            light,
            MANNEQUIN);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
    }

    @Override
    public @Nullable Piece extractArgument(ItemStack stack) {
        return null;
    }

    public record Piece(ItemStack stack, EquipmentSlot slot) {
    }

    private record Source(GeoArmorModel model, List<Identifier> textures) {
    }

    private record Identity(Item item, EquipmentSlot slot, @Nullable Identifier asset, @Nullable ArmorTrim trim,
                            @Nullable DyedItemColor dye, ArmorOverrides overrides, boolean foil, int generation) {
    }
}
