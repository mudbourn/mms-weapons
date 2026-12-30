package info.mudbourn.mmsweapons.client.plate;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.Equippable;
import net.rpg_foundation.armor_api.client.ArmorOverrides;
import net.rpg_foundation.armor_api.client.ArmorRenderContext;
import net.rpg_foundation.armor_api.client.GeoArmorRenderer;
import net.rpg_foundation.armor_api.client.model.GeoArmorBones;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class PlateArmor {

    private static final Map<Identifier, PlateLook> LOOKS = new HashMap<>();

    static {
        dyedLook(
            "leather_armor",
            "leather",
            "minecraft:leather");
        plainLook(
            "chainmail_plate",
            "chainmail",
            "minecraft:chainmail");
        look(
            "plate",
            "copper",
            "minecraft:copper",
            "minecraft:trim/copper_darker",
            "minecraft:copper");
        look(
            "heavy_plate",
            "copper",
            "minecraft:copper",
            "minecraft:trim/copper_darker",
            "expanded_weaponry:heavy_copper",
            "mms_weapons:expanded_heavy_copper_helmet");
        look(
            "plate",
            "iron",
            "minecraft:iron",
            "minecraft:trim/iron_darker",
            "minecraft:iron");
        look(
            "heavy_plate",
            "iron",
            "minecraft:iron",
            "minecraft:trim/iron_darker",
            "expanded_weaponry:heavy_iron",
            "mms_weapons:expanded_heavy_iron_helmet");
        look(
            "plate",
            "gold",
            "minecraft:gold",
            "minecraft:trim/gold_darker",
            "minecraft:gold");
        look(
            "heavy_plate",
            "gold",
            "minecraft:gold",
            "minecraft:trim/gold_darker",
            "expanded_weaponry:heavy_gold",
            "mms_weapons:expanded_heavy_gold_helmet");
        look(
            "diamond_plate",
            "diamond",
            "minecraft:diamond",
            "minecraft:trim/diamond_darker",
            "minecraft:diamond");
        look(
            "heavy_diamond_plate",
            "diamond",
            "minecraft:diamond",
            "minecraft:trim/diamond_darker",
            "expanded_weaponry:heavy_diamond",
            "mms_weapons:expanded_heavy_diamond_helmet");
        look(
            "netherite_plate",
            "netherite",
            "minecraft:netherite",
            "minecraft:trim/netherite_darker",
            "minecraft:netherite");
        look(
            "heavy_netherite_plate",
            "netherite",
            "minecraft:netherite",
            "minecraft:trim/netherite_darker",
            "expanded_weaponry:heavy_netherite",
            "mms_weapons:expanded_heavy_netherite_helmet");
        look(
            "phoenix_plate",
            "arsonist",
            "aerialhell:arsonist_ingot",
            "mms_weapons:trim/arsonist_darker",
            "aerialhell:arsonist");
        look(
            "heavy_phoenix_plate",
            "arsonist",
            "aerialhell:arsonist_ingot",
            "mms_weapons:trim/arsonist_darker",
            "mms_weapons:heavy_arsonist",
            "mms_weapons:heavy_arsonist_helmet");
        look(
            "plate",
            "ruby",
            "aerialhell:ruby",
            "mms_weapons:trim/ruby_darker",
            "aerialhell:ruby");
        look(
            "heavy_plate",
            "ruby",
            "aerialhell:ruby",
            "mms_weapons:trim/ruby_darker",
            "mms_weapons:heavy_ruby",
            "mms_weapons:heavy_ruby_helmet");
        look(
            "plate",
            "shadoline",
            "enderscape:shadoline",
            "enderscape:trim/shadoline_lighter",
            "enderscape:shadoline");
        look(
            "heavy_plate",
            "shadoline",
            "enderscape:shadoline",
            "enderscape:trim/shadoline_lighter",
            "mms_weapons:heavy_shadoline",
            "mms_weapons:heavy_shadoline_helmet");
        plainLook(
            "plate",
            "azurite",
            "aerialhell:azurite");
        plainLook(
            "heavy_plate",
            "azurite",
            "mms_weapons:heavy_azurite",
            "mms_weapons:heavy_azurite_helmet");
        look(
            "plate",
            "magmatic_gel",
            "aerialhell:magmatic_gel",
            "mms_weapons:trim/magmatic_gel_darker",
            "aerialhell:magmatic_gel");
        look(
            "heavy_plate",
            "magmatic_gel",
            "aerialhell:magmatic_gel",
            "mms_weapons:trim/magmatic_gel_darker",
            "mms_weapons:heavy_magmatic_gel",
            "mms_weapons:heavy_magmatic_gel_helmet");
        look(
            "phoenix_plate",
            "volucite",
            "aerialhell:volucite_vibrant",
            "mms_weapons:trim/volucite_darker",
            "aerialhell:volucite");
        look(
            "heavy_phoenix_plate",
            "volucite",
            "aerialhell:volucite_vibrant",
            "mms_weapons:trim/volucite_darker",
            "mms_weapons:heavy_volucite",
            "mms_weapons:heavy_volucite_helmet");
        look(
            "phoenix_plate",
            "lunatic",
            "aerialhell:lunatic_crystal",
            "mms_weapons:trim/lunatic_darker",
            "aerialhell:lunatic");
        look(
            "heavy_phoenix_plate",
            "lunatic",
            "aerialhell:lunatic_crystal",
            "mms_weapons:trim/lunatic_darker",
            "mms_weapons:heavy_lunatic",
            "mms_weapons:heavy_lunatic_helmet");
        look(
            "diamond_plate",
            "obsidian",
            "aerialhell:obsidian_shard",
            "mms_weapons:trim/obsidian_lighter",
            "aerialhell:obsidian");
        look(
            "heavy_diamond_plate",
            "obsidian",
            "aerialhell:obsidian_shard",
            "mms_weapons:trim/obsidian_lighter",
            "mms_weapons:heavy_obsidian",
            "mms_weapons:heavy_obsidian_helmet");
        look(
            "diamond_plate",
            "shadow",
            "aerialhell:cursed_crystal",
            "mms_weapons:trim/shadow_lighter",
            "aerialhell:shadow");
        look(
            "heavy_diamond_plate",
            "shadow",
            "aerialhell:cursed_crystal",
            "mms_weapons:trim/shadow_lighter",
            "mms_weapons:heavy_shadow",
            "mms_weapons:heavy_shadow_helmet");
    }

    private PlateArmor() {
    }

    private static void look(String model, String metal, String ownMaterial, String ownPalette, String... assets) {
        register(
            model,
            metal,
            Identifier.parse(ownMaterial),
            Identifier.parse(ownPalette),
            false,
            assets);
    }

    private static void plainLook(String model, String metal, String... assets) {
        register(
            model,
            metal,
            null,
            null,
            false,
            assets);
    }

    private static void dyedLook(String model, String metal, String... assets) {
        register(
            model,
            metal,
            null,
            null,
            true,
            assets);
    }

    private static void register(String model, String metal, @Nullable Identifier ownMaterial,
                                 @Nullable Identifier ownPalette, boolean dyed, String... assets) {
        String texture = "textures/armor/" + model + "_" + metal;
        GeoArmorRenderer renderer = GeoArmorRenderer.of(
            id("geo/armor/" + model + ".geo.json"),
            id(texture + ".png"));
        PlateLook look = new PlateLook(
            id("textures/armor/trim_map/" + model + ".png"),
            ownMaterial,
            ownPalette,
            renderer,
            new GeoArmorRenderer(renderer.config()),
            dyed ? id(texture + "_overlay.png") : null);
        for (String asset : assets) LOOKS.put(Identifier.parse(asset), look);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("mms_weapons", path);
    }

    public static @Nullable PlateLook look(@Nullable Identifier asset) {
        return LOOKS.get(asset);
    }

    public static boolean render(PoseStack matrices, SubmitNodeCollector queue, ItemStack stack, EquipmentSlot slot,
                                 int light, HumanoidRenderState state, HumanoidModel<HumanoidRenderState> parent,
                                 boolean icon) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot() != slot || equippable.assetId().isEmpty()) return false;
        Identifier asset = equippable.assetId().get().identifier();
        PlateLook look = LOOKS.get(asset);
        if (look == null || state.isBaby && !(state instanceof ArmorStandRenderState)) return false;

        GeoArmorRenderer renderer = icon ? look.icon() : look.renderer();
        GeoArmorBones model = state instanceof AvatarRenderState ? renderer.playerModel(slot) : renderer.model(slot);
        if (model == null) return false;

        Identifier texture = renderer.config().texture();
        ArmorRenderContext context = new ArmorRenderContext(
            matrices, queue, stack, state, slot, light, renderer, model, parent, texture, ArmorOverrides.NONE);
        boolean glint = stack.hasFoil() && !context.glintPending();
        int color = look.overlay() == null ? -1 : DyedItemColor.getOrDefault(stack, DyedItemColor.LEATHER_COLOR);
        context.submit(layer(texture, glint), light, color, null);
        if (look.overlay() != null) context.submit(layer(look.overlay(), glint), light, -1, null);
        PlateTrims.render(context, look, asset);
        context.submitPendingGlint();
        return true;
    }

    private static RenderType layer(Identifier texture, boolean glint) {
        return glint ? RenderTypes.armorCutoutNoCullGlint(texture) : RenderTypes.armorCutoutNoCull(texture);
    }
}
