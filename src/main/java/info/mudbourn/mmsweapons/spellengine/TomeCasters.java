package info.mudbourn.mmsweapons.spellengine;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import info.mudbourn.mmsweapons.focus.Focus;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.spell_engine.internals.container.SpellContainerSource;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class TomeCasters {

    public static final TagKey<Item> TAG = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mms_weapons", "tome_casters"));
    private static final TagKey<Item> SPELL_BOOKS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("spell_engine", "spell_books"));
    private static final TagKey<Item> BARD_WEAPONS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mms_weapons", "bard_weapons"));

    private static final Map<String, Map<String, Float>> TIER_POWER = Map.of(
        "tome_casters/light",
        tome(2.4F),
        "tome_casters/medium",
        tome(4.0F),
        "tome_casters/heavy",
        tome(4.4F),
        "bard_weapons/light",
        bard(1.5F, 1.0F),
        "bard_weapons/medium",
        bard(2.25F, 1.5F),
        "bard_weapons/heavy",
        bard(3.0F, 2.0F)
    );

    private TomeCasters() {
    }

    public static void register() {
        Map<Identifier, Map<String, Float>> power = loadPower();
        DefaultItemComponentEvents.MODIFY.register(context ->
            context.modify(item -> power.containsKey(BuiltInRegistries.ITEM.getKey(item)), (builder, item) ->
                builder.set(DataComponents.ATTRIBUTE_MODIFIERS, withPower(item, power.get(BuiltInRegistries.ITEM.getKey(item))))));
    }

    public static boolean isCaster(ItemStack stack) {
        return stack.is(TAG) || stack.is(BARD_WEAPONS);
    }

    public static List<SpellContainerSource.SourcedContainer> withoutLockedBooks(Player player, List<SpellContainerSource.SourcedContainer> sources) {
        ItemStack held = player.getMainHandItem();
        if (Focus.spellFocus(held) || isCaster(held)) {
            return sources;
        }
        return sources.stream().filter(source -> !source.itemStack().is(SPELL_BOOKS)).toList();
    }

    private static ItemAttributeModifiers withPower(Item item, Map<String, Float> power) {
        ItemAttributeModifiers.Builder rebuilt = ItemAttributeModifiers.builder();
        ItemAttributeModifiers current = item.components().get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (current != null) {
            for (ItemAttributeModifiers.Entry entry : current.modifiers()) {
                rebuilt.add(entry.attribute(), entry.modifier(), entry.slot());
            }
        }
        power.forEach((school, amount) -> {
            Holder<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.get(Identifier.fromNamespaceAndPath("spell_power", school)).orElseThrow();

            rebuilt.add(
                attribute,
                new AttributeModifier(
                    Identifier.fromNamespaceAndPath("mms_weapons", "tome_caster_" + school),
                    amount,
                    AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.MAINHAND
            );
        });

        return rebuilt.build();
    }

    private static Map<String, Float> tome(float power) {
        return Map.of(
            "arcane",
            power,
            "fire",
            power,
            "frost",
            power
        );
    }

    private static Map<String, Float> bard(float arcane, float healing) {
        return Map.of(
            "arcane",
            arcane,
            "healing",
            healing
        );
    }

    private static Map<Identifier, Map<String, Float>> loadPower() {
        Map<Identifier, Map<String, Float>> power = new HashMap<>();
        for (Map.Entry<String, Map<String, Float>> tier : TIER_POWER.entrySet()) {
            String path = "/data/mms_weapons/tags/item/" + tier.getKey() + ".json";
            try (Reader reader = new InputStreamReader(TomeCasters.class.getResourceAsStream(path), StandardCharsets.UTF_8)) {
                for (JsonElement value : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("values")) {
                    String id = value.isJsonObject() ? ((JsonObject) value).get("id").getAsString() : value.getAsString();
                    power.put(Identifier.parse(id), tier.getValue());
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return power;
    }
}
