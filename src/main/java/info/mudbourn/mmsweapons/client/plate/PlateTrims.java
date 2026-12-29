package info.mudbourn.mmsweapons.client.plate;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.metadata.texture.PaletteMetadataSection;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.palette.Palette;
import net.minecraft.client.resources.palette.PaletteMapping;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.rpg_foundation.armor_api.client.ArmorRenderContext;
import net.rpg_foundation.armor_api.client.GeoModelCache;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class PlateTrims {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier TRIM_BASE = Identifier.withDefaultNamespace("trim_base");
    private static final String[] LAYERS = {"humanoid", "humanoid_leggings"};

    private static final Map<Key, Optional<Identifier>> TEXTURES = new HashMap<>();
    private static final Map<Identifier, List<EquipmentClientInfo.TrimOverride>> OVERRIDES = new HashMap<>();
    private static int generation = -1;
    private static int serial;

    private record Key(Identifier trimMap, Identifier pattern, Identifier palette) {
    }

    private PlateTrims() {
    }

    static void render(ArmorRenderContext context, PlateLook look, Identifier asset) {
        ArmorTrim trim = context.stack().get(DataComponents.TRIM);
        if (trim == null || !context.rendersTrims()) return;

        if (generation != GeoModelCache.generation()) clear();
        Key key = key(trim, look, asset);
        TEXTURES.computeIfAbsent(key, PlateTrims::compose).ifPresent(texture -> context.submit(
            RenderTypes.armorTrim(texture, trim.pattern().value().decal()), context.light(), -1, null));
    }

    private static void clear() {
        Minecraft client = Minecraft.getInstance();
        TEXTURES.values().forEach(texture -> texture.ifPresent(client.getTextureManager()::release));
        TEXTURES.clear();
        OVERRIDES.clear();
        generation = GeoModelCache.generation();
    }

    private static Key key(ArmorTrim trim, PlateLook look, Identifier asset) {
        Identifier pattern = trim.pattern().value().assetId();
        for (EquipmentClientInfo.TrimOverride override : OVERRIDES.computeIfAbsent(asset, PlateTrims::overrides)) {
            if (override.predicate().matches(trim)) {
                return new Key(
                    look.trimMap(),
                    override.textureId().orElse(pattern),
                    override.paletteId().orElse(trim.material().value().paletteId()));
            }
        }
        boolean own = trim.material().unwrapKey().filter(material -> material.identifier().equals(look.ownMaterial())).isPresent();
        return new Key(look.trimMap(), pattern, own ? look.ownPalette() : trim.material().value().paletteId());
    }

    private static List<EquipmentClientInfo.TrimOverride> overrides(Identifier asset) {
        Optional<Resource> file = resources().getResource(asset.withPath(path -> "equipment/" + path + ".json"));
        if (file.isEmpty()) return List.of();
        try (Reader reader = file.get().openAsReader()) {
            return EquipmentClientInfo.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                .result().map(EquipmentClientInfo::trimOverrides).orElse(List.of());
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read trim overrides of {}", asset, e);
            return List.of();
        }
    }

    private static Optional<Identifier> compose(Key key) {
        NativeImage[] patterns = new NativeImage[LAYERS.length];
        PaletteMapping[] mappings = new PaletteMapping[LAYERS.length];
        try (NativeImage map = image(key.trimMap())) {
            if (map == null) return Optional.empty();
            for (int i = 0; i < LAYERS.length; i++) {
                String folder = "textures/trims/entity/" + LAYERS[i] + "/";
                Identifier file = key.pattern().withPath(path -> folder + path + ".png");
                patterns[i] = image(file);
                mappings[i] = patterns[i] == null ? PaletteMapping.NONE : mapping(file, key.palette());
            }
            if (patterns[0] == null && patterns[1] == null) {
                LOGGER.warn("Trim pattern {} has no armor texture", key.pattern());
                return Optional.empty();
            }

            NativeImage out = new NativeImage(map.getWidth(), map.getHeight(), true);
            for (int y = 0; y < map.getHeight(); y++) {
                for (int x = 0; x < map.getWidth(); x++) {
                    int at = map.getPixel(x, y);
                    if (at >>> 24 == 0) continue;
                    int layer = at & 0xFF;
                    NativeImage pattern = layer < LAYERS.length ? patterns[layer] : null;
                    if (pattern == null) continue;
                    int u = (at >> 16 & 0xFF) * pattern.getWidth() / 64;
                    int v = (at >> 8 & 0xFF) * pattern.getHeight() / 32;
                    out.setPixel(x, y, mappings[layer].apply(pattern.getPixel(u, v)));
                }
            }
            Identifier texture = Identifier.fromNamespaceAndPath("mms_weapons", "dynamic/plate_trim_" + serial++);
            Minecraft.getInstance().getTextureManager().register(texture, new DynamicTexture(texture::toString, out));
            return Optional.of(texture);
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not build trim {} with palette {}", key.pattern(), key.palette(), e);
            return Optional.empty();
        } finally {
            for (NativeImage pattern : patterns) if (pattern != null) pattern.close();
        }
    }

    private static PaletteMapping mapping(Identifier patternFile, Identifier paletteId) throws IOException {
        Identifier baseId = resources().getResourceOrThrow(patternFile).metadata()
            .getSection(PaletteMetadataSection.TYPE).map(PaletteMetadataSection::basePalette).orElse(TRIM_BASE);
        Palette base = palette(baseId);
        Palette target = palette(paletteId);
        if (base.isEmpty() || target.isEmpty()) return PaletteMapping.NONE;
        return PaletteMapping.create(base, fit(target, base.size()));
    }

    private static Palette fit(Palette palette, int size) {
        if (palette.size() == size) return palette;
        int[] colors = new int[size];
        for (int i = 0; i < size; i++) colors[i] = palette.get(i * palette.size() / size);
        return Palette.of(colors);
    }

    private static Palette palette(Identifier id) throws IOException {
        return Palette.load(resources().getResourceOrThrow(Palette.ID_CONVERTER.idToFile(id)));
    }

    private static NativeImage image(Identifier file) throws IOException {
        Optional<Resource> resource = resources().getResource(file);
        if (resource.isEmpty()) return null;
        try (InputStream stream = resource.get().open()) {
            return NativeImage.read(stream);
        }
    }

    private static ResourceManager resources() {
        return Minecraft.getInstance().getResourceManager();
    }
}
